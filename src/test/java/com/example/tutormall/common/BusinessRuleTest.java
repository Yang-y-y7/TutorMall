package com.example.tutormall.common;

import com.example.tutormall.common.calculator.RefundCalculator;
import com.example.tutormall.common.enums.OrderEventEnum;
import com.example.tutormall.common.enums.OrderStatusEnum;
import com.example.tutormall.common.exception.BizException;
import com.example.tutormall.module.order.statemachine.OrderTransitions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 业务规则单测：订单状态流转、退款违约金
 * <p>这两处规则一旦算错，直接表现为「状态错乱」「多退钱」「少收钱」，
 * 因此用穷举式断言把边界钉死，而不是靠点页面发现。</p>
 */
class BusinessRuleTest {

    /* ==================== 订单状态流转 ==================== */

    @Test
    @DisplayName("待支付：支付、取消、超时关闭、老师拒单四条出路")
    void pendingPayTransitions() {
        int from = OrderStatusEnum.PENDING_PAY.getCode();
        assertEquals(OrderStatusEnum.PAID.getCode(),
                OrderTransitions.resolve(from, OrderEventEnum.PAY_SUCCESS));
        assertEquals(OrderStatusEnum.CANCELLED.getCode(),
                OrderTransitions.resolve(from, OrderEventEnum.CANCEL_UNPAID));
        assertEquals(OrderStatusEnum.CLOSED.getCode(),
                OrderTransitions.resolve(from, OrderEventEnum.TIMEOUT_CLOSE));
        assertEquals(OrderStatusEnum.TEACHER_REJECTED.getCode(),
                OrderTransitions.resolve(from, OrderEventEnum.TEACHER_REJECT));
        assertEquals(4, OrderTransitions.eventCount(from));
    }

    @Test
    @DisplayName("已支付：确认、开课、取消进退款、老师拒单进退款")
    void paidTransitions() {
        int from = OrderStatusEnum.PAID.getCode();
        assertEquals(OrderStatusEnum.TEACHER_CONFIRMED.getCode(),
                OrderTransitions.resolve(from, OrderEventEnum.TEACHER_CONFIRM));
        assertEquals(OrderStatusEnum.IN_SERVICE.getCode(),
                OrderTransitions.resolve(from, OrderEventEnum.START_SERVICE));
        assertEquals(OrderStatusEnum.REFUNDING.getCode(),
                OrderTransitions.resolve(from, OrderEventEnum.CANCEL_PAID));
        assertEquals(OrderStatusEnum.REFUNDING.getCode(),
                OrderTransitions.resolve(from, OrderEventEnum.TEACHER_REJECT));
    }

    @Test
    @DisplayName("主链路：已支付 → 已确认 → 上课中 → 待确认 → 已完成")
    void happyPath() {
        assertEquals(OrderStatusEnum.TEACHER_CONFIRMED.getCode(),
                OrderTransitions.resolve(OrderStatusEnum.PAID.getCode(), OrderEventEnum.TEACHER_CONFIRM));
        assertEquals(OrderStatusEnum.IN_SERVICE.getCode(),
                OrderTransitions.resolve(OrderStatusEnum.TEACHER_CONFIRMED.getCode(), OrderEventEnum.START_SERVICE));
        assertEquals(OrderStatusEnum.PENDING_CONFIRM.getCode(),
                OrderTransitions.resolve(OrderStatusEnum.IN_SERVICE.getCode(), OrderEventEnum.END_SERVICE));
        assertEquals(OrderStatusEnum.COMPLETED.getCode(),
                OrderTransitions.resolve(OrderStatusEnum.PENDING_CONFIRM.getCode(), OrderEventEnum.PARENT_CONFIRM));
        assertEquals(OrderStatusEnum.COMPLETED.getCode(),
                OrderTransitions.resolve(OrderStatusEnum.PENDING_CONFIRM.getCode(), OrderEventEnum.AUTO_CONFIRM));
    }

    @Test
    @DisplayName("非法流转必须抛业务异常，不能静默通过")
    void illegalTransitions() {
        // 未支付不能直接开课
        assertThrows(BizException.class, () -> OrderTransitions.resolve(
                OrderStatusEnum.PENDING_PAY.getCode(), OrderEventEnum.START_SERVICE));
        // 已完成的订单不能再取消
        assertThrows(BizException.class, () -> OrderTransitions.resolve(
                OrderStatusEnum.COMPLETED.getCode(), OrderEventEnum.CANCEL_PAID));
        // 已退款是终态，没有任何出边
        assertEquals(0, OrderTransitions.eventCount(OrderStatusEnum.REFUNDED.getCode()));
        // 退款被驳回的目标不固定，由业务层指定，不在允许表里
        assertFalse(OrderTransitions.allows(
                OrderStatusEnum.REFUNDING.getCode(), OrderEventEnum.REFUND_REJECT));
    }

    @Test
    @DisplayName("终态与进行中状态划分正确")
    void statusClassification() {
        assertTrue(OrderStatusEnum.isTerminal(OrderStatusEnum.COMPLETED.getCode()));
        assertTrue(OrderStatusEnum.isTerminal(OrderStatusEnum.REFUNDED.getCode()));
        assertFalse(OrderStatusEnum.isTerminal(OrderStatusEnum.IN_SERVICE.getCode()));
        assertTrue(OrderStatusEnum.isPaidActive(OrderStatusEnum.TEACHER_CONFIRMED.getCode()));
        assertFalse(OrderStatusEnum.isPaidActive(OrderStatusEnum.PENDING_PAY.getCode()));
    }

    /* ==================== 退款违约金 ==================== */

    @Test
    @DisplayName("距开课 ≥ 24 小时：零违约金，全额退")
    void refundWithoutPenalty() {
        BigDecimal pay = new BigDecimal("150.00");
        BigDecimal penalty = RefundCalculator.penalty(pay, new BigDecimal("0.20"), 24, 24);
        assertEquals(new BigDecimal("0.00"), penalty);
        assertEquals(new BigDecimal("150.00"), RefundCalculator.refundAmount(pay, penalty));

        // 25 小时、72 小时同理
        assertEquals(new BigDecimal("0.00"),
                RefundCalculator.penalty(pay, new BigDecimal("0.20"), 72, 24));
    }

    @Test
    @DisplayName("距开课不足 24 小时：扣 20% 违约金")
    void refundWithPenalty() {
        BigDecimal pay = new BigDecimal("150.00");
        BigDecimal penalty = RefundCalculator.penalty(pay, new BigDecimal("0.20"), 12, 24);
        assertEquals(new BigDecimal("30.00"), penalty);
        assertEquals(new BigDecimal("120.00"), RefundCalculator.refundAmount(pay, penalty));

        // 已过上课时间同样扣违约金
        BigDecimal afterClass = RefundCalculator.penalty(pay, new BigDecimal("0.20"), -3, 24);
        assertEquals(new BigDecimal("30.00"), afterClass);
    }

    @Test
    @DisplayName("违约金不会超过实付金额，退款不会为负")
    void refundBoundaries() {
        BigDecimal pay = new BigDecimal("100.00");
        BigDecimal penalty = RefundCalculator.penalty(pay, new BigDecimal("1.50"), 1, 24);
        assertEquals(new BigDecimal("100.00"), penalty);
        assertEquals(new BigDecimal("0.00"), RefundCalculator.refundAmount(pay, penalty));

        assertEquals(new BigDecimal("0.00"),
                RefundCalculator.refundAmount(null, BigDecimal.ZERO));
        assertDoesNotThrow(() -> RefundCalculator.penalty(pay, null, 1, 24));
    }
}
