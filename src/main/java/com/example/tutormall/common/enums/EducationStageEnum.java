package com.example.tutormall.common.enums;

import lombok.Getter;

/**
 * 学历阶段
 */
@Getter
public enum EducationStageEnum {

    UNDERGRADUATE(1, "本科在读"),
    POSTGRADUATE(2, "硕士在读"),
    DOCTOR(3, "博士在读");

    private final Integer code;
    private final String desc;

    EducationStageEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static String descOf(Integer code) {
        EducationStageEnum value = fromCode(code);
        return value == null ? "" : value.desc;
    }

    public static EducationStageEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (EducationStageEnum value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }
}
