package com.example.tutormall.module.order.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.tutormall.common.enums.MessageTypeEnum;
import com.example.tutormall.common.enums.OrderEventEnum;
import com.example.tutormall.common.enums.OrderStatusEnum;
import com.example.tutormall.common.enums.PayStatusEnum;
import com.example.tutormall.common.exception.BizException;
import com.example.tutormall.common.result.ResultCode;
import com.example.tutormall.common.utils.BizNoGenerator;
import com.example.tutormall.common.utils.SecurityUtils;
import com.example.tutormall.module.message.service.MessageService;
import com.example.tutormall.module.order.entity.BookingOrder;
import com.example.tutormall.module.order.entity.PaymentRecord;
import com.example.tutormall.module.order.mapper.BookingOrderMapper;
import com.example.tutormall.module.order.mapper.PaymentRecordMapper;
import com.example.tutormall.module.order.mq.RedisDelayQueue;
import com.example.tutormall.module.order.service.PaymentService;
import com.example.tutormall.module.order.statemachine.OrderStateMachine;
import com.example.tutormall.module.order.vo.PayResultVO;
import com.example.tutormall.module.schedule.service.ScheduleService;
import com.example.tutormall.module.teacher.entity.TeacherProfile;
import com.example.tutormall.module.teacher.mapper.TeacherProfileMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * 模拟支付实现
 * <p>虽然是模拟，但流程与真实渠道一致：先建支付单 → 第三方回调 → 幂等校验 → 推进订单状态 → 释放延迟队列。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final PaymentRecordMapper paymentMapper;
    private final BookingOrderMapper orderMapper;
    private final TeacherProfileMapper teacherProfileMapper;
    private final OrderStateMachine stateMachine;
    private final ScheduleService scheduleService;
    private final MessageService messageService;
    private final RedisDelayQueue delayQueue;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PayResultVO createPayment(Long orderId, Integer payType) {
        BookingOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException(ResultCode.ORDER_NOT_FOUND);
        }
        if (!Objects.equals(order.getParentId(), SecurityUtils.getUserId())) {
            throw new BizException(ResultCode.ORDER_NOT_OWNER);
        }
        if (Objects.equals(order.getStatus(), OrderStatusEnum.PAID.getCode())) {
            throw new BizException(ResultCode.ORDER_STATUS_ILLEGAL, "该订单已支付");
        }
        if (!Objects.equals(order.getStatus(), OrderStatusEnum.PENDING_PAY.getCode())) {
            throw new BizException(ResultCode.ORDER_STATUS_ILLEGAL);
        }
        if (order.getExpireTime() != null && order.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new BizException(ResultCode.ORDER_EXPIRED);
        }

        // 同一订单只保留一个待支付流水，重复点击直接复用
        PaymentRecord existing = paymentMapper.selectOne(Wrappers.<PaymentRecord>lambdaQuery()
                .eq(PaymentRecord::getOrderId, orderId)
                .eq(PaymentRecord::getStatus, PayStatusEnum.WAITING.getCode())
                .orderByDesc(PaymentRecord::getId)
                .last("LIMIT 1"));
        if (existing != null) {
            return toResult(existing, order);
        }

        PaymentRecord record = new PaymentRecord();
        record.setPayNo(BizNoGenerator.generate("P"));
        record.setOrderId(order.getId());
        record.setOrderNo(order.getOrderNo());
        record.setUserId(order.getParentId());
        record.setPayType(payType);
        record.setAmount(order.getPayAmount());
        record.setStatus(PayStatusEnum.WAITING.getCode());
        record.setIdempotentKey("PAY:" + order.getOrderNo());
        paymentMapper.insert(record);

        return toResult(record, order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void mockCallback(String payNo) {
        PaymentRecord payment = paymentMapper.selectOne(Wrappers.<PaymentRecord>lambdaQuery()
                .eq(PaymentRecord::getPayNo, payNo));
        if (payment == null) {
            throw new BizException(ResultCode.PAY_RECORD_NOT_FOUND);
        }
        // 幂等：重复回调直接返回成功，不再推进状态
        if (Objects.equals(payment.getStatus(), PayStatusEnum.SUCCESS.getCode())) {
            log.info("支付回调重复到达，已忽略。payNo={}", payNo);
            return;
        }
        if (!Objects.equals(payment.getStatus(), PayStatusEnum.WAITING.getCode())) {
            throw new BizException(ResultCode.PAY_STATUS_ERROR);
        }

        BookingOrder order = orderMapper.selectById(payment.getOrderId());
        if (order == null) {
            throw new BizException(ResultCode.ORDER_NOT_FOUND);
        }

        LocalDateTime now = LocalDateTime.now();
        if (Objects.equals(order.getStatus(), OrderStatusEnum.PENDING_PAY.getCode())) {
            if (order.getExpireTime() != null && order.getExpireTime().isBefore(now)) {
                throw new BizException(ResultCode.ORDER_EXPIRED);
            }
            stateMachine.transit(order, OrderEventEnum.PAY_SUCCESS, order.getParentId(), 1, "模拟支付成功");
        } else if (!Objects.equals(order.getStatus(), OrderStatusEnum.PAID.getCode())) {
            throw new BizException(ResultCode.ORDER_STATUS_ILLEGAL, "订单当前状态不可支付");
        }

        payment.setStatus(PayStatusEnum.SUCCESS.getCode());
        payment.setPayTime(now);
        payment.setCallbackTime(now);
        payment.setChannelTradeNo("MOCK" + order.getOrderNo());
        payment.setCallbackContent(buildCallbackContent(payment, now));
        paymentMapper.updateById(payment);

        // 支付成功：锁定转已约、撤销超时任务
        scheduleService.confirmBooked(order.getScheduleId(), order.getId());
        delayQueue.remove(order.getOrderNo());

        orderMapper.update(null, Wrappers.<BookingOrder>lambdaUpdate()
                .eq(BookingOrder::getId, order.getId())
                .set(BookingOrder::getPayTime, now)
                .set(BookingOrder::getPayType, payment.getPayType()));

        TeacherProfile teacher = teacherProfileMapper.selectById(order.getTeacherId());
        if (teacher != null) {
            messageService.send(teacher.getUserId(), MessageTypeEnum.ORDER, "收到新的课程预约",
                    String.format("家长已为学员「%s」预约 %s %s，请及时确认接单。",
                            order.getStudentName(), order.getTeachDate(), order.getStartTime()),
                    order.getId(), "order");
        }
        messageService.send(order.getParentId(), MessageTypeEnum.ORDER, "支付成功",
                String.format("订单 %s 已支付成功，等待老师确认。", order.getOrderNo()),
                order.getId(), "order");

        log.info("模拟支付成功：orderNo={}，payNo={}，amount={}", order.getOrderNo(), payNo, payment.getAmount());
    }

    @Override
    public PayResultVO getByOrder(Long orderId) {
        PaymentRecord record = paymentMapper.selectOne(Wrappers.<PaymentRecord>lambdaQuery()
                .eq(PaymentRecord::getOrderId, orderId)
                .orderByDesc(PaymentRecord::getId)
                .last("LIMIT 1"));
        if (record == null) {
            return null;
        }
        BookingOrder order = orderMapper.selectById(orderId);
        return toResult(record, order);
    }

    private PayResultVO toResult(PaymentRecord record, BookingOrder order) {
        PayResultVO vo = new PayResultVO();
        vo.setPayNo(record.getPayNo());
        vo.setOrderNo(record.getOrderNo());
        vo.setAmount(record.getAmount());
        vo.setPayType(record.getPayType());
        vo.setStatus(record.getStatus());
        vo.setExpireTime(order == null ? null : order.getExpireTime());
        return vo;
    }

    private String buildCallbackContent(PaymentRecord payment, LocalDateTime now) {
        return String.format("{\"payNo\":\"%s\",\"orderNo\":\"%s\",\"tradeStatus\":\"SUCCESS\","
                        + "\"amount\":%s,\"channelTradeNo\":\"MOCK%s\",\"callbackTime\":\"%s\"}",
                payment.getPayNo(), payment.getOrderNo(), payment.getAmount(),
                payment.getOrderNo(), now.format(TS));
    }
}
