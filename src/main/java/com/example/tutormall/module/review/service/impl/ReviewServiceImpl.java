package com.example.tutormall.module.review.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.tutormall.common.enums.MessageTypeEnum;
import com.example.tutormall.common.enums.OrderStatusEnum;
import com.example.tutormall.common.exception.BizException;
import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.common.result.ResultCode;
import com.example.tutormall.module.message.service.MessageService;
import com.example.tutormall.module.order.entity.BookingOrder;
import com.example.tutormall.module.order.mapper.BookingOrderMapper;
import com.example.tutormall.module.review.dto.ReviewDTO;
import com.example.tutormall.module.review.entity.Review;
import com.example.tutormall.module.review.mapper.ReviewMapper;
import com.example.tutormall.module.teacher.service.TeacherCacheService;
import com.example.tutormall.module.review.service.ReviewService;
import com.example.tutormall.module.review.vo.ReviewVO;
import com.example.tutormall.module.teacher.entity.TeacherProfile;
import com.example.tutormall.module.teacher.mapper.TeacherProfileMapper;
import com.example.tutormall.module.user.entity.SysUser;
import com.example.tutormall.module.user.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 评价服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewMapper reviewMapper;
    private final BookingOrderMapper orderMapper;
    private final TeacherProfileMapper teacherProfileMapper;
    private final SysUserMapper sysUserMapper;
    private final MessageService messageService;
    private final TeacherCacheService teacherCacheService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(Long parentId, ReviewDTO dto) {
        BookingOrder order = orderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BizException(ResultCode.ORDER_NOT_FOUND);
        }
        if (!Objects.equals(order.getParentId(), parentId)) {
            throw new BizException(ResultCode.ORDER_NOT_OWNER);
        }
        if (!Objects.equals(order.getStatus(), OrderStatusEnum.COMPLETED.getCode())) {
            throw new BizException(ResultCode.ORDER_STATUS_ILLEGAL, "课程完成后才能评价");
        }
        Long exists = reviewMapper.selectCount(Wrappers.<Review>lambdaQuery()
                .eq(Review::getOrderId, order.getId()));
        if (exists != null && exists > 0) {
            throw new BizException(ResultCode.ORDER_ALREADY_REVIEWED);
        }

        Review review = new Review();
        review.setOrderId(order.getId());
        review.setParentId(parentId);
        review.setStudentId(order.getStudentId());
        review.setTeacherId(order.getTeacherId());
        review.setCourseId(order.getCourseId());
        review.setRating(dto.getRating());
        review.setAttitudeScore(defaultScore(dto.getAttitudeScore(), dto.getRating()));
        review.setQualityScore(defaultScore(dto.getQualityScore(), dto.getRating()));
        review.setPunctualityScore(defaultScore(dto.getPunctualityScore(), dto.getRating()));
        review.setContent(dto.getContent());
        review.setImages(joinImages(dto.getImages()));
        review.setIsAnonymous(Boolean.TRUE.equals(dto.getAnonymous()) ? 1 : 0);
        review.setStatus(1);
        review.setTopFlag(0);
        try {
            reviewMapper.insert(review);
        } catch (org.springframework.dao.DuplicateKeyException e) {
            // uk_order_id 兜底：并发提交评价时只允许一条
            throw new BizException(ResultCode.ORDER_ALREADY_REVIEWED);
        }

        refreshTeacherRating(order.getTeacherId());

        TeacherProfile teacher = teacherProfileMapper.selectById(order.getTeacherId());
        if (teacher != null) {
            messageService.send(teacher.getUserId(), MessageTypeEnum.REVIEW, "收到新的评价",
                    String.format("学员「%s」给了 %d 星评价。", order.getStudentName(), dto.getRating()),
                    review.getId(), "review");
        }
        teacherCacheService.evict(order.getTeacherId());
        return review.getId();
    }

    @Override
    public PageResult<ReviewVO> myReviews(Long parentId, PageQuery query) {
        Page<Review> page = query.toPage();
        IPage<Review> result = reviewMapper.selectPage(page, Wrappers.<Review>lambdaQuery()
                .eq(Review::getParentId, parentId)
                .orderByDesc(Review::getCreateTime));
        return buildPageResult(result);
    }

    @Override
    public PageResult<ReviewVO> teacherReviews(Long teacherUserId, PageQuery query) {
        TeacherProfile teacher = teacherProfileMapper.selectOne(Wrappers.<TeacherProfile>lambdaQuery()
                .eq(TeacherProfile::getUserId, teacherUserId));
        if (teacher == null) {
            throw new BizException(ResultCode.TEACHER_NOT_VERIFIED);
        }
        Page<Review> page = query.toPage();
        IPage<Review> result = reviewMapper.selectPage(page, Wrappers.<Review>lambdaQuery()
                .eq(Review::getTeacherId, teacher.getId())
                .eq(Review::getStatus, 1)
                .orderByDesc(Review::getCreateTime));
        return buildPageResult(result);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reply(Long teacherUserId, Long reviewId, String content) {
        if (!StringUtils.hasText(content)) {
            throw new BizException(ResultCode.PARAM_ERROR, "回复内容不能为空");
        }
        TeacherProfile teacher = teacherProfileMapper.selectOne(Wrappers.<TeacherProfile>lambdaQuery()
                .eq(TeacherProfile::getUserId, teacherUserId));
        if (teacher == null) {
            throw new BizException(ResultCode.TEACHER_NOT_VERIFIED);
        }
        Review review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw new BizException(ResultCode.NOT_FOUND, "评价不存在");
        }
        if (!Objects.equals(review.getTeacherId(), teacher.getId())) {
            throw new BizException(ResultCode.FORBIDDEN, "只能回复自己的评价");
        }
        review.setReplyContent(content);
        review.setReplyTime(LocalDateTime.now());
        reviewMapper.updateById(review);
        teacherCacheService.evict(review.getTeacherId());
    }

    @Override
    public PageResult<ReviewVO> adminPage(String keyword, Integer status, PageQuery query) {
        var wrapper = Wrappers.<Review>lambdaQuery().orderByDesc(Review::getCreateTime);
        if (status != null) {
            wrapper.eq(Review::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Review::getContent, keyword);
        }
        Page<Review> page = query.toPage();
        return buildPageResult(reviewMapper.selectPage(page, wrapper));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long reviewId, boolean visible) {
        Review review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw new BizException(ResultCode.NOT_FOUND, "评价不存在");
        }
        review.setStatus(visible ? 1 : 2);
        reviewMapper.updateById(review);
        // 隐藏后该评价不再计入均分，需要重算
        refreshTeacherRating(review.getTeacherId());
        teacherCacheService.evict(review.getTeacherId());
    }

    // ------------------------------------------------------------------

    /**
     * 重新计算老师均分与评价数（评价量级小，直接全量重算，保证与明细永远一致）
     */
    private void refreshTeacherRating(Long teacherId) {
        List<Review> reviews = reviewMapper.selectList(Wrappers.<Review>lambdaQuery()
                .eq(Review::getTeacherId, teacherId)
                .eq(Review::getStatus, 1));
        if (reviews.isEmpty()) {
            return;
        }
        int sum = reviews.stream().mapToInt(Review::getRating).sum();
        BigDecimal avg = BigDecimal.valueOf(sum)
                .divide(BigDecimal.valueOf(reviews.size()), 2, RoundingMode.HALF_UP);
        teacherProfileMapper.update(null, Wrappers.<TeacherProfile>lambdaUpdate()
                .eq(TeacherProfile::getId, teacherId)
                .set(TeacherProfile::getRatingAvg, avg)
                .set(TeacherProfile::getRatingCount, reviews.size()));
    }

    private Integer defaultScore(Integer score, Integer rating) {
        return score == null ? rating : score;
    }

    private String joinImages(List<String> images) {
        if (images == null || images.isEmpty()) {
            return null;
        }
        return images.stream().limit(3).collect(Collectors.joining(","));
    }

    private List<String> splitImages(String images) {
        if (!StringUtils.hasText(images)) {
            return new ArrayList<>();
        }
        return Arrays.stream(images.split(","))
                .map(String::trim).filter(StringUtils::hasText).collect(Collectors.toList());
    }

    private PageResult<ReviewVO> buildPageResult(IPage<Review> page) {
        List<Review> records = page.getRecords();
        List<ReviewVO> vos = new ArrayList<>();
        if (!records.isEmpty()) {
            List<Long> teacherIds = records.stream().map(Review::getTeacherId)
                    .filter(Objects::nonNull).distinct().collect(Collectors.toList());
            Map<Long, TeacherProfile> teacherMap = teacherIds.isEmpty() ? Map.of()
                    : teacherProfileMapper.selectBatchIds(teacherIds).stream()
                    .collect(Collectors.toMap(TeacherProfile::getId, Function.identity(), (a, b) -> a));

            List<Long> parentIds = records.stream().map(Review::getParentId)
                    .filter(Objects::nonNull).distinct().collect(Collectors.toList());
            Map<Long, SysUser> parentMap = parentIds.isEmpty() ? Map.of()
                    : sysUserMapper.selectBatchIds(parentIds).stream()
                    .collect(Collectors.toMap(SysUser::getId, Function.identity(), (a, b) -> a));

            for (Review review : records) {
                ReviewVO vo = new ReviewVO();
                vo.setId(review.getId());
                vo.setOrderId(review.getOrderId());
                vo.setTeacherId(review.getTeacherId());
                vo.setRating(review.getRating());
                vo.setAttitudeScore(review.getAttitudeScore());
                vo.setQualityScore(review.getQualityScore());
                vo.setPunctualityScore(review.getPunctualityScore());
                vo.setContent(review.getContent());
                vo.setImages(splitImages(review.getImages()));
                vo.setStatus(review.getStatus());
                vo.setStatusDesc(Objects.equals(review.getStatus(), 1) ? "显示中" : "已隐藏");
                vo.setReplyContent(review.getReplyContent());
                vo.setReplyTime(review.getReplyTime());
                vo.setCreateTime(review.getCreateTime());

                TeacherProfile teacher = teacherMap.get(review.getTeacherId());
                vo.setTeacherName(teacher == null ? "" : teacher.getRealName());

                if (Objects.equals(review.getIsAnonymous(), 1)) {
                    vo.setReviewerName("匿名家长");
                } else {
                    SysUser parent = parentMap.get(review.getParentId());
                    vo.setReviewerName(parent == null ? "家长用户" : parent.getNickname());
                }
                vos.add(vo);
            }
        }

        PageResult<ReviewVO> result = new PageResult<>();
        result.setTotal(page.getTotal());
        result.setPageNum(page.getCurrent());
        result.setPageSize(page.getSize());
        result.setRecords(vos);
        return result;
    }
}
