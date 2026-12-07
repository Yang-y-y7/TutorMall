package com.example.tutormall.module.teacher.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.tutormall.module.teacher.entity.TeacherProfile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;

@Mapper
public interface TeacherProfileMapper extends BaseMapper<TeacherProfile> {

    /**
     * 订单完成结算：成交数 +1、余额增加。
     * 用 SQL 自增而不是「读出来加再写回」，避免并发结算时金额被覆盖。
     */
    @Update("""
            UPDATE teacher_profile
               SET order_count = order_count + 1,
                   balance = balance + #{income}
             WHERE id = #{teacherId} AND deleted = 0
            """)
    int increaseIncome(@Param("teacherId") Long teacherId, @Param("income") BigDecimal income);
}
