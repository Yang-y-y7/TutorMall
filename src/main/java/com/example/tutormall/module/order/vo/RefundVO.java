package com.example.tutormall.module.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "退款单")
public class RefundVO implements Serializable {

    private Long id;

    private String refundNo;

    private String orderNo;

    private BigDecimal refundAmount;

    @Schema(description = "违约金")
    private BigDecimal penaltyAmount;

    private Integer refundType;

    @Schema(description = "退款类型描述")
    private String refundTypeDesc;

    private String reason;

    private Integer status;

    @Schema(description = "退款状态描述")
    private String statusDesc;

    private String auditRemark;

    private LocalDateTime createTime;

    private LocalDateTime auditTime;

    private LocalDateTime refundTime;

    @Schema(description = "订单摘要，审核列表展示用")
    private String orderSummary;

    private String teacherName;

    private String parentNickname;
}
