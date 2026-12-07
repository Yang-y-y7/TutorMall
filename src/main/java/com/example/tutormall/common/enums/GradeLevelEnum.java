package com.example.tutormall.common.enums;

import lombok.Getter;

/**
 * 当前在读年级（家教老师为在校大学生）
 */
@Getter
public enum GradeLevelEnum {

    FRESHMAN(1, "大一"),
    SOPHOMORE(2, "大二"),
    JUNIOR(3, "大三"),
    SENIOR(4, "大四"),
    POSTGRAD_FIRST(5, "研一"),
    POSTGRAD_SECOND(6, "研二"),
    POSTGRAD_THIRD(7, "研三");

    private final Integer code;
    private final String desc;

    GradeLevelEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static String descOf(Integer code) {
        GradeLevelEnum value = fromCode(code);
        return value == null ? "" : value.desc;
    }

    public static GradeLevelEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (GradeLevelEnum value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }
}
