package com.example.tutormall.module.course.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.tutormall.module.course.entity.Course;
import com.example.tutormall.module.course.vo.CourseVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CourseMapper extends BaseMapper<Course> {

    /**
     * 课程列表带科目名与年级名，避免列表页 N+1
     */
    @Select("""
            SELECT c.id, c.teacher_id, c.subject_id, c.grade_id, c.course_name, c.course_type,
                   c.duration, c.price, c.lesson_count, c.valid_days, c.description, c.sales,
                   c.status, c.create_time,
                   s.subject_name, g.grade_name
              FROM course c
              LEFT JOIN sys_subject s ON s.id = c.subject_id AND s.deleted = 0
              LEFT JOIN sys_grade g ON g.id = c.grade_id AND g.deleted = 0
             WHERE c.teacher_id = #{teacherId} AND c.deleted = 0
             ORDER BY c.status DESC, c.id DESC
            """)
    List<CourseVO> selectVoByTeacherId(@Param("teacherId") Long teacherId);

    /**
     * 上架课程（家长端老师主页展示）
     */
    @Select("""
            SELECT c.id, c.teacher_id, c.subject_id, c.grade_id, c.course_name, c.course_type,
                   c.duration, c.price, c.lesson_count, c.valid_days, c.description, c.sales,
                   c.status, c.create_time,
                   s.subject_name, g.grade_name
              FROM course c
              LEFT JOIN sys_subject s ON s.id = c.subject_id AND s.deleted = 0
              LEFT JOIN sys_grade g ON g.id = c.grade_id AND g.deleted = 0
             WHERE c.teacher_id = #{teacherId} AND c.status = 1 AND c.deleted = 0
             ORDER BY c.course_type ASC, c.price ASC
            """)
    List<CourseVO> selectOnlineByTeacherId(@Param("teacherId") Long teacherId);
}
