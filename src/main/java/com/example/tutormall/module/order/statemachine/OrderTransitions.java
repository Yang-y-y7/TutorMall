package com.example.tutormall.module.order.statemachine;

import com.example.tutormall.common.enums.OrderEventEnum;
import com.example.tutormall.common.enums.OrderStatusEnum;
import com.example.tutormall.common.exception.BizException;
import com.example.tutormall.common.result.ResultCode;

import java.util.HashMap;
import java.util.Map;

/**
 * 订单状态流转规则（纯函数）
 * <p>把「允许表 + 解析」从 Service 里剥离出来，不依赖任何 Bean，
 * 这样状态机本身可以被单元测试穷举覆盖，而不是只能靠点页面验证。</p>
 */
public final class OrderTransitions {

    private static final Map<Integer, Map<OrderEventEnum, Integer>> ALLOWED = build();

    private OrderTransitions() {
    }

    /**
     * 解析目标状态，不允许则抛业务异常
     */
    public static Integer resolve(Integer fromStatus, OrderEventEnum event) {
        Map<OrderEventEnum, Integer> events = ALLOWED.get(fromStatus);
        if (events == null || !events.containsKey(event)) {
            throw new BizException(ResultCode.ORDER_STATUS_ILLEGAL,
                    "当前状态「" + OrderStatusEnum.descOf(fromStatus)
                            + "」不允许执行「" + event.getDesc() + "」");
        }
        return events.get(event);
    }

    /**
     * 是否允许流转（不抛异常版本）
     */
    public static boolean allows(Integer fromStatus, OrderEventEnum event) {
        Map<OrderEventEnum, Integer> events = ALLOWED.get(fromStatus);
        return events != null && events.containsKey(event);
    }

    /**
     * 某状态下可执行的事件数量，用于自检与文档生成
     */
    public static int eventCount(Integer fromStatus) {
        Map<OrderEventEnum, Integer> events = ALLOWED.get(fromStatus);
        return events == null ? 0 : events.size();
    }

    private static Map<Integer, Map<OrderEventEnum, Integer>> build() {
        Map<Integer, Map<OrderEventEnum, Integer>> map = new HashMap<>();

        map.put(OrderStatusEnum.PENDING_PAY.getCode(), Map.of(
                OrderEventEnum.PAY_SUCCESS, OrderStatusEnum.PAID.getCode(),
                OrderEventEnum.CANCEL_UNPAID, OrderStatusEnum.CANCELLED.getCode(),
                OrderEventEnum.TIMEOUT_CLOSE, OrderStatusEnum.CLOSED.getCode(),
                OrderEventEnum.TEACHER_REJECT, OrderStatusEnum.TEACHER_REJECTED.getCode()));

        map.put(OrderStatusEnum.PAID.getCode(), Map.of(
                OrderEventEnum.TEACHER_CONFIRM, OrderStatusEnum.TEACHER_CONFIRMED.getCode(),
                OrderEventEnum.START_SERVICE, OrderStatusEnum.IN_SERVICE.getCode(),
                OrderEventEnum.CANCEL_PAID, OrderStatusEnum.REFUNDING.getCode(),
                OrderEventEnum.TEACHER_REJECT, OrderStatusEnum.REFUNDING.getCode()));

        map.put(OrderStatusEnum.TEACHER_CONFIRMED.getCode(), Map.of(
                OrderEventEnum.START_SERVICE, OrderStatusEnum.IN_SERVICE.getCode(),
                OrderEventEnum.CANCEL_PAID, OrderStatusEnum.REFUNDING.getCode(),
                OrderEventEnum.TEACHER_REJECT, OrderStatusEnum.REFUNDING.getCode()));

        map.put(OrderStatusEnum.IN_SERVICE.getCode(), Map.of(
                OrderEventEnum.END_SERVICE, OrderStatusEnum.PENDING_CONFIRM.getCode()));

        map.put(OrderStatusEnum.PENDING_CONFIRM.getCode(), Map.of(
                OrderEventEnum.PARENT_CONFIRM, OrderStatusEnum.COMPLETED.getCode(),
                OrderEventEnum.AUTO_CONFIRM, OrderStatusEnum.COMPLETED.getCode()));

        map.put(OrderStatusEnum.REFUNDING.getCode(), Map.of(
                OrderEventEnum.REFUND_SUCCESS, OrderStatusEnum.REFUNDED.getCode()));

        return map;
    }
}
