package com.example.tutormall.common.enums;

import lombok.Getter;

/**
 * 站内消息类型
 */
@Getter
public enum MessageTypeEnum {

    SYSTEM(1, "系统通知"),
    ORDER(2, "订单消息"),
    AUDIT(3, "审核消息"),
    REFUND(4, "退款消息"),
    REVIEW(5, "评价消息"),
    NOTICE(6, "平台公告"),
    CHAT(7, "聊天消息");

    private final Integer code;
    private final String desc;

    MessageTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static String descOf(Integer code) {
        if (code == null) {
            return "";
        }
        for (MessageTypeEnum value : values()) {
            if (value.code.equals(code)) {
                return value.desc;
            }
        }
        return "";
    }
}
