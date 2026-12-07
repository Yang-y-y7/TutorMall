package com.example.tutormall.module.teacher.service;

import com.example.tutormall.module.teacher.vo.TeacherHomeVO;

import java.util.Map;
import java.util.function.Supplier;

/**
 * 老师主页两级缓存
 */
public interface TeacherCacheService {

    /**
     * 先查本地缓存，再查 Redis，都未命中才回源
     */
    TeacherHomeVO get(Long teacherId, Supplier<TeacherHomeVO> loader);

    /**
     * 老师资料、课程、排课、评价发生变化时清空两级缓存
     */
    void evict(Long teacherId);

    /**
     * 缓存命中统计，供管理端观察效果
     */
    Map<String, Object> stats();
}
