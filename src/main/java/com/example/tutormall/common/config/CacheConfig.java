package com.example.tutormall.common.config;

import com.example.tutormall.module.teacher.vo.TeacherHomeVO;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * 本地缓存配置（一级缓存）
 * <p>老师主页是典型的读多写少聚合接口，一次请求要查档案、认证材料、课程、时段、评价。
 * 这里用 Caffeine 扛住热点，Redis 作为二级缓存跨实例共享，数据库只在前两级都未命中时才查。</p>
 */
@Configuration
public class CacheConfig {

    /** 本地缓存存活时间：比 Redis 短，保证写操作后即使删 Redis 失败也能较快自愈 */
    public static final long TEACHER_HOME_LOCAL_SECONDS = 30;

    @Bean
    public Cache<String, TeacherHomeVO> teacherHomeCache() {
        return Caffeine.newBuilder()
                .maximumSize(500)
                .expireAfterWrite(Duration.ofSeconds(TEACHER_HOME_LOCAL_SECONDS))
                .recordStats()
                .build();
    }
}
