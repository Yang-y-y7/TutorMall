package com.example.tutormall.module.message.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.tutormall.module.message.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface MessageMapper extends BaseMapper<Message> {

    @Update("""
            UPDATE message SET is_read = 1, read_time = NOW()
             WHERE user_id = #{userId} AND is_read = 0 AND deleted = 0
            """)
    int markAllRead(@Param("userId") Long userId);
}
