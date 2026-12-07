package com.example.tutormall.module.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(description = "订单状态流转记录")
public class OrderStatusLogVO implements Serializable {

    private Integer fromStatus;

    @Schema(description = "原状态描述")
    private String fromStatusDesc;

    private Integer toStatus;

    @Schema(description = "新状态描述")
    private String toStatusDesc;

    private String event;

    @Schema(description = "事件描述")
    private String eventDesc;

    private Integer operatorType;

    @Schema(description = "操作方描述")
    private String operatorTypeDesc;

    private String remark;

    private LocalDateTime createTime;
}
