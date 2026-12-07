package com.example.tutormall.module.order.job;

import com.example.tutormall.module.order.mq.RedisDelayQueue;
import com.example.tutormall.module.order.service.OrderService;
import com.example.tutormall.module.schedule.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * 订单相关定时任务
 * <p>三重兜底：延迟队列（秒级）+ 扫表任务（分钟级）+ 锁定释放，任何一环失效都不会让时段被永久占用。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderJob {

    private final OrderService orderService;
    private final ScheduleService scheduleService;
    private final RedisDelayQueue delayQueue;

    /**
     * 消费延迟队列中的超时关单任务
     */
    @Scheduled(fixedDelay = 1000, initialDelay = 20000)
    public void consumeTimeoutQueue() {
        Set<String> due;
        try {
            due = delayQueue.pollDue(50);
        } catch (Exception e) {
            log.warn("延迟队列读取失败", e);
            return;
        }
        for (String orderNo : due) {
            try {
                orderService.closeTimeoutOrder(orderNo);
            } catch (Exception e) {
                log.warn("延迟关单失败 orderNo={}", orderNo, e);
            }
        }
    }

    /**
     * 扫表兜底：Redis 不可用或任务丢失时仍能关单
     */
    @Scheduled(fixedDelay = 60_000, initialDelay = 30_000)
    public void closeExpiredOrders() {
        try {
            int count = orderService.closeExpiredOrders(100);
            if (count > 0) {
                log.info("扫表关闭超时订单 {} 笔", count);
            }
        } catch (Exception e) {
            log.warn("扫表关单失败", e);
        }
    }

    /**
     * 释放超过锁定期的时段
     */
    @Scheduled(fixedDelay = 60_000, initialDelay = 40_000)
    public void releaseExpiredLocks() {
        try {
            int count = scheduleService.releaseExpiredLocks();
            if (count > 0) {
                log.info("释放超期锁定时段 {} 个", count);
            }
        } catch (Exception e) {
            log.warn("释放锁定时段失败", e);
        }
    }

    /**
     * 自动确认：老师标记结束后 7 天家长未确认，则自动完成
     */
    @Scheduled(fixedDelay = 300_000, initialDelay = 60_000)
    public void autoConfirmOrders() {
        try {
            int count = orderService.autoConfirmExpired(100);
            if (count > 0) {
                log.info("自动确认订单 {} 笔", count);
            }
        } catch (Exception e) {
            log.warn("自动确认失败", e);
        }
    }
}
