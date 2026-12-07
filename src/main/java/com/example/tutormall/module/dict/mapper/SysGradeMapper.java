package com.example.tutormall.module.dict.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.tutormall.module.dict.entity.SysGrade;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface SysGradeMapper extends BaseMapper<SysGrade> {

    /**
     * 按编码查询（**包含逻辑删除记录**）。
     * <p>同 SysSubjectMapper：软删除后编码仍占唯一索引，新建前先查、命中则复活。</p>
     */
    @Select("SELECT * FROM sys_grade WHERE grade_code = #{code} LIMIT 1")
    SysGrade selectByCodeWithDeleted(@Param("code") String code);

    /** 复活软删除记录（updateById 会被逻辑删除条件拦住，这里绕过） */
    @Update("UPDATE sys_grade SET grade_name = #{e.gradeName}, stage = #{e.stage}, "
            + "sort = #{e.sort}, status = #{e.status}, deleted = 0 WHERE id = #{e.id}")
    int revive(@Param("e") SysGrade entity);
}
