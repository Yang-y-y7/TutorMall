package com.example.tutormall.module.teacher.service;

import java.util.List;

/**
 * 热门老师排行：基于 Redis ZSet 实时累加
 */
public interface TeacherRankService {

    /** 浏览一次即加权 1 分 */
    void increase(Long teacherId);

    /** 取周榜前 N 名老师ID */
    List<Long> top(int limit);
}
