package com.example.tutormall.module.teacher.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "可教科目与定价")
public class TeacherSubjectDTO {

    @Schema(description = "科目ID", example = "2")
    @NotNull(message = "请选择科目")
    private Long subjectId;

    @Schema(description = "年级ID", example = "8")
    @NotNull(message = "请选择年级")
    private Long gradeId;

    @Schema(description = "时薪（元/小时）", example = "120")
    @NotNull(message = "请填写时薪")
    @DecimalMin(value = "1", message = "时薪必须大于 0")
    @DecimalMax(value = "5000", message = "时薪超出合理范围")
    private BigDecimal price;
}
