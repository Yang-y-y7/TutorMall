package com.example.tutormall.module.dict.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "年级新增/编辑参数")
public class GradeDTO {

    @Schema(description = "年级名称", example = "初一")
    @NotBlank(message = "年级名称不能为空")
    @Size(max = 30, message = "年级名称不能超过 30 个字符")
    private String gradeName;

    @Schema(description = "年级编码，唯一", example = "g7")
    @NotBlank(message = "年级编码不能为空")
    @Pattern(regexp = "^[a-z0-9_]{2,30}$", message = "年级编码需为 2-30 位小写字母、数字或下划线")
    private String gradeCode;

    @Schema(description = "学段：1 小学，2 初中，3 高中")
    @NotNull(message = "请选择学段")
    @Min(value = 1, message = "学段取值不正确")
    @Max(value = 3, message = "学段取值不正确")
    private Integer stage;

    @Schema(description = "排序值，越小越前")
    private Integer sort;

    @Schema(description = "状态：0 停用，1 启用")
    private Integer status;
}
