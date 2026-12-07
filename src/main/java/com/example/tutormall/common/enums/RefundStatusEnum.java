package com.example.tutormall.common.enums;

import lombok.Getter;

/**
 * 退款单状态
 */
@Getter
public enum RefundStatusEnum {

    PENDING(0, "待审核"),
    APPROVED(1, "已通过，退款中"),
    SUCCESS(2, "退款成功"),
    REJECTED(3, "已驳回"),
    FAILED(4, "退款失败");

    private final Integer code;
    private final String desc;

    RefundStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static String descOf(Integer code) {
        if (code == null) {
            return "";
        }
        for (RefundStatusEnum value : values()) {
            if (value.code.equals(code)) {
                return value.desc;
            }
        }
        return "";
    }
}
