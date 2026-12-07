package com.example.tutormall.common.enums;

import lombok.Getter;

/**
 * 订单状态
 * <p>10 待支付 → 20 已支付 → 25 老师已确认 → 30 上课中 → 40 待家长确认 → 50 已完成；
 * 未支付可取消/超时关闭/老师拒单；已支付取消或老师拒单进入退款流程。</p>
 */
@Getter
public enum OrderStatusEnum {

    PENDING_PAY(10, "待支付", false),
    PAID(20, "已支付待上课", false),
    TEACHER_CONFIRMED(25, "老师已确认", false),
    IN_SERVICE(30, "上课中", false),
    PENDING_CONFIRM(40, "待家长确认", false),
    COMPLETED(50, "已完成", true),
    CANCELLED(60, "已取消", true),
    CLOSED(70, "已关闭", true),
    TEACHER_REJECTED(80, "老师已拒单", true),
    REFUNDING(90, "退款中", false),
    REFUNDED(100, "已退款", true);

    private final Integer code;
    private final String desc;
    /** 是否终态：终态订单不再参与超时、自动确认等定时任务 */
    private final boolean terminal;

    OrderStatusEnum(Integer code, String desc, boolean terminal) {
        this.code = code;
        this.desc = desc;
        this.terminal = terminal;
    }

    public static OrderStatusEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (OrderStatusEnum value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }

    public static String descOf(Integer code) {
        OrderStatusEnum value = fromCode(code);
        return value == null ? "" : value.desc;
    }

    public static boolean isTerminal(Integer code) {
        OrderStatusEnum value = fromCode(code);
        return value != null && value.terminal;
    }

    /** 是否属于「已付款、尚未结束」区间，用于判断能否确认完成 */
    public static boolean isPaidActive(Integer code) {
        return code != null && (code == 20 || code == 25 || code == 30 || code == 40);
    }
}
