package com.example.tutormall.module.teacher.service.impl;

import com.example.tutormall.common.config.CacheConfig;
import com.example.tutormall.common.constant.RedisKeyConstant;
import com.example.tutormall.module.teacher.service.TeacherCacheService;
import com.example.tutormall.module.teacher.vo.TeacherHomeVO;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.stats.CacheStats;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 老师主页两级缓存实现
 * <p>L1 Caffeine（30 秒，单机）→ L2 Redis（5 分钟 + 0~60 秒随机抖动，跨实例）→ DB。
 * 缓存异常一律降级回源，不让缓存成为新的故障点。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TeacherCacheServiceImpl implements TeacherCacheService {

    private static final long REDIS_TTL_SECONDS = 300L;
    private static final int REDIS_TTL_JITTER_SECONDS = 60;

    private final Cache<String, TeacherHomeVO> teacherHomeCache;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public TeacherHomeVO get(Long teacherId, Supplier<TeacherHomeVO> loader) {
        String key = cacheKey(teacherId);

        TeacherHomeVO local = teacherHomeCache.getIfPresent(key);
        if (local != null) {
            return local;
        }

        Object remote = null;
        try {
            remote = redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.warn("老师缓存读取失败，回源数据库。teacherId={}，原因={}", teacherId, e.getMessage());
        }
        if (remote instanceof TeacherHomeVO cached) {
            teacherHomeCache.put(key, cached);
            return cached;
        }

        TeacherHomeVO loaded = loader.get();
        try {
            long ttl = REDIS_TTL_SECONDS + ThreadLocalRandom.current().nextLong(REDIS_TTL_JITTER_SECONDS + 1L);
            redisTemplate.opsForValue().set(key, loaded, ttl, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("老师缓存写入失败，忽略。teacherId={}，原因={}", teacherId, e.getMessage());
        }
        teacherHomeCache.put(key, loaded);
        return loaded;
    }

    @Override
    public void evict(Long teacherId) {
        if (teacherId == null) {
            return;
        }
        String key = cacheKey(teacherId);
        teacherHomeCache.invalidate(key);
        try {
            redisTemplate.delete(key);
        } catch (Exception e) {
            log.warn("老师缓存清理失败，等 TTL 自然过期。teacherId={}", teacherId);
        }
    }

    @Override
    public Map<String, Object> stats() {
        CacheStats stats = teacherHomeCache.stats();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("localHit", stats.hitCount());
        result.put("localMiss", stats.missCount());
        result.put("localHitRate", String.format("%.1f%%", stats.hitRate() * 100));
        result.put("localSize", teacherHomeCache.estimatedSize());
        result.put("localTtlSeconds", CacheConfig.TEACHER_HOME_LOCAL_SECONDS);
        result.put("redisTtlSeconds", REDIS_TTL_SECONDS);
        return result;
    }

    private String cacheKey(Long teacherId) {
        return String.format(RedisKeyConstant.TEACHER_DETAIL, teacherId);
    }
}
