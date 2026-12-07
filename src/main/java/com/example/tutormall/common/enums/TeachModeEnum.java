package com.example.tutormall.common.enums;

import lombok.Getter;

/**
 * 授课方式
 */
@Getter
public enum TeachModeEnum {

    ONLINE(1, "线上"),
    OFFLINE(2, "线下"),
    BOTH(3, "线上/线下均可");

    private final Integer code;
    private final String desc;

    TeachModeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static String descOf(Integer code) {
        TeachModeEnum value = fromCode(code);
        return value == null ? "" : value.desc;
    }

    public static TeachModeEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (TeachModeEnum value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }
}
