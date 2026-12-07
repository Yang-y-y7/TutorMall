package com.example.tutormall.module.schedule.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Schema(description = "单个时段新增")
public class ScheduleSingleDTO {

    @Schema(description = "课程ID", example = "1")
    @NotNull(message = "请选择课程")
    private Long courseId;

    @Schema(description = "上课日期", example = "2026-10-25")
    @NotNull(message = "请选择上课日期")
    private LocalDate teachDate;

    @Schema(description = "开始时间", example = "14:00")
    @NotNull(message = "请填写开始时间")
    private LocalTime startTime;

    @Schema(description = "结束时间", example = "15:00")
    @NotNull(message = "请填写结束时间")
    private LocalTime endTime;

    @Schema(description = "价格，不填则取课程价格", example = "120")
    private BigDecimal price;

    @Schema(description = "备注")
    @Size(max = 255, message = "备注不能超过 255 个字符")
    private String remark;
}
