package com.example.tutormall.module.order.statemachine;

import com.example.tutormall.common.enums.OrderEventEnum;
import com.example.tutormall.common.enums.OrderStatusEnum;
import com.example.tutormall.common.exception.BizException;
import com.example.tutormall.common.result.ResultCode;
import com.example.tutormall.module.order.entity.BookingOrder;
import com.example.tutormall.module.order.entity.OrderStatusLog;
import com.example.tutormall.module.order.mapper.BookingOrderMapper;
import com.example.tutormall.module.order.mapper.OrderStatusLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 订单状态机
 * <p>允许流转表与解析逻辑在 {@link OrderTransitions} 中（纯函数、可单测），
 * 本类只负责「CAS 更新 + 写状态日志」这两件需要数据库的事。</p>
 *
 * <p>并发正确性：状态更新走 CAS（WHERE status = 当前状态），
 * 两个线程同时推进同一订单时只有一个能成功，另一个收到「订单状态已变更」。</p>
 */
@Component
@RequiredArgsConstructor
public class OrderStateMachine {

    private final BookingOrderMapper orderMapper;
    private final OrderStatusLogMapper statusLogMapper;

    /**
     * 按允许表推演目标状态并落库
     */
    public void transit(BookingOrder order, OrderEventEnum event,
                        Long operatorId, Integer operatorType, String remark) {
        transit(order, event, null, operatorId, operatorType, remark);
    }

    /**
     * @param overrideTarget 目标状态覆盖值，仅用于「退款被驳回」这类目标不固定的场景
     */
    public void transit(BookingOrder order, OrderEventEnum event, Integer overrideTarget,
                        Long operatorId, Integer operatorType, String remark) {
        Integer from = order.getStatus();
        Integer target = overrideTarget != null ? overrideTarget : OrderTransitions.resolve(from, event);

        int rows = OrderStatusEnum.isTerminal(target)
                ? orderMapper.casUpdateToTerminal(order.getId(), from, target)
                : orderMapper.casUpdateStatus(order.getId(), from, target);
        if (rows == 0) {
            throw new BizException(ResultCode.ORDER_STATUS_ILLEGAL, "订单状态已变更，请刷新后重试");
        }

        OrderStatusLog log = new OrderStatusLog();
        log.setOrderId(order.getId());
        log.setOrderNo(order.getOrderNo());
        log.setFromStatus(from);
        log.setToStatus(target);
        log.setEvent(event.getCode());
        log.setOperatorId(operatorId);
        log.setOperatorType(operatorType);
        log.setRemark(remark);
        statusLogMapper.insert(log);

        order.setStatus(target);
        if (OrderStatusEnum.isTerminal(target)) {
            order.setActiveScheduleId(null);
        }
    }

    public boolean canTransit(Integer fromStatus, OrderEventEnum event) {
        return OrderTransitions.allows(fromStatus, event);
    }
}
