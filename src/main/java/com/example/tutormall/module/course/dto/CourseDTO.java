package com.example.tutormall.module.course.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "课程新增/编辑参数")
public class CourseDTO {

    @Schema(description = "科目ID", example = "2")
    @NotNull(message = "请选择科目")
    private Long subjectId;

    @Schema(description = "年级ID", example = "8")
    @NotNull(message = "请选择年级")
    private Long gradeId;

    @Schema(description = "课程名称", example = "初二数学同步提升")
    @NotBlank(message = "请填写课程名称")
    @Size(max = 100, message = "课程名称不能超过 100 个字符")
    private String courseName;

    @Schema(description = "课程类型：1 试听，2 正式课 1 对 1，3 小班课", example = "2")
    @NotNull(message = "请选择课程类型")
    @Min(value = 1, message = "课程类型取值不正确")
    @Max(value = 3, message = "课程类型取值不正确")
    private Integer courseType;

    @Schema(description = "单次时长（分钟）", example = "60")
    @NotNull(message = "请填写单次时长")
    @Min(value = 30, message = "单次时长不能少于 30 分钟")
    @Max(value = 180, message = "单次时长不能超过 180 分钟")
    private Integer duration;

    @Schema(description = "单次价格（元）", example = "120")
    @NotNull(message = "请填写价格")
    @DecimalMin(value = "1", message = "价格必须大于 0")
    @DecimalMax(value = "5000", message = "价格超出合理范围")
    private BigDecimal price;

    @Schema(description = "课时包次数", example = "1")
    @Min(value = 1, message = "课时数至少为 1")
    @Max(value = 50, message = "课时数不能超过 50")
    private Integer lessonCount;

    @Schema(description = "有效期天数，0 为不限", example = "0")
    @Min(value = 0, message = "有效期不能为负")
    private Integer validDays;

    @Schema(description = "课程介绍")
    @Size(max = 1000, message = "课程介绍不能超过 1000 个字符")
    private String description;

    @Schema(description = "状态：0 下架，1 上架")
    private Integer status;
}
