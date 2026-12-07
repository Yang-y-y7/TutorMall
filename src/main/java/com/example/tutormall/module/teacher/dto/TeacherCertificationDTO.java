package com.example.tutormall.module.teacher.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "认证材料")
public class TeacherCertificationDTO {

    @Schema(description = "材料类型：1 学生证，2 学信网验证报告，3 身份证，4 成绩单，5 教师资格证，6 其他", example = "1")
    @NotNull(message = "请选择材料类型")
    @Min(value = 1, message = "材料类型取值不正确")
    @Max(value = 6, message = "材料类型取值不正确")
    private Integer certType;

    @Schema(description = "材料名称", example = "华东师范大学学生证")
    @Size(max = 100, message = "材料名称不能超过 100 个字符")
    private String certName;

    @Schema(description = "学号或证书编号", example = "1020123456")
    @Size(max = 100, message = "编号不能超过 100 个字符")
    private String certNo;

    @Schema(description = "文件访问地址", example = "/uploads/2026/10/abcd.jpg")
    @NotBlank(message = "请先上传材料文件")
    private String fileUrl;
}
