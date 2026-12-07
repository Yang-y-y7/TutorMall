package com.example.tutormall.module.teacher.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.tutormall.module.teacher.dto.TeacherSearchQuery;
import com.example.tutormall.module.teacher.vo.TeacherCardVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 老师搜索：多条件动态 SQL 放在 XML 里，便于维护与阅读
 */
@Mapper
public interface TeacherSearchMapper {

    IPage<TeacherCardVO> selectTeacherPage(IPage<TeacherCardVO> page,
                                           @Param("q") TeacherSearchQuery query);
}
