package com.example.tutormall.module.course.service;

import com.example.tutormall.module.course.dto.CourseDTO;
import com.example.tutormall.module.course.vo.CourseVO;

import java.util.List;

/**
 * 课程服务（老师端）
 */
public interface CourseService {

    List<CourseVO> myCourses();

    Long create(CourseDTO dto);

    void update(Long courseId, CourseDTO dto);

    void delete(Long courseId);

    void toggleStatus(Long courseId, boolean online);

    List<CourseVO> listOnlineByTeacher(Long teacherId);
}
