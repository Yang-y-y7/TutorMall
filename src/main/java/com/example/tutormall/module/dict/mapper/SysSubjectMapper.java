package com.example.tutormall.module.dict.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.tutormall.module.dict.entity.SysSubject;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface SysSubjectMapper extends BaseMapper<SysSubject> {

    /**
     * 按编码查询（**包含逻辑删除记录**）。
     * <p>科目编码有唯一索引且不含 deleted，软删除后同编码会永久占用；
     * 新建前先查一次，命中已删除记录时直接复活，避免用户看到「请勿重复提交」这种无解提示。</p>
     */
    @Select("SELECT * FROM sys_subject WHERE subject_code = #{code} LIMIT 1")
    SysSubject selectByCodeWithDeleted(@Param("code") String code);

    /** 复活软删除记录（updateById 会被逻辑删除条件拦住，这里绕过） */
    @Update("UPDATE sys_subject SET subject_name = #{e.subjectName}, icon = #{e.icon}, "
            + "sort = #{e.sort}, status = #{e.status}, deleted = 0 WHERE id = #{e.id}")
    int revive(@Param("e") SysSubject entity);
}
