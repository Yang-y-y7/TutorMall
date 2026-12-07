package com.example.tutormall.common.enums;

import lombok.Getter;

/**
 * 支付流水状态
 */
@Getter
public enum PayStatusEnum {

    WAITING(0, "待支付"),
    SUCCESS(1, "支付成功"),
    FAILED(2, "支付失败"),
    REFUNDED(3, "已退款"),
    PART_REFUNDED(4, "部分退款");

    private final Integer code;
    private final String desc;

    PayStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static String descOf(Integer code) {
        if (code == null) {
            return "";
        }
        for (PayStatusEnum value : values()) {
            if (value.code.equals(code)) {
                return value.desc;
            }
        }
        return "";
    }
}
