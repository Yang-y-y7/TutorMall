package com.example.tutormall.common.enums;

import lombok.Getter;

/**
 * 课程类型
 */
@Getter
public enum CourseTypeEnum {

    TRIAL(1, "试听课"),
    ONE_TO_ONE(2, "正式课 1 对 1"),
    SMALL_CLASS(3, "小班课");

    private final Integer code;
    private final String desc;

    CourseTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static String descOf(Integer code) {
        if (code == null) {
            return "";
        }
        for (CourseTypeEnum value : values()) {
            if (value.code.equals(code)) {
                return value.desc;
            }
        }
        return "";
    }
}
