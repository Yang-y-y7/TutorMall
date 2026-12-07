package com.example.tutormall.module.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.example.tutormall.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 退款单
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("refund_record")
public class RefundRecord extends BaseEntity {

    private String refundNo;

    private Long orderId;

    private String orderNo;

    private Long paymentId;

    private Long applyUserId;

    private Long teacherId;

    private BigDecimal refundAmount;

    private BigDecimal penaltyAmount;

    /** 1家长取消 2老师拒单 3老师取消 4课后争议 5管理员强制 */
    private Integer refundType;

    private String reason;

    private String images;

    /** 0待审核 1通过退款中 2退款成功 3已驳回 4退款失败 */
    private Integer status;

    private Long auditUserId;

    private LocalDateTime auditTime;

    private String auditRemark;

    private LocalDateTime refundTime;

    private String channelRefundNo;
}
