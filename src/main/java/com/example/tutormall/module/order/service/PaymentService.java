package com.example.tutormall.module.order.service;

import com.example.tutormall.module.order.vo.PayResultVO;

/**
 * 模拟支付服务
 */
public interface PaymentService {

    /**
     * 发起支付：返回支付单号，前端据此调用模拟回调
     */
    PayResultVO createPayment(Long orderId, Integer payType);

    /**
     * 模拟第三方支付回调（幂等：重复回调只生效一次）
     */
    void mockCallback(String payNo);

    /**
     * 查询订单的支付流水
     */
    PayResultVO getByOrder(Long orderId);
}
