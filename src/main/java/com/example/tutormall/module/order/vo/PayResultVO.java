package com.example.tutormall.module.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "支付发起结果")
public class PayResultVO implements Serializable {

    private String payNo;

    private String orderNo;

    private BigDecimal amount;

    private Integer payType;

    private Integer status;

    @Schema(description = "支付单失效时间")
    private LocalDateTime expireTime;
}
