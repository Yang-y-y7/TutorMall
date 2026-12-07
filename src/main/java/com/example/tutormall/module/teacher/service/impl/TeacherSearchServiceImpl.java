package com.example.tutormall.module.teacher.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.tutormall.common.enums.AuditStatusEnum;
import com.example.tutormall.common.enums.CertTypeEnum;
import com.example.tutormall.common.enums.EducationStageEnum;
import com.example.tutormall.common.enums.GradeLevelEnum;
import com.example.tutormall.common.enums.TeachModeEnum;
import com.example.tutormall.common.exception.BizException;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.common.result.ResultCode;
import com.example.tutormall.common.utils.SecurityUtils;
import com.example.tutormall.module.course.service.CourseService;
import com.example.tutormall.module.favorite.entity.Favorite;
import com.example.tutormall.module.favorite.mapper.FavoriteMapper;
import com.example.tutormall.module.review.entity.Review;
import com.example.tutormall.module.review.mapper.ReviewMapper;
import com.example.tutormall.module.schedule.service.ScheduleService;
import com.example.tutormall.module.teacher.dto.TeacherSearchQuery;
import com.example.tutormall.module.teacher.entity.TeacherCertification;
import com.example.tutormall.module.teacher.entity.TeacherProfile;
import com.example.tutormall.module.teacher.mapper.TeacherCertificationMapper;
import com.example.tutormall.module.teacher.mapper.TeacherProfileMapper;
import com.example.tutormall.module.teacher.mapper.TeacherSearchMapper;
import com.example.tutormall.module.teacher.service.TeacherCacheService;
import com.example.tutormall.module.teacher.service.TeacherRankService;
import com.example.tutormall.module.teacher.service.TeacherSearchService;
import com.example.tutormall.module.teacher.vo.TeacherCardVO;
import com.example.tutormall.module.teacher.vo.TeacherHomeVO;
import com.example.tutormall.module.user.entity.SysUser;
import com.example.tutormall.module.user.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 老师搜索与主页实现
 */
@Service
@RequiredArgsConstructor
public class TeacherSearchServiceImpl implements TeacherSearchService {

    private static final int HOME_SCHEDULE_DAYS = 14;
    private static final int HOME_REVIEW_LIMIT = 5;
    private static final DateTimeFormatter REVIEW_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final TeacherSearchMapper teacherSearchMapper;
    private final TeacherProfileMapper teacherProfileMapper;
    private final TeacherCertificationMapper certificationMapper;
    private final SysUserMapper sysUserMapper;
    private final CourseService courseService;
    private final ScheduleService scheduleService;
    private final ReviewMapper reviewMapper;
    private final FavoriteMapper favoriteMapper;
    private final TeacherRankService teacherRankService;
    private final TeacherCacheService teacherCacheService;

    @Override
    public PageResult<TeacherCardVO> search(TeacherSearchQuery query) {
        IPage<TeacherCardVO> page = teacherSearchMapper.selectTeacherPage(query.toPage(), query);
        page.getRecords().forEach(this::fillDesc);
        return PageResult.of(page);
    }

    @Override
    public TeacherHomeVO home(Long teacherId) {
        TeacherProfile profile = teacherProfileMapper.selectById(teacherId);
        if (profile == null) {
            throw new BizException(ResultCode.TEACHER_NOT_FOUND);
        }
        if (!Objects.equals(profile.getAuditStatus(), AuditStatusEnum.APPROVED.getCode())) {
            throw new BizException(ResultCode.TEACHER_NOT_AUDITED);
        }
        if (!Objects.equals(profile.getStatus(), 1)) {
            throw new BizException(ResultCode.TEACHER_OFFLINE);
        }

        // 浏览量自增放在缓存之外，保证每次浏览都计数
        teacherProfileMapper.update(null, Wrappers.<TeacherProfile>lambdaUpdate()
                .eq(TeacherProfile::getId, teacherId)
                .setSql("view_count = view_count + 1"));
        teacherRankService.increase(teacherId);

        TeacherHomeVO cached = teacherCacheService.get(teacherId, () -> assemble(profile));
        // 收藏状态与访问者相关，不能进共享缓存，取出后单独回填
        TeacherHomeVO result = new TeacherHomeVO();
        BeanUtils.copyProperties(cached, result);
        result.setFavorited(isFavorited(teacherId));
        return result;
    }

