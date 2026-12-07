package com.example.tutormall.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 交易相关参数，统一从 application.yml 的 tutor.pay 读取
 */
@Data
@Component
@ConfigurationProperties(prefix = "tutor.pay")
public class PayProperties {

    /** 平台抽成比例 */
    private BigDecimal platformFeeRate = new BigDecimal("0.10");

    /** 待支付订单超时分钟数 */
    private int orderExpireMinutes = 15;

    /** 课程结束后自动确认天数 */
    private int autoConfirmDays = 7;

    /** 开课前多少小时可全额退款 */
    private int freeCancelHours = 24;

    /** 未达全额退款时限时的违约金比例 */
    private BigDecimal penaltyRate = new BigDecimal("0.20");
}
