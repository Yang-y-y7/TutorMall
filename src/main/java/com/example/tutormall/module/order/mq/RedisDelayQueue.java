package com.example.tutormall.module.order.mq;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * 基于 Redis ZSet 的延迟队列
 * <p>member = 订单号，score = 到期时间戳。轮询时用 ZREM 的返回值判定「任务归属」，
 * 多实例部署下同一条任务只会被一个实例消费。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisDelayQueue {

    private static final String KEY = "tm:delay:order:close";

    private final StringRedisTemplate stringRedisTemplate;

    public void push(String member, LocalDateTime executeAt) {
        long score = executeAt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        stringRedisTemplate.opsForZSet().add(KEY, member, score);
    }

    public void remove(String member) {
        stringRedisTemplate.opsForZSet().remove(KEY, member);
    }

    /**
     * 取出到期任务并摘除，只有摘除成功的实例才执行
     */
    public Set<String> pollDue(int limit) {
        long now = System.currentTimeMillis();
        Set<String> members = stringRedisTemplate.opsForZSet().rangeByScore(KEY, 0, now, 0, limit);
        if (members == null || members.isEmpty()) {
            return Collections.emptySet();
        }
        Set<String> owned = new HashSet<>();
        for (String member : members) {
            Long removed = stringRedisTemplate.opsForZSet().remove(KEY, member);
            if (removed != null && removed > 0) {
                owned.add(member);
            }
        }
        return owned;
    }

    public Long size() {
        return stringRedisTemplate.opsForZSet().zCard(KEY);
    }
}
