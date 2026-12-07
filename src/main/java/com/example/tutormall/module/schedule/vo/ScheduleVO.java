package com.example.tutormall.module.schedule.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Schema(description = "排课时段（老师视角）")
public class ScheduleVO implements Serializable {

    private Long id;

    private Long courseId;

    private String courseName;

    private LocalDate teachDate;

    private LocalTime startTime;

    private LocalTime endTime;

    private BigDecimal price;

    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    private Long orderId;

    @Schema(description = "该时段的学员姓名，仅已预约时有值")
    private String studentName;

    private String remark;
}