    /**
     * 组装可缓存的老师主页聚合数据
     */
    private TeacherHomeVO assemble(TeacherProfile profile) {
        Long teacherId = profile.getId();
        TeacherHomeVO vo = new TeacherHomeVO();
        vo.setId(profile.getId());
        vo.setUserId(profile.getUserId());
        vo.setRealName(profile.getRealName());
        vo.setSchool(profile.getSchool());
        vo.setMajor(profile.getMajor());
        vo.setGradeLevel(profile.getGradeLevel());
        vo.setEducationStage(profile.getEducationStage());
        vo.setCity(profile.getCity());
        vo.setDistrict(profile.getDistrict());
        vo.setTeachMode(profile.getTeachMode());
        vo.setHourlyPrice(profile.getHourlyPrice());
        vo.setRatingAvg(profile.getRatingAvg());
        vo.setRatingCount(profile.getRatingCount());
        vo.setOrderCount(profile.getOrderCount());
        vo.setTeachStyle(profile.getTeachStyle());
        vo.setIntro(profile.getIntro());
        vo.setAdvantageDesc(profile.getAdvantageDesc());
        vo.setGaokaoProvince(profile.getGaokaoProvince());
        vo.setGaokaoScore(profile.getGaokaoScore());
        vo.setEnrollYear(profile.getEnrollYear());
        vo.setTeachYears(profile.getTeachYears());
        vo.setIsNormalMajor(Objects.equals(profile.getIsNormalMajor(), 1));
        vo.setViewCount(profile.getViewCount());
        fillDesc(vo);

        SysUser user = sysUserMapper.selectById(profile.getUserId());
        if (user != null) {
            vo.setNickname(user.getNickname());
            vo.setAvatar(user.getAvatar());
        }

        vo.setCertificates(loadCertificates(teacherId));
        vo.setCourses(courseService.listOnlineByTeacher(teacherId));
        vo.setSchedules(scheduleService.availableSlots(teacherId, HOME_SCHEDULE_DAYS));
        vo.setReviews(loadReviews(teacherId));
        return vo;
    }

    @Override
    public List<TeacherCardVO> hotTeachers(int limit) {
        List<Long> ids = teacherRankService.top(limit);
        if (ids.isEmpty()) {
            // 榜单还没数据时退化为按评分取前 N，避免首页空着
            return search(new TeacherSearchQuery() {{
                setPageSize((long) limit);
                setSort("rating");
            }}).getRecords();
        }
        Map<Long, TeacherProfile> profileMap = teacherProfileMapper.selectBatchIds(ids).stream()
                .filter(p -> Objects.equals(p.getAuditStatus(), 1) && Objects.equals(p.getStatus(), 1))
                .collect(Collectors.toMap(TeacherProfile::getId, Function.identity(), (a, b) -> a));

        List<TeacherCardVO> result = new ArrayList<>();
        for (Long id : ids) {
            TeacherProfile profile = profileMap.get(id);
            if (profile == null) {
                continue;
            }
            TeacherCardVO vo = new TeacherCardVO();
            vo.setId(profile.getId());
            vo.setUserId(profile.getUserId());
            vo.setRealName(profile.getRealName());
            vo.setSchool(profile.getSchool());
            vo.setMajor(profile.getMajor());
            vo.setGradeLevel(profile.getGradeLevel());
            vo.setEducationStage(profile.getEducationStage());
            vo.setCity(profile.getCity());
            vo.setDistrict(profile.getDistrict());
            vo.setTeachMode(profile.getTeachMode());
            vo.setHourlyPrice(profile.getHourlyPrice());
            vo.setRatingAvg(profile.getRatingAvg());
            vo.setRatingCount(profile.getRatingCount());
            vo.setOrderCount(profile.getOrderCount());
            vo.setTeachStyle(profile.getTeachStyle());
            vo.setIntro(profile.getIntro());
            fillDesc(vo);
            SysUser user = sysUserMapper.selectById(profile.getUserId());
            if (user != null) {
                vo.setNickname(user.getNickname());
                vo.setAvatar(user.getAvatar());
            }
            result.add(vo);
        }
        return result;
    }

