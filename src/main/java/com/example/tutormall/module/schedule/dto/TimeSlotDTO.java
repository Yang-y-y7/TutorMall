package com.example.tutormall.module.schedule.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalTime;

@Data
@Schema(description = "时间段")
public class TimeSlotDTO {

    @Schema(description = "开始时间", example = "09:00")
    @NotNull(message = "请填写开始时间")
    private LocalTime startTime;

    @Schema(description = "结束时间", example = "10:00")
    @NotNull(message = "请填写结束时间")
    private LocalTime endTime;

    @Schema(description = "该时段价格，不填则取课程价格", example = "120")
    private BigDecimal price;
}
