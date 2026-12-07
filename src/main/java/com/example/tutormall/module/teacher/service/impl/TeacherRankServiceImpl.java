package com.example.tutormall.module.teacher.service.impl;

import com.example.tutormall.common.constant.RedisKeyConstant;
import com.example.tutormall.module.teacher.service.TeacherRankService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.IsoFields;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 热门老师周榜
 * <p>用 ZSet 的 ZINCRBY 实时累加浏览量，取榜时 ZREVRANGE 直接拿前 N，
 * 不需要每次对订单表做 GROUP BY 排序。榜单按 ISO 周分桶，保留 8 周。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TeacherRankServiceImpl implements TeacherRankService {

    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public void increase(Long teacherId) {
        if (teacherId == null) {
            return;
        }
        try {
            String key = currentWeekKey();
            stringRedisTemplate.opsForZSet().incrementScore(key, String.valueOf(teacherId), 1D);
            stringRedisTemplate.expire(key, 56, TimeUnit.DAYS);
        } catch (Exception e) {
            // 排行是展示性能力，失败不能影响老师主页正常打开
            log.debug("热门排行累加失败：{}", e.getMessage());
        }
    }

    @Override
    public List<Long> top(int limit) {
        try {
            Set<String> members = stringRedisTemplate.opsForZSet()
                    .reverseRange(currentWeekKey(), 0, Math.max(limit, 1) - 1L);
            List<Long> result = new ArrayList<>();
            if (members != null) {
                for (String member : members) {
                    result.add(Long.valueOf(member));
                }
            }
            return result;
        } catch (Exception e) {
            log.debug("热门排行读取失败：{}", e.getMessage());
            return List.of();
        }
    }

    private String currentWeekKey() {
        LocalDate today = LocalDate.now();
        int year = today.get(IsoFields.WEEK_BASED_YEAR);
        int week = today.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
        return String.format(RedisKeyConstant.RANK_TEACHER_WEEK, String.format("%dW%02d", year, week));
    }
}
