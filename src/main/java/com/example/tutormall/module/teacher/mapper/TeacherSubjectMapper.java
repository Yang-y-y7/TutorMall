package com.example.tutormall.module.teacher.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.tutormall.module.teacher.entity.TeacherSubject;
import com.example.tutormall.module.teacher.vo.TeacherSubjectVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TeacherSubjectMapper extends BaseMapper<TeacherSubject> {

    /**
     * 物理删除某老师的全部定价配置
     * <p>不能走逻辑删除：teacher_subject 上有唯一索引 (teacher_id, subject_id, grade_id)，
     * 逻辑删除只会置 deleted=1，同一组合再次插入时会撞唯一索引。</p>
     */
    @Delete("DELETE FROM teacher_subject WHERE teacher_id = #{teacherId}")
    int deletePhysicallyByTeacherId(@Param("teacherId") Long teacherId);

    /**
     * 一次 JOIN 取出科目名与年级名，避免列表页 N+1 查询
     */
    @Select("""
            SELECT ts.id, ts.teacher_id, ts.subject_id, ts.grade_id, ts.price, ts.status,
                   s.subject_name, g.grade_name
              FROM teacher_subject ts
              LEFT JOIN sys_subject s ON s.id = ts.subject_id AND s.deleted = 0
              LEFT JOIN sys_grade g ON g.id = ts.grade_id AND g.deleted = 0
             WHERE ts.teacher_id = #{teacherId} AND ts.deleted = 0
             ORDER BY s.sort ASC, g.sort ASC
            """)
    List<TeacherSubjectVO> selectVoByTeacherId(@Param("teacherId") Long teacherId);
}
