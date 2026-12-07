package com.example.tutormall.module.teacher.service;

import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.module.teacher.dto.TeacherSearchQuery;
import com.example.tutormall.module.teacher.vo.TeacherCardVO;
import com.example.tutormall.module.teacher.vo.TeacherHomeVO;

import java.util.List;

/**
 * 家长端：老师搜索与主页
 */
public interface TeacherSearchService {

    PageResult<TeacherCardVO> search(TeacherSearchQuery query);

    TeacherHomeVO home(Long teacherId);

    /** 本周热门老师（Redis ZSet 周榜） */
    List<TeacherCardVO> hotTeachers(int limit);
}
