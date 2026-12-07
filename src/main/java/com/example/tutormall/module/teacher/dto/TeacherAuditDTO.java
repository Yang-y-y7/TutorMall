package com.example.tutormall.module.teacher.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "老师资质审核参数")
public class TeacherAuditDTO {

    @Schema(description = "是否通过", example = "true")
    @NotNull(message = "请选择审核结果")
    private Boolean approved;

    @Schema(description = "审核意见；驳回时必填", example = "学生证照片模糊，请重新上传")
    @Size(max = 255, message = "审核意见不能超过 255 个字符")
    private String remark;
}
