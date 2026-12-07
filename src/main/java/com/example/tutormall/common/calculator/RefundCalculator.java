package com.example.tutormall.common.calculator;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 退款金额与违约金计算（纯函数，便于单测）
 */
public final class RefundCalculator {

    private RefundCalculator() {
    }

    /**
     * 计算违约金
     *
     * @param payAmount    实付金额
     * @param penaltyRate  违约金比例，0.20 表示 20%
     * @param hoursToClass 距开课还有多少小时，负数表示已过上课时间
     * @param freeHours    可全额退款的提前小时数
     * @return 违约金，不超过实付金额
     */
    public static BigDecimal penalty(BigDecimal payAmount, BigDecimal penaltyRate,
                                     long hoursToClass, int freeHours) {
        BigDecimal zero = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        if (payAmount == null || payAmount.signum() <= 0) {
            return zero;
        }
        if (hoursToClass >= freeHours) {
            return zero;
        }
        BigDecimal rate = penaltyRate == null ? BigDecimal.ZERO : penaltyRate;
        BigDecimal value = payAmount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        return value.compareTo(payAmount) > 0 ? payAmount.setScale(2, RoundingMode.HALF_UP) : value;
    }

    /**
     * 实际退款金额 = 实付 - 违约金
     */
    public static BigDecimal refundAmount(BigDecimal payAmount, BigDecimal penalty) {
        BigDecimal zero = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        if (payAmount == null) {
            return zero;
        }
        BigDecimal value = payAmount.subtract(penalty == null ? BigDecimal.ZERO : penalty);
        return value.signum() < 0 ? zero : value.setScale(2, RoundingMode.HALF_UP);
    }
}