    // ------------------------------------------------------------------

    private List<TeacherHomeVO.CertItem> loadCertificates(Long teacherId) {
        List<TeacherCertification> list = certificationMapper.selectList(
                Wrappers.<TeacherCertification>lambdaQuery()
                        .eq(TeacherCertification::getTeacherId, teacherId)
                        .eq(TeacherCertification::getAuditStatus, AuditStatusEnum.APPROVED.getCode())
                        .orderByAsc(TeacherCertification::getSort));
        return list.stream().map(entity -> {
            TeacherHomeVO.CertItem item = new TeacherHomeVO.CertItem();
            item.setId(entity.getId());
            item.setCertType(entity.getCertType());
            item.setCertTypeDesc(CertTypeEnum.descOf(entity.getCertType()));
            item.setFileUrl(entity.getFileUrl());
            return item;
        }).collect(Collectors.toList());
    }

    private List<TeacherHomeVO.ReviewItem> loadReviews(Long teacherId) {
        List<Review> reviews = reviewMapper.selectList(Wrappers.<Review>lambdaQuery()
                .eq(Review::getTeacherId, teacherId)
                .eq(Review::getStatus, 1)
                .orderByDesc(Review::getCreateTime)
                .last("LIMIT " + HOME_REVIEW_LIMIT));
        if (reviews.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> parentIds = reviews.stream().map(Review::getParentId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, SysUser> userMap = parentIds.isEmpty() ? Map.of()
                : sysUserMapper.selectBatchIds(parentIds).stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity(), (a, b) -> a));

        return reviews.stream().map(review -> {
            TeacherHomeVO.ReviewItem item = new TeacherHomeVO.ReviewItem();
            item.setId(review.getId());
            item.setRating(review.getRating());
            item.setAttitudeScore(review.getAttitudeScore());
            item.setQualityScore(review.getQualityScore());
            item.setPunctualityScore(review.getPunctualityScore());
            item.setContent(review.getContent());
            item.setImages(review.getImages());
            item.setReplyContent(review.getReplyContent());
            item.setCreateTime(review.getCreateTime() == null ? "" : review.getCreateTime().format(REVIEW_TIME));

            if (Objects.equals(review.getIsAnonymous(), 1)) {
                item.setReviewerName("匿名家长");
            } else {
                SysUser parent = userMap.get(review.getParentId());
                item.setReviewerName(parent == null ? "家长用户"
                        : (parent.getNickname() == null ? "家长用户" : parent.getNickname()));
            }
            return item;
        }).collect(Collectors.toList());
    }

    private Boolean isFavorited(Long teacherId) {
        Long parentId = SecurityUtils.getUserIdOrNull();
        if (parentId == null) {
            return false;
        }
        Long count = favoriteMapper.selectCount(Wrappers.<Favorite>lambdaQuery()
                .eq(Favorite::getParentId, parentId)
                .eq(Favorite::getTeacherId, teacherId));
        return count != null && count > 0;
    }

    private void fillDesc(TeacherCardVO vo) {
        vo.setGradeLevelDesc(GradeLevelEnum.descOf(vo.getGradeLevel()));
        vo.setEducationStageDesc(EducationStageEnum.descOf(vo.getEducationStage()));
        vo.setTeachModeDesc(TeachModeEnum.descOf(vo.getTeachMode()));
    }
}
