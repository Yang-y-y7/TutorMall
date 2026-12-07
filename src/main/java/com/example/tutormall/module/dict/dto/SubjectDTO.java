package com.example.tutormall.module.dict.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "科目新增/编辑参数")
public class SubjectDTO {

    @Schema(description = "科目名称", example = "数学")
    @NotBlank(message = "科目名称不能为空")
    @Size(max = 30, message = "科目名称不能超过 30 个字符")
    private String subjectName;

    @Schema(description = "科目编码，唯一", example = "math2")
    @NotBlank(message = "科目编码不能为空")
    @Pattern(regexp = "^[a-z0-9_]{2,30}$", message = "科目编码需为 2-30 位小写字母、数字或下划线")
    private String subjectCode;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "排序值，越小越前")
    private Integer sort;

    @Schema(description = "状态：0 停用，1 启用")
    private Integer status;
}
