package com.example.tutormall.common.enums;

import lombok.Getter;

/**
 * 用户类型 / 三端身份
 */
@Getter
public enum UserTypeEnum {

    /** 家长：学生端，为孩子找家教 */
    PARENT(1, "家长"),
    /** 家教老师：老师端，在校大学生 */
    TEACHER(2, "家教老师"),
    /** 平台管理员 */
    ADMIN(3, "管理员");

    private final Integer code;
    private final String desc;

    UserTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static UserTypeEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (UserTypeEnum value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }
}
