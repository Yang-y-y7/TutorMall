package com.example.tutormall.module.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "发起模拟支付")
public class PayDTO {

    @Schema(description = "支付方式：1 模拟微信，2 模拟支付宝", example = "1")
    @NotNull(message = "请选择支付方式")
    @Min(value = 1, message = "支付方式不正确")
    @Max(value = 2, message = "支付方式不正确")
    private Integer payType;
}
