package com.example.tutormall.module.order.service.impl;

import jakarta.annotation.Resource;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.tutormall.common.config.PayProperties;
import com.example.tutormall.common.constant.RedisKeyConstant;
import com.example.tutormall.common.enums.MessageTypeEnum;
import com.example.tutormall.common.enums.OrderEventEnum;
import com.example.tutormall.common.enums.OrderStatusEnum;
import com.example.tutormall.common.exception.BizException;
import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.common.result.ResultCode;
import com.example.tutormall.common.utils.BizNoGenerator;
import com.example.tutormall.common.utils.SecurityUtils;
import com.example.tutormall.common.utils.WebUtils;
import com.example.tutormall.module.course.entity.Course;
import com.example.tutormall.module.course.mapper.CourseMapper;
import com.example.tutormall.module.dict.service.DictService;
import com.example.tutormall.module.dict.vo.DictOptionVO;
import com.example.tutormall.module.message.service.MessageService;
import com.example.tutormall.module.order.dto.OrderCreateDTO;
import com.example.tutormall.module.order.entity.BookingOrder;
import com.example.tutormall.module.order.entity.OrderStatusLog;
import com.example.tutormall.module.order.mapper.BookingOrderMapper;
import com.example.tutormall.module.order.mapper.OrderStatusLogMapper;
import com.example.tutormall.module.order.mq.RedisDelayQueue;
import com.example.tutormall.module.order.service.OrderService;
import com.example.tutormall.module.order.service.RefundService;
import com.example.tutormall.module.order.statemachine.OrderStateMachine;
import com.example.tutormall.module.order.vo.OrderDetailVO;
import com.example.tutormall.module.order.vo.OrderStatusLogVO;
import com.example.tutormall.module.order.vo.OrderVO;
import com.example.tutormall.module.review.entity.Review;
import com.example.tutormall.module.review.mapper.ReviewMapper;
import com.example.tutormall.module.schedule.entity.TeacherSchedule;
import com.example.tutormall.module.schedule.mapper.TeacherScheduleMapper;
import com.example.tutormall.module.schedule.service.ScheduleService;
import com.example.tutormall.module.student.entity.StudentProfile;
import com.example.tutormall.module.student.mapper.StudentProfileMapper;
import com.example.tutormall.module.teacher.entity.TeacherProfile;
import com.example.tutormall.module.teacher.mapper.TeacherProfileMapper;
import com.example.tutormall.module.user.entity.SysUser;
import com.example.tutormall.module.user.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 订单服务实现
 * <p>下单主链路：幂等令牌 → 参数校验 → 插入订单（active_schedule_id 唯一索引兜底）
 * → CAS 抢占时段 → 投递超时关闭任务。任一步失败整体回滚。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final int IDEMPOTENT_EXPIRE_MINUTES = 10;
    private static final String OPERATOR_PARENT = "家长";
    private static final String OPERATOR_TEACHER = "老师";
    private static final String OPERATOR_SYSTEM = "系统";
    private static final String OPERATOR_ADMIN = "管理员";

    private final BookingOrderMapper orderMapper;
    private final OrderStatusLogMapper statusLogMapper;
    private final TeacherScheduleMapper scheduleMapper;
    private final TeacherProfileMapper teacherProfileMapper;
    private final CourseMapper courseMapper;
    private final StudentProfileMapper studentProfileMapper;
    private final SysUserMapper sysUserMapper;
    private final ReviewMapper reviewMapper;
    private final DictService dictService;
    private final ScheduleService scheduleService;
    private final RefundService refundService;
    private final MessageService messageService;
    private final OrderStateMachine stateMachine;
    private final RedisDelayQueue delayQueue;
    private final StringRedisTemplate stringRedisTemplate;
    private final PayProperties payProperties;

    /** 自代理：定时任务逐单调用，使 REQUIRES_NEW 生效 */
    @Resource
    @Lazy
    private OrderService self;

    /* ==================== 家长端 ==================== */

    @Override
    public String createOrderToken() {
        String token = UUID.randomUUID().toString().replace("-", "");
        stringRedisTemplate.opsForValue().set(String.format(RedisKeyConstant.IDEMPOTENT_ORDER, token),
                "1", IDEMPOTENT_EXPIRE_MINUTES, TimeUnit.MINUTES);
        return token;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrder(OrderCreateDTO dto) {
        Long parentId = SecurityUtils.getUserId();
        consumeToken(dto.getToken());

        StudentProfile student = studentProfileMapper.selectById(dto.getStudentId());
        if (student == null) {
            throw new BizException(ResultCode.NOT_FOUND, "学员不存在");
        }
        if (!Objects.equals(student.getParentId(), parentId)) {
            throw new BizException(ResultCode.FORBIDDEN, "只能为自己名下的孩子下单");
        }

        Course course = courseMapper.selectById(dto.getCourseId());
        if (course == null) {
            throw new BizException(ResultCode.COURSE_NOT_FOUND);
        }
        if (!Objects.equals(course.getStatus(), 1)) {
            throw new BizException(ResultCode.COURSE_OFFLINE);
        }

        TeacherSchedule schedule = scheduleMapper.selectById(dto.getScheduleId());
        if (schedule == null) {
            throw new BizException(ResultCode.SCHEDULE_NOT_FOUND);
        }
        if (!Objects.equals(schedule.getCourseId(), course.getId())) {
            throw new BizException(ResultCode.PARAM_ERROR, "所选时段不属于该课程");
        }
        if (!Objects.equals(schedule.getStatus(), 0)) {
            throw new BizException(ResultCode.SCHEDULE_NOT_AVAILABLE);
        }
        if (schedule.getTeachDate().isBefore(LocalDate.now())) {
            throw new BizException(ResultCode.SCHEDULE_EXPIRED);
        }

        TeacherProfile teacher = teacherProfileMapper.selectById(course.getTeacherId());
        if (teacher == null) {
            throw new BizException(ResultCode.TEACHER_NOT_FOUND);
        }
        if (!Objects.equals(teacher.getStatus(), 1)) {
            throw new BizException(ResultCode.TEACHER_OFFLINE);
        }

        BigDecimal price = schedule.getPrice() != null ? schedule.getPrice() : course.getPrice();
        BigDecimal payAmount = price.setScale(2, RoundingMode.HALF_UP);
        LocalDateTime now = LocalDateTime.now();

        BookingOrder order = new BookingOrder();
        order.setOrderNo(BizNoGenerator.generate("T"));
        order.setParentId(parentId);
        order.setStudentId(student.getId());
        order.setTeacherId(teacher.getId());
        order.setCourseId(course.getId());
        order.setScheduleId(schedule.getId());
        order.setSubjectId(course.getSubjectId());
        order.setGradeId(course.getGradeId());
        order.setStudentName(student.getStudentName());
        order.setStudentGrade(student.getGradeName());
        order.setContactPhone(dto.getContactPhone());
        order.setTeachDate(schedule.getTeachDate());
        order.setStartTime(schedule.getStartTime());
        order.setEndTime(schedule.getEndTime());
        order.setLessonCount(1);
        order.setUnitPrice(price);
        order.setTotalAmount(price);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setPayAmount(payAmount);
        order.setPlatformFee(BigDecimal.ZERO);
        order.setTeacherIncome(BigDecimal.ZERO);
        order.setStatus(OrderStatusEnum.PENDING_PAY.getCode());
        order.setExpireTime(now.plusMinutes(payProperties.getOrderExpireMinutes()));
        order.setRefundStatus(0);
        order.setActiveScheduleId(schedule.getId());
        order.setRemark(dto.getRemark());
        order.setVersion(0);

        try {
            orderMapper.insert(order);
        } catch (DuplicateKeyException e) {
            // active_schedule_id 唯一索引：同一时段已存在活跃订单
            throw new BizException(ResultCode.ORDER_DUPLICATE);
        }

        if (!scheduleService.tryLock(schedule.getId(), order.getId(), order.getExpireTime())) {
            // 抛异常触发回滚，刚插入的订单一起撤销
            throw new BizException(ResultCode.SCHEDULE_NOT_AVAILABLE);
        }

        // 延时任务与站内信放在事务提交后执行：避免回滚留下孤儿任务、或推送未提交的数据
        registerAfterCommit(() -> {
            delayQueue.push(order.getOrderNo(), order.getExpireTime());
            messageService.send(order.getParentId(), MessageTypeEnum.ORDER, "订单已创建",
                    String.format("订单 %s 已创建，请在 %d 分钟内完成支付，超时将自动关闭。",
                            order.getOrderNo(), payProperties.getOrderExpireMinutes()),
                    order.getId(), "order");
        });

        log.info("创建订单成功：orderNo={}，parentId={}，scheduleId={}", order.getOrderNo(), parentId, schedule.getId());
        return order.getId();
    }

    @Override
    public PageResult<OrderVO> parentOrders(Integer status, PageQuery query) {
        return pageOrders(Wrappers.<BookingOrder>lambdaQuery()
                .eq(BookingOrder::getParentId, SecurityUtils.getUserId()), status, query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelByParent(Long orderId, String reason) {
        BookingOrder order = getOrder(orderId);
        if (!Objects.equals(order.getParentId(), SecurityUtils.getUserId())) {
            throw new BizException(ResultCode.ORDER_NOT_OWNER);
        }

        if (Objects.equals(order.getStatus(), OrderStatusEnum.PENDING_PAY.getCode())) {
            stateMachine.transit(order, OrderEventEnum.CANCEL_UNPAID, order.getParentId(), 1, reason);
            writeCancelInfo(order, reason, 1);
            scheduleService.releaseBySchedule(order.getScheduleId());
            delayQueue.remove(order.getOrderNo());
            messageService.send(order.getParentId(), MessageTypeEnum.ORDER, "订单已取消",
                    String.format("订单 %s 已取消，时段已释放。", order.getOrderNo()), order.getId(), "order");
            return;
        }

        if (Objects.equals(order.getStatus(), OrderStatusEnum.PAID.getCode())
                || Objects.equals(order.getStatus(), OrderStatusEnum.TEACHER_CONFIRMED.getCode())) {
            refundService.applyByParent(orderId, reason);
            return;
        }
        throw new BizException(ResultCode.ORDER_STATUS_ILLEGAL, "当前状态不支持取消");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmByParent(Long orderId) {
        BookingOrder order = getOrder(orderId);
        if (!Objects.equals(order.getParentId(), SecurityUtils.getUserId())) {
            throw new BizException(ResultCode.ORDER_NOT_OWNER);
        }
        stateMachine.transit(order, OrderEventEnum.PARENT_CONFIRM, order.getParentId(), 1, "家长确认完成");
        settle(order);
    }

    /* ==================== 老师端 ==================== */

    @Override
    public PageResult<OrderVO> teacherOrders(Integer status, PageQuery query) {
        TeacherProfile teacher = currentTeacher();
        return pageOrders(Wrappers.<BookingOrder>lambdaQuery()
                .eq(BookingOrder::getTeacherId, teacher.getId()), status, query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmByTeacher(Long orderId) {
        BookingOrder order = getOwnedByTeacher(orderId);
        stateMachine.transit(order, OrderEventEnum.TEACHER_CONFIRM, SecurityUtils.getUserId(), 2, "老师确认接单");
        messageService.send(order.getParentId(), MessageTypeEnum.ORDER, "老师已确认接单",
                String.format("订单 %s 老师已确认，请按约定时间上课。", order.getOrderNo()),
                order.getId(), "order");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectByTeacher(Long orderId, String reason) {
        BookingOrder order = getOwnedByTeacher(orderId);

        if (Objects.equals(order.getStatus(), OrderStatusEnum.PENDING_PAY.getCode())) {
            stateMachine.transit(order, OrderEventEnum.TEACHER_REJECT, SecurityUtils.getUserId(), 2, reason);
            writeCancelInfo(order, reason, 2);
            scheduleService.releaseBySchedule(order.getScheduleId());
            messageService.send(order.getParentId(), MessageTypeEnum.ORDER, "老师无法接受本次预约",
                    String.format("订单 %s 老师已拒单，原因：%s", order.getOrderNo(), reason),
                    order.getId(), "order");
            return;
        }

        if (Objects.equals(order.getStatus(), OrderStatusEnum.PAID.getCode())
                || Objects.equals(order.getStatus(), OrderStatusEnum.TEACHER_CONFIRMED.getCode())) {
            refundService.applyByTeacher(orderId, reason, SecurityUtils.getUserId());
            return;
        }
        throw new BizException(ResultCode.ORDER_STATUS_ILLEGAL, "当前状态不支持拒单");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startService(Long orderId) {
        BookingOrder order = getOwnedByTeacher(orderId);
        stateMachine.transit(order, OrderEventEnum.START_SERVICE, SecurityUtils.getUserId(), 2, "老师开始上课");
        orderMapper.update(null, Wrappers.<BookingOrder>lambdaUpdate()
                .eq(BookingOrder::getId, orderId)
                .set(BookingOrder::getActualStartTime, LocalDateTime.now()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void endService(Long orderId) {
        BookingOrder order = getOwnedByTeacher(orderId);
        stateMachine.transit(order, OrderEventEnum.END_SERVICE, SecurityUtils.getUserId(), 2, "老师结束上课");

        LocalDateTime now = LocalDateTime.now();
        orderMapper.update(null, Wrappers.<BookingOrder>lambdaUpdate()
                .eq(BookingOrder::getId, orderId)
                .set(BookingOrder::getActualEndTime, now)
                .set(BookingOrder::getAutoConfirmTime, now.plusDays(payProperties.getAutoConfirmDays())));

        messageService.send(order.getParentId(), MessageTypeEnum.ORDER, "课程已结束，待确认",
                String.format("订单 %s 老师已标记完成，请确认；%d 天后将自动确认。",
                        order.getOrderNo(), payProperties.getAutoConfirmDays()),
                order.getId(), "order");
    }

    /* ==================== 管理端 ==================== */

    @Override
    public PageResult<OrderVO> adminOrders(Integer status, String keyword, PageQuery query) {
        var wrapper = Wrappers.<BookingOrder>lambdaQuery();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(BookingOrder::getOrderNo, keyword)
                    .or().like(BookingOrder::getStudentName, keyword)
                    .or().like(BookingOrder::getContactPhone, keyword));
        }
        return pageOrders(wrapper, status, query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminClose(Long orderId, String reason) {
        BookingOrder order = getOrder(orderId);
        if (!Objects.equals(order.getStatus(), OrderStatusEnum.PENDING_PAY.getCode())) {
            throw new BizException(ResultCode.ORDER_STATUS_ILLEGAL,
                    "已支付订单请通过「退款审核」处理，管理员只能关闭待支付订单");
        }
        stateMachine.transit(order, OrderEventEnum.TIMEOUT_CLOSE, SecurityUtils.getUserId(), 4,
                StringUtils.hasText(reason) ? reason : "管理员关闭");
        writeCancelInfo(order, reason, 4);
        scheduleService.releaseBySchedule(order.getScheduleId());
        delayQueue.remove(order.getOrderNo());
    }

    /* ==================== 详情与定时任务 ==================== */

    @Override
    public OrderDetailVO detail(Long orderId) {
        BookingOrder order = getOrder(orderId);
        Long currentUserId = SecurityUtils.getUserId();
        boolean isAdmin = SecurityUtils.isAdmin();
        boolean isOwner = Objects.equals(order.getParentId(), currentUserId);
        boolean isTeacher = Objects.equals(order.getTeacherId(), currentTeacherIdSafely());
        if (!isAdmin && !isOwner && !isTeacher) {
            throw new BizException(ResultCode.FORBIDDEN, "无权查看该订单");
        }

        OrderVO base = toVOList(List.of(order)).get(0);
        OrderDetailVO detail = new OrderDetailVO();
        BeanUtils.copyProperties(base, detail);

        detail.setScheduleId(order.getScheduleId());
        detail.setTotalAmount(order.getTotalAmount());
        detail.setDiscountAmount(order.getDiscountAmount());
        detail.setRefundStatus(order.getRefundStatus());
        detail.setCancelReason(order.getCancelReason());
        detail.setCancelTime(order.getCancelTime());
        detail.setActualStartTime(order.getActualStartTime());
        detail.setActualEndTime(order.getActualEndTime());
        detail.setFinishTime(order.getFinishTime());
        detail.setRemark(order.getRemark());
        detail.setTimeline(buildTimeline(orderId));
        detail.setRefund(refundService.getByOrderId(orderId));
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeTimeoutOrder(String orderNo) {
        BookingOrder order = orderMapper.selectOne(Wrappers.<BookingOrder>lambdaQuery()
                .eq(BookingOrder::getOrderNo, orderNo));
        if (order == null) {
            return;
        }
        doCloseTimeout(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int closeExpiredOrders(int limit) {
        List<BookingOrder> list = orderMapper.selectExpired(OrderStatusEnum.PENDING_PAY.getCode(), limit);
        int count = 0;
        for (BookingOrder order : list) {
            if (doCloseTimeout(order)) {
                count++;
            }
        }
        return count;
    }

    @Override
    public int autoConfirmExpired(int limit) {
        List<BookingOrder> list = orderMapper.selectAutoConfirmable(
                OrderStatusEnum.PENDING_CONFIRM.getCode(), limit);
        int count = 0;
        for (BookingOrder order : list) {
            try {
                // 每单独立事务：某单失败只跳过该单，不会留下「已完成未结算」
                self.autoConfirmOne(order.getId());
                count++;
            } catch (Exception e) {
                log.warn("自动确认失败 orderNo={}", order.getOrderNo(), e);
            }
        }
        return count;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void autoConfirmOne(Long orderId) {
        BookingOrder order = getOrder(orderId);
        if (!Objects.equals(order.getStatus(), OrderStatusEnum.PENDING_CONFIRM.getCode())) {
            return;   // 家长已手动确认，直接跳过
        }
        stateMachine.transit(order, OrderEventEnum.AUTO_CONFIRM, null, 3, "超时自动确认");
        settle(order);
    }

    /* ==================== 私有方法 ==================== */

    /** 事务提交后再执行副作用；没有事务上下文时立即执行 */
    private void registerAfterCommit(Runnable action) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    action.run();
                }
            });
        } else {
            action.run();
        }
    }

    private boolean doCloseTimeout(BookingOrder order) {
        if (!Objects.equals(order.getStatus(), OrderStatusEnum.PENDING_PAY.getCode())) {
            return false;
        }
        try {
            stateMachine.transit(order, OrderEventEnum.TIMEOUT_CLOSE, null, 3, "超时未支付，系统关闭");
        } catch (Exception e) {
            log.debug("订单已不是待支付状态，跳过关闭：{}", order.getOrderNo());
            return false;
        }
        writeCancelInfo(order, "超时未支付", 3);
        scheduleService.releaseBySchedule(order.getScheduleId());
        messageService.send(order.getParentId(), MessageTypeEnum.ORDER, "订单已自动关闭",
                String.format("订单 %s 因超时未支付已关闭，时段已释放。", order.getOrderNo()),
                order.getId(), "order");
        return true;
    }

    /**
     * 订单完成结算：计算平台抽成与老师收入，累加老师成交数与余额
     */
    private void settle(BookingOrder order) {
        LocalDateTime now = LocalDateTime.now();
        BigDecimal payAmount = order.getPayAmount() == null ? BigDecimal.ZERO : order.getPayAmount();
        BigDecimal income = payAmount.multiply(BigDecimal.ONE.subtract(payProperties.getPlatformFeeRate()))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal fee = payAmount.subtract(income);

        orderMapper.update(null, Wrappers.<BookingOrder>lambdaUpdate()
                .eq(BookingOrder::getId, order.getId())
                .set(BookingOrder::getPlatformFee, fee)
                .set(BookingOrder::getTeacherIncome, income)
                .set(BookingOrder::getFinishTime, now)
                .set(BookingOrder::getStatus, OrderStatusEnum.COMPLETED.getCode())
                .set(BookingOrder::getAutoConfirmTime, null));

        teacherProfileMapper.increaseIncome(order.getTeacherId(), income);
        scheduleService.markFinished(order.getScheduleId());

        TeacherProfile teacher = teacherProfileMapper.selectById(order.getTeacherId());
        if (teacher != null) {
            messageService.send(teacher.getUserId(), MessageTypeEnum.ORDER, "课程已完成",
                    String.format("订单 %s 已完成，本单收入 %s 元。", order.getOrderNo(), income),
                    order.getId(), "order");
        }
        messageService.send(order.getParentId(), MessageTypeEnum.ORDER, "订单已完成",
                String.format("订单 %s 已完成，别忘了给老师一个评价。", order.getOrderNo()),
                order.getId(), "order");
    }

    private void writeCancelInfo(BookingOrder order, String reason, int cancelBy) {
        orderMapper.update(null, Wrappers.<BookingOrder>lambdaUpdate()
                .eq(BookingOrder::getId, order.getId())
                .set(BookingOrder::getCancelTime, LocalDateTime.now())
                .set(BookingOrder::getCancelReason, reason)
                .set(BookingOrder::getCancelBy, cancelBy));
    }

    private void consumeToken(String token) {
        Boolean removed = stringRedisTemplate.delete(String.format(RedisKeyConstant.IDEMPOTENT_ORDER, token));
        if (!Boolean.TRUE.equals(removed)) {
            throw new BizException(ResultCode.REPEAT_SUBMIT, "请勿重复提交，或页面已超时，请刷新后重试");
        }
    }

    private BookingOrder getOrder(Long orderId) {
        BookingOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException(ResultCode.ORDER_NOT_FOUND);
        }
        return order;
    }

    private BookingOrder getOwnedByTeacher(Long orderId) {
        BookingOrder order = getOrder(orderId);
        TeacherProfile teacher = currentTeacher();
        if (!Objects.equals(order.getTeacherId(), teacher.getId())) {
            throw new BizException(ResultCode.FORBIDDEN, "只能操作自己接的订单");
        }
        return order;
    }

    private TeacherProfile currentTeacher() {
        TeacherProfile teacher = teacherProfileMapper.selectOne(Wrappers.<TeacherProfile>lambdaQuery()
                .eq(TeacherProfile::getUserId, SecurityUtils.getUserId()));
        if (teacher == null) {
            throw new BizException(ResultCode.TEACHER_NOT_VERIFIED);
        }
        return teacher;
    }

    private Long currentTeacherIdSafely() {
        if (!SecurityUtils.isTeacher()) {
            return null;
        }
        TeacherProfile teacher = teacherProfileMapper.selectOne(Wrappers.<TeacherProfile>lambdaQuery()
                .eq(TeacherProfile::getUserId, SecurityUtils.getUserId()));
        return teacher == null ? null : teacher.getId();
    }

    private PageResult<OrderVO> pageOrders(
            com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<BookingOrder> wrapper,
            Integer status, PageQuery query) {
        if (status != null) {
            wrapper.eq(BookingOrder::getStatus, status);
        }
        wrapper.orderByDesc(BookingOrder::getCreateTime);
        Page<BookingOrder> page = query.toPage();
        IPage<BookingOrder> result = orderMapper.selectPage(page, wrapper);

        List<OrderVO> records = toVOList(result.getRecords());
        PageResult<OrderVO> pageResult = new PageResult<>();
        pageResult.setTotal(result.getTotal());
        pageResult.setPageNum(result.getCurrent());
        pageResult.setPageSize(result.getSize());
        pageResult.setRecords(records);
        return pageResult;
    }

    private List<OrderVO> toVOList(List<BookingOrder> orders) {
        if (orders.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> teacherIds = orders.stream().map(BookingOrder::getTeacherId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, TeacherProfile> teacherMap = teacherIds.isEmpty() ? Map.of()
                : teacherProfileMapper.selectBatchIds(teacherIds).stream()
                .collect(Collectors.toMap(TeacherProfile::getId, Function.identity(), (a, b) -> a));

        List<Long> courseIds = orders.stream().map(BookingOrder::getCourseId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, String> courseNameMap = courseIds.isEmpty() ? Map.of()
                : courseMapper.selectBatchIds(courseIds).stream()
                .collect(Collectors.toMap(Course::getId, Course::getCourseName, (a, b) -> a));

        Map<Long, String> subjectMap = dictService.subjectOptions().stream()
                .collect(Collectors.toMap(DictOptionVO::getId, DictOptionVO::getName, (a, b) -> a));
        Map<Long, String> gradeMap = dictService.gradeOptions().stream()
                .collect(Collectors.toMap(DictOptionVO::getId, DictOptionVO::getName, (a, b) -> a));

        List<Long> parentIds = orders.stream().map(BookingOrder::getParentId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, SysUser> parentMap = parentIds.isEmpty() ? Map.of()
                : sysUserMapper.selectBatchIds(parentIds).stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity(), (a, b) -> a));

        List<Long> orderIds = orders.stream().map(BookingOrder::getId).collect(Collectors.toList());
        Set<Long> reviewedOrderIds = reviewMapper.selectList(Wrappers.<Review>lambdaQuery()
                        .in(Review::getOrderId, orderIds))
                .stream().map(Review::getOrderId).collect(Collectors.toSet());

        List<OrderVO> result = new ArrayList<>(orders.size());
        for (BookingOrder order : orders) {
            OrderVO vo = new OrderVO();
            vo.setId(order.getId());
            vo.setOrderNo(order.getOrderNo());
            vo.setParentId(order.getParentId());
            vo.setTeacherId(order.getTeacherId());
            vo.setCourseId(order.getCourseId());
            vo.setCourseName(courseNameMap.get(order.getCourseId()));
            vo.setStudentId(order.getStudentId());
            vo.setStudentName(order.getStudentName());
            vo.setStudentGrade(order.getStudentGrade());
            vo.setSubjectName(subjectMap.get(order.getSubjectId()));
            vo.setGradeName(gradeMap.get(order.getGradeId()));
            vo.setTeachDate(order.getTeachDate());
            vo.setStartTime(order.getStartTime());
            vo.setEndTime(order.getEndTime());
            vo.setUnitPrice(order.getUnitPrice());
            vo.setPayAmount(order.getPayAmount());
            vo.setPlatformFee(order.getPlatformFee());
            vo.setTeacherIncome(order.getTeacherIncome());
            vo.setStatus(order.getStatus());
            vo.setStatusDesc(OrderStatusEnum.descOf(order.getStatus()));
            vo.setPayType(order.getPayType());
            vo.setPayTime(order.getPayTime());
            vo.setCreateTime(order.getCreateTime());
            vo.setExpireTime(order.getExpireTime());
            vo.setContactPhone(order.getContactPhone());
            vo.setReviewed(reviewedOrderIds.contains(order.getId()));

            TeacherProfile teacher = teacherMap.get(order.getTeacherId());
            if (teacher != null) {
                vo.setTeacherName(teacher.getRealName());
                vo.setTeacherSchool(teacher.getSchool());
            }
            SysUser parent = parentMap.get(order.getParentId());
            if (parent != null) {
                vo.setParentNickname(parent.getNickname());
            }
            result.add(vo);
        }
        return result;
    }

    private List<OrderStatusLogVO> buildTimeline(Long orderId) {
        List<OrderStatusLog> logs = statusLogMapper.selectByOrderId(orderId);
        if (logs.isEmpty()) {
            return Collections.emptyList();
        }
        return logs.stream().map(log -> {
            OrderStatusLogVO vo = new OrderStatusLogVO();
            vo.setFromStatus(log.getFromStatus());
            vo.setFromStatusDesc(OrderStatusEnum.descOf(log.getFromStatus()));
            vo.setToStatus(log.getToStatus());
            vo.setToStatusDesc(OrderStatusEnum.descOf(log.getToStatus()));
            vo.setEvent(log.getEvent());
            OrderEventEnum event = OrderEventEnum.fromCode(log.getEvent());
            vo.setEventDesc(event == null ? log.getEvent() : event.getDesc());
            vo.setOperatorType(log.getOperatorType());
            vo.setOperatorTypeDesc(operatorDesc(log.getOperatorType()));
            vo.setRemark(log.getRemark());
            vo.setCreateTime(log.getCreateTime());
            return vo;
        }).collect(Collectors.toList());
    }

    private String operatorDesc(Integer operatorType) {
        if (operatorType == null) {
            return OPERATOR_SYSTEM;
        }
        return switch (operatorType) {
            case 1 -> OPERATOR_PARENT;
            case 2 -> OPERATOR_TEACHER;
            case 4 -> OPERATOR_ADMIN;
            default -> OPERATOR_SYSTEM;
        };
    }
}
