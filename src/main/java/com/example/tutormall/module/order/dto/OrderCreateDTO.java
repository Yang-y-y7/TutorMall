package com.example.tutormall.module.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "创建订单参数")
public class OrderCreateDTO {

    @Schema(description = "幂等令牌，先调用 /api/parent/orders/token 获取")
    @NotBlank(message = "缺少幂等令牌")
    private String token;

    @Schema(description = "学员ID", example = "1")
    @NotNull(message = "请选择上课的孩子")
    private Long studentId;

    @Schema(description = "课程ID", example = "1")
    @NotNull(message = "请选择课程")
    private Long courseId;

    @Schema(description = "时段ID", example = "1")
    @NotNull(message = "请选择上课时段")
    private Long scheduleId;

    @Schema(description = "联系手机号", example = "13800000001")
    @NotBlank(message = "请填写联系手机号")
    private String contactPhone;

    @Schema(description = "备注")
    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;
}
