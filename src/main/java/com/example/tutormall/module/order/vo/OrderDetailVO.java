package com.example.tutormall.module.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "订单详情")
public class OrderDetailVO extends OrderVO {

    private Long scheduleId;

    private BigDecimal totalAmount;

    private BigDecimal discountAmount;

    private Integer refundStatus;

    private String cancelReason;

    private LocalDateTime cancelTime;

    private LocalDateTime actualStartTime;

    private LocalDateTime actualEndTime;

    private LocalDateTime finishTime;

    private String remark;

    @Schema(description = "状态流转时间轴")
    private List<OrderStatusLogVO> timeline;

    @Schema(description = "退款单，若有")
    private RefundVO refund;
}
