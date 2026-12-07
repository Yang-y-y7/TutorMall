package com.example.tutormall.common.enums;

import lombok.Getter;

/**
 * 可预约时段状态
 */
@Getter
public enum ScheduleStatusEnum {

    AVAILABLE(0, "可预约"),
    LOCKED(1, "已锁定"),
    BOOKED(2, "已预约"),
    FINISHED(3, "已完成"),
    RELEASED(4, "已取消释放"),
    DISABLED(5, "已停用");

    private final Integer code;
    private final String desc;

    ScheduleStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static String descOf(Integer code) {
        if (code == null) {
            return "";
        }
        for (ScheduleStatusEnum value : values()) {
            if (value.code.equals(code)) {
                return value.desc;
            }
        }
        return "";
    }
}
