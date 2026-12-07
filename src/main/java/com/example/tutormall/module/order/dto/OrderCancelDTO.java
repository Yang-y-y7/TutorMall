package com.example.tutormall.module.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "取消 / 拒单参数")
public class OrderCancelDTO {

    @Schema(description = "取消或拒单原因", example = "孩子临时有事")
    @NotBlank(message = "请填写原因")
    @Size(max = 255, message = "原因不能超过 255 个字符")
    private String reason;
}
