package com.example.tutormall.common.enums;

import lombok.Getter;

/**
 * 订单事件：状态机流转的触发动作
 */
@Getter
public enum OrderEventEnum {

    PAY_SUCCESS("PAY_SUCCESS", "支付成功"),
    TEACHER_CONFIRM("TEACHER_CONFIRM", "老师确认接单"),
    TEACHER_REJECT("TEACHER_REJECT", "老师拒单"),
    START_SERVICE("START_SERVICE", "开始上课"),
    END_SERVICE("END_SERVICE", "结束上课"),
    PARENT_CONFIRM("PARENT_CONFIRM", "家长确认完成"),
    AUTO_CONFIRM("AUTO_CONFIRM", "超时自动确认"),
    CANCEL_UNPAID("CANCEL_UNPAID", "未支付取消"),
    CANCEL_PAID("CANCEL_PAID", "已支付取消"),
    TIMEOUT_CLOSE("TIMEOUT_CLOSE", "超时关闭"),
    REFUND_SUCCESS("REFUND_SUCCESS", "退款成功"),
    REFUND_REJECT("REFUND_REJECT", "退款被驳回");

    private final String code;
    private final String desc;

    OrderEventEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static OrderEventEnum fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (OrderEventEnum value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }
}
