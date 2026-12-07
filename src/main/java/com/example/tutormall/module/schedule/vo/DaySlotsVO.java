package com.example.tutormall.module.schedule.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
@Schema(description = "某天的可约时段")
public class DaySlotsVO implements Serializable {

    private LocalDate date;

    @Schema(description = "星期描述，如「周六」")
    private String weekdayDesc;

    private List<Slot> slots;

    @Data
    @Schema(description = "可约时段")
    public static class Slot implements Serializable {
        private Long id;
        private Long courseId;
        private String courseName;
        private LocalTime startTime;
        private LocalTime endTime;
        private BigDecimal price;
    }
}
