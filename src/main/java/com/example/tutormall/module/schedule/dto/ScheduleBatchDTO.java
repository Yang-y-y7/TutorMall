package com.example.tutormall.module.schedule.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "按周批量排课")
public class ScheduleBatchDTO {

    @Schema(description = "课程ID", example = "1")
    @NotNull(message = "请选择课程")
    private Long courseId;

    @Schema(description = "开始日期", example = "2026-10-19")
    @NotNull(message = "请选择开始日期")
    private LocalDate startDate;

    @Schema(description = "结束日期", example = "2026-11-15")
    @NotNull(message = "请选择结束日期")
    private LocalDate endDate;

    @Schema(description = "星期几，1=周一 … 7=周日", example = "[6, 7]")
    @NotEmpty(message = "请至少选择一个星期")
    @Size(max = 7, message = "星期取值不正确")
    private List<@Min(1) @Max(7) Integer> weekdays;

    @Schema(description = "每天的时间段")
    @NotEmpty(message = "请至少填写一个时间段")
    @Size(max = 20, message = "单日时间段不能超过 20 个")
    @Valid
    private List<TimeSlotDTO> slots;
}
