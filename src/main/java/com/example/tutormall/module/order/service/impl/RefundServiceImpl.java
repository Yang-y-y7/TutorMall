package com.example.tutormall.module.order.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.tutormall.common.calculator.RefundCalculator;
import com.example.tutormall.common.config.PayProperties;
import com.example.tutormall.common.enums.MessageTypeEnum;
import com.example.tutormall.common.enums.OrderEventEnum;
import com.example.tutormall.common.enums.OrderStatusEnum;
import com.example.tutormall.common.enums.PayStatusEnum;
import com.example.tutormall.common.enums.RefundStatusEnum;
import com.example.tutormall.common.exception.BizException;
import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.common.result.ResultCode;
import com.example.tutormall.common.utils.BizNoGenerator;
import com.example.tutormall.common.utils.SecurityUtils;
import com.example.tutormall.module.message.service.MessageService;
import com.example.tutormall.module.order.entity.BookingOrder;
import com.example.tutormall.module.order.entity.PaymentRecord;
import com.example.tutormall.module.order.entity.RefundRecord;
import com.example.tutormall.module.order.mapper.BookingOrderMapper;
import com.example.tutormall.module.order.mapper.OrderStatusLogMapper;
import com.example.tutormall.module.order.mapper.PaymentRecordMapper;
import com.example.tutormall.module.order.mapper.RefundRecordMapper;
import com.example.tutormall.module.order.service.RefundService;
import com.example.tutormall.module.order.statemachine.OrderStateMachine;
import com.example.tutormall.module.order.vo.RefundVO;
import com.example.tutormall.module.schedule.service.ScheduleService;
import com.example.tutormall.module.teacher.entity.TeacherProfile;
import com.example.tutormall.module.teacher.mapper.TeacherProfileMapper;
import com.example.tutormall.module.user.entity.SysUser;
import com.example.tutormall.module.user.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 退款服务实现
 * <p>规则：距开课 ≥ 24 小时全额退；不足 24 小时扣 20% 违约金；
 * 老师拒单/取消一律全额退。所有退款都要管理员审核后才真正到账。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RefundServiceImpl implements RefundService {

    private final RefundRecordMapper refundMapper;
    private final BookingOrderMapper orderMapper;
    private final PaymentRecordMapper paymentMapper;
    private final OrderStatusLogMapper statusLogMapper;
    private final TeacherProfileMapper teacherProfileMapper;
    private final SysUserMapper sysUserMapper;
    private final OrderStateMachine stateMachine;
    private final ScheduleService scheduleService;
    private final MessageService messageService;
    private final PayProperties payProperties;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long applyByParent(Long orderId, String reason) {
        BookingOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException(ResultCode.ORDER_NOT_FOUND);
        }
        if (!Objects.equals(order.getParentId(), SecurityUtils.getUserId())) {
            throw new BizException(ResultCode.ORDER_NOT_OWNER);
        }
        if (!Objects.equals(order.getStatus(), OrderStatusEnum.PAID.getCode())
                && !Objects.equals(order.getStatus(), OrderStatusEnum.TEACHER_CONFIRMED.getCode())) {
            throw new BizException(ResultCode.ORDER_STATUS_ILLEGAL, "当前订单状态不支持取消退款");
        }
        ensureNoProcessingRefund(orderId);

        long hours = ChronoUnit.HOURS.between(LocalDateTime.now(),
                LocalDateTime.of(order.getTeachDate(), order.getStartTime()));
        BigDecimal penalty = RefundCalculator.penalty(order.getPayAmount(),
                payProperties.getPenaltyRate(), hours, payProperties.getFreeCancelHours());
        BigDecimal refundAmount = RefundCalculator.refundAmount(order.getPayAmount(), penalty);

        String remark = hours < payProperties.getFreeCancelHours()
                ? String.format("距开课不足 %d 小时，扣除 %s 元违约金", payProperties.getFreeCancelHours(), penalty)
                : String.format("距开课超过 %d 小时，全额退款", payProperties.getFreeCancelHours());

        return createRefund(order, reason, 1, refundAmount, penalty, SecurityUtils.getUserId(), 1, remark);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long applyByTeacher(Long orderId, String reason, Long teacherUserId) {
        BookingOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException(ResultCode.ORDER_NOT_FOUND);
        }
        ensureNoProcessingRefund(orderId);
        return createRefund(order, reason, 2, order.getPayAmount(), BigDecimal.ZERO,
                teacherUserId, 2, "老师取消课程，全额退款");
    }

    @Override
    public PageResult<RefundVO> adminPage(Integer status, PageQuery query) {
        Page<RefundRecord> page = query.toPage();
        var wrapper = Wrappers.<RefundRecord>lambdaQuery().orderByDesc(RefundRecord::getCreateTime);
        if (status != null) {
            wrapper.eq(RefundRecord::getStatus, status);
        }
        IPage<RefundRecord> result = refundMapper.selectPage(page, wrapper);
        return buildPageResult(result);
    }

    @Override
    public RefundVO detail(Long refundId) {
        RefundRecord refund = refundMapper.selectById(refundId);
        if (refund == null) {
            throw new BizException(ResultCode.REFUND_NOT_FOUND);
        }
        return toVOList(List.of(refund)).get(0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long refundId, boolean approved, String remark) {
        RefundRecord refund = refundMapper.selectById(refundId);
        if (refund == null) {
            throw new BizException(ResultCode.REFUND_NOT_FOUND);
        }
        if (!Objects.equals(refund.getStatus(), RefundStatusEnum.PENDING.getCode())) {
            throw new BizException(ResultCode.REFUND_STATUS_ERROR);
        }
        if (!approved && !StringUtils.hasText(remark)) {
            throw new BizException(ResultCode.PARAM_ERROR, "驳回时必须填写原因");
        }

        BookingOrder order = orderMapper.selectById(refund.getOrderId());
        if (order == null) {
            throw new BizException(ResultCode.ORDER_NOT_FOUND);
        }

        LocalDateTime now = LocalDateTime.now();
        Long auditorId = SecurityUtils.getUserId();

        if (approved) {
            String channelNo = "MOCKREFUND" + refund.getRefundNo();
            int rows = refundMapper.casAudit(refund.getId(), RefundStatusEnum.PENDING.getCode(),
                    RefundStatusEnum.SUCCESS.getCode(), auditorId, now, remark, now, channelNo);
            if (rows == 0) {
                throw new BizException(ResultCode.REFUND_STATUS_ERROR, "退款单状态已变更，请刷新后重试");
            }

            PaymentRecord payment = paymentMapper.selectOne(Wrappers.<PaymentRecord>lambdaQuery()
                    .eq(PaymentRecord::getOrderId, order.getId())
                    .eq(PaymentRecord::getStatus, PayStatusEnum.SUCCESS.getCode())
                    .last("LIMIT 1"));
            if (payment != null) {
                payment.setStatus(PayStatusEnum.REFUNDED.getCode());
                paymentMapper.updateById(payment);
            }

            stateMachine.transit(order, OrderEventEnum.REFUND_SUCCESS, auditorId, 4, remark);
            orderMapper.update(null, Wrappers.<BookingOrder>lambdaUpdate()
                    .eq(BookingOrder::getId, order.getId())
                    .set(BookingOrder::getRefundStatus, 2)
                    .set(BookingOrder::getCancelTime, now)
                    .set(BookingOrder::getCancelReason, refund.getReason())
                    .set(BookingOrder::getCancelBy, refund.getRefundType() <= 3 ? refund.getRefundType() : 4));

            scheduleService.releaseBySchedule(order.getScheduleId());

            messageService.send(order.getParentId(), MessageTypeEnum.REFUND, "退款已到账",
                    String.format("订单 %s 的退款 %s 元已原路退回。", order.getOrderNo(), refund.getRefundAmount()),
                    order.getId(), "order");
            TeacherProfile teacher = teacherProfileMapper.selectById(order.getTeacherId());
            if (teacher != null) {
                messageService.send(teacher.getUserId(), MessageTypeEnum.REFUND, "订单已退款",
                        String.format("订单 %s 已完成退款，对应时段已重新开放预约。", order.getOrderNo()),
                        order.getId(), "order");
            }
            log.info("退款审核通过：refundNo={}，amount={}", refund.getRefundNo(), refund.getRefundAmount());
        } else {
            int rows = refundMapper.casAudit(refund.getId(), RefundStatusEnum.PENDING.getCode(),
                    RefundStatusEnum.REJECTED.getCode(), auditorId, now, remark, null, null);
            if (rows == 0) {
                throw new BizException(ResultCode.REFUND_STATUS_ERROR, "退款单状态已变更，请刷新后重试");
            }

            // 回到进入退款前的状态，退款驳回不影响原订单继续履约
            Integer backStatus = statusLogMapper.selectStatusBeforeRefunding(order.getId(),
                    OrderStatusEnum.REFUNDING.getCode());
            Integer target = backStatus == null ? OrderStatusEnum.PAID.getCode() : backStatus;
            stateMachine.transit(order, OrderEventEnum.REFUND_REJECT, target, auditorId, 4, remark);
            orderMapper.update(null, Wrappers.<BookingOrder>lambdaUpdate()
                    .eq(BookingOrder::getId, order.getId())
                    .set(BookingOrder::getRefundStatus, 0));

            messageService.send(order.getParentId(), MessageTypeEnum.REFUND, "退款申请被驳回",
                    String.format("订单 %s 的退款申请未通过：%s", order.getOrderNo(), remark),
                    order.getId(), "order");
        }
    }

    @Override
    public RefundVO getByOrderId(Long orderId) {
        RefundRecord refund = refundMapper.selectOne(Wrappers.<RefundRecord>lambdaQuery()
                .eq(RefundRecord::getOrderId, orderId)
                .orderByDesc(RefundRecord::getId)
                .last("LIMIT 1"));
        return refund == null ? null : toVOList(List.of(refund)).get(0);
    }

    // ------------------------------------------------------------------

    private Long createRefund(BookingOrder order, String reason, int refundType,
                              BigDecimal refundAmount, BigDecimal penalty,
                              Long applyUserId, int operatorType, String remark) {
        LocalDateTime now = LocalDateTime.now();
        RefundRecord refund = new RefundRecord();
        refund.setRefundNo(BizNoGenerator.generate("R"));
        refund.setOrderId(order.getId());
        refund.setOrderNo(order.getOrderNo());
        refund.setApplyUserId(applyUserId);
        refund.setTeacherId(order.getTeacherId());
        refund.setRefundAmount(refundAmount);
        refund.setPenaltyAmount(penalty);
        refund.setRefundType(refundType);
        refund.setReason(reason);
        refund.setStatus(RefundStatusEnum.PENDING.getCode());
        try {
            refundMapper.insert(refund);
        } catch (DuplicateKeyException e) {
            // uk_active_order：同一订单已存在处理中的退款单
            throw new BizException(ResultCode.REFUND_EXISTS);
        }

        stateMachine.transit(order, OrderEventEnum.CANCEL_PAID, applyUserId, operatorType, remark);
        orderMapper.update(null, Wrappers.<BookingOrder>lambdaUpdate()
                .eq(BookingOrder::getId, order.getId())
                .set(BookingOrder::getRefundStatus, 1));

        TeacherProfile teacher = teacherProfileMapper.selectById(order.getTeacherId());
        if (teacher != null) {
            messageService.send(teacher.getUserId(), MessageTypeEnum.REFUND, "订单进入退款流程",
                    String.format("订单 %s 已申请退款，原因：%s", order.getOrderNo(),
                            StringUtils.hasText(reason) ? reason : "未填写"),
                    order.getId(), "order");
        }
        return refund.getId();
    }

    private void ensureNoProcessingRefund(Long orderId) {
        Long count = refundMapper.countProcessing(orderId);
        if (count != null && count > 0) {
            throw new BizException(ResultCode.REFUND_EXISTS);
        }
    }

    private PageResult<RefundVO> buildPageResult(IPage<RefundRecord> page) {
        List<RefundVO> records = toVOList(page.getRecords());
        PageResult<RefundVO> result = new PageResult<>();
        result.setTotal(page.getTotal());
        result.setPageNum(page.getCurrent());
        result.setPageSize(page.getSize());
        result.setRecords(records);
        return result;
    }

    private List<RefundVO> toVOList(List<RefundRecord> refunds) {
        if (refunds.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> orderIds = refunds.stream().map(RefundRecord::getOrderId)
                .distinct().collect(Collectors.toList());
        Map<Long, BookingOrder> orderMap = orderMapper.selectBatchIds(orderIds).stream()
                .collect(Collectors.toMap(BookingOrder::getId, Function.identity(), (a, b) -> a));

        List<Long> teacherIds = orderMap.values().stream().map(BookingOrder::getTeacherId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, TeacherProfile> teacherMap = teacherIds.isEmpty() ? Map.of()
                : teacherProfileMapper.selectBatchIds(teacherIds).stream()
                .collect(Collectors.toMap(TeacherProfile::getId, Function.identity(), (a, b) -> a));

        List<Long> parentIds = orderMap.values().stream().map(BookingOrder::getParentId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, SysUser> parentMap = parentIds.isEmpty() ? Map.of()
                : sysUserMapper.selectBatchIds(parentIds).stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity(), (a, b) -> a));

        List<RefundVO> result = new ArrayList<>(refunds.size());
        for (RefundRecord refund : refunds) {
            RefundVO vo = new RefundVO();
            vo.setId(refund.getId());
            vo.setRefundNo(refund.getRefundNo());
            vo.setOrderNo(refund.getOrderNo());
            vo.setRefundAmount(refund.getRefundAmount());
            vo.setPenaltyAmount(refund.getPenaltyAmount());
            vo.setRefundType(refund.getRefundType());
            vo.setRefundTypeDesc(refundTypeDesc(refund.getRefundType()));
            vo.setReason(refund.getReason());
            vo.setStatus(refund.getStatus());
            vo.setStatusDesc(RefundStatusEnum.descOf(refund.getStatus()));
            vo.setAuditRemark(refund.getAuditRemark());
            vo.setCreateTime(refund.getCreateTime());
            vo.setAuditTime(refund.getAuditTime());
            vo.setRefundTime(refund.getRefundTime());

            BookingOrder order = orderMap.get(refund.getOrderId());
            if (order != null) {
                vo.setOrderSummary(String.format("%s %s %s~%s",
                        order.getStudentName(), order.getTeachDate(),
                        order.getStartTime(), order.getEndTime()));
                TeacherProfile teacher = teacherMap.get(order.getTeacherId());
                vo.setTeacherName(teacher == null ? "" : teacher.getRealName());
                SysUser parent = parentMap.get(order.getParentId());
                vo.setParentNickname(parent == null ? "" : parent.getNickname());
            }
            result.add(vo);
        }
        return result;
    }

    private String refundTypeDesc(Integer type) {
        if (type == null) {
            return "";
        }
        return switch (type) {
            case 1 -> "家长取消";
            case 2 -> "老师拒单";
            case 3 -> "老师取消";
            case 4 -> "课后争议";
            case 5 -> "管理员强制";
            default -> "";
        };
    }
}
