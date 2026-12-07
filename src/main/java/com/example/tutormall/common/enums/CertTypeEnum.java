package com.example.tutormall.common.enums;

import lombok.Getter;

/**
 * 老师认证材料类型（面向在校大学生）
 */
@Getter
public enum CertTypeEnum {

    STUDENT_CARD(1, "学生证"),
    XUEXIN_REPORT(2, "学信网在线验证报告"),
    ID_CARD(3, "身份证"),
    TRANSCRIPT(4, "成绩单"),
    TEACHER_CERT(5, "教师资格证"),
    OTHER(6, "其他");

    private final Integer code;
    private final String desc;

    CertTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static String descOf(Integer code) {
        CertTypeEnum value = fromCode(code);
        return value == null ? "" : value.desc;
    }

    public static CertTypeEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (CertTypeEnum value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }
}
