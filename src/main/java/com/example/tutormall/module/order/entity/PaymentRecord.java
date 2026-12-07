package com.example.tutormall.module.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.example.tutormall.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付流水（模拟支付，但字段与真实渠道一致）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("payment_record")
public class PaymentRecord extends BaseEntity {

    private String payNo;

    private Long orderId;

    private String orderNo;

    private Long userId;

    /** 1模拟微信 2模拟支付宝 */
    private Integer payType;

    private BigDecimal amount;

    private String channelTradeNo;

    /** 0待支付 1成功 2失败 3已退款 4部分退款 */
    private Integer status;

    private LocalDateTime payTime;

    private LocalDateTime callbackTime;

    /** 模拟回调报文，答辩时可展示 */
    private String callbackContent;

    /** 幂等键：同一笔支付重复回调只会生效一次 */
    private String idempotentKey;
}
