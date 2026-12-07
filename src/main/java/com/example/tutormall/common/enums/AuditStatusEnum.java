package com.example.tutormall.common.enums;

import lombok.Getter;

/**
 * 老师入驻审核状态
 */
@Getter
public enum AuditStatusEnum {

    PENDING(0, "待审核"),
    APPROVED(1, "已通过"),
    REJECTED(2, "已驳回");

    private final Integer code;
    private final String desc;

    AuditStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static String descOf(Integer code) {
        AuditStatusEnum value = fromCode(code);
        return value == null ? "" : value.desc;
    }

    public static AuditStatusEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (AuditStatusEnum value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }
}
