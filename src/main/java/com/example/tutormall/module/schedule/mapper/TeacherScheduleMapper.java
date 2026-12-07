package com.example.tutormall.module.schedule.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.tutormall.module.schedule.entity.TeacherSchedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Mapper
public interface TeacherScheduleMapper extends BaseMapper<TeacherSchedule> {

    /**
     * 抢时段：单条 CAS，不做「查-判-改」。
     * affectedRows = 0 说明已被别人抢走或已停用。
     */
    @Update("""
            UPDATE teacher_schedule
               SET status = 1, order_id = #{orderId}, lock_expire_time = #{lockExpire}, version = version + 1
             WHERE id = #{id} AND status = 0 AND deleted = 0
            """)
    int lockSlot(@Param("id") Long id,
                 @Param("orderId") Long orderId,
                 @Param("lockExpire") LocalDateTime lockExpire);

    /**
     * 支付成功：锁定转已约
     */
    @Update("""
            UPDATE teacher_schedule
               SET status = 2, lock_expire_time = NULL, version = version + 1
             WHERE id = #{id} AND status = 1 AND order_id = #{orderId} AND deleted = 0
            """)
    int confirmBooked(@Param("id") Long id, @Param("orderId") Long orderId);

    /**
     * 释放时段（取消、超时、退款成功）
     */
    @Update("""
            UPDATE teacher_schedule
               SET status = 0, order_id = NULL, lock_expire_time = NULL, version = version + 1
             WHERE id = #{id} AND status IN (1, 2) AND deleted = 0
            """)
    int release(@Param("id") Long id);

    /**
     * 课程完成：时段置为已完成，不再对外展示
     */
    @Update("""
            UPDATE teacher_schedule
               SET status = 3, lock_expire_time = NULL, version = version + 1
             WHERE id = #{id} AND deleted = 0
            """)
    int markFinished(@Param("id") Long id);

    /**
     * 批量释放超时未支付的锁定时段
     */
    @Update("""
            UPDATE teacher_schedule
               SET status = 0, order_id = NULL, lock_expire_time = NULL, version = version + 1
             WHERE status = 1 AND lock_expire_time IS NOT NULL AND lock_expire_time < NOW() AND deleted = 0
            """)
    int releaseExpiredLocks();

    /**
     * 某老师某天的时段（含所有状态，供排课页展示）
     */
    @Select("""
            SELECT * FROM teacher_schedule
             WHERE teacher_id = #{teacherId} AND teach_date = #{date} AND deleted = 0
             ORDER BY start_time ASC
            """)
    List<TeacherSchedule> selectByDate(@Param("teacherId") Long teacherId, @Param("date") LocalDate date);

    /**
     * 区间重叠检测：判断同一老师某天是否已有重叠时段（排除停用与已释放）
     */
    @Select("""
            SELECT COUNT(*) FROM teacher_schedule
             WHERE teacher_id = #{teacherId} AND teach_date = #{date} AND deleted = 0
               AND status IN (0, 1, 2)
               AND start_time < #{endTime} AND end_time > #{startTime}
            """)
    Long countOverlap(@Param("teacherId") Long teacherId,
                      @Param("date") LocalDate date,
                      @Param("startTime") LocalTime startTime,
                      @Param("endTime") LocalTime endTime);

    /**
     * 家长端：某老师未来可约时段
     */
    @Select("""
            SELECT * FROM teacher_schedule
             WHERE teacher_id = #{teacherId} AND status = 0 AND deleted = 0
               AND teach_date BETWEEN #{startDate} AND #{endDate}
               AND CONCAT(teach_date, ' ', start_time) > NOW()
             ORDER BY teach_date ASC, start_time ASC
            """)
    List<TeacherSchedule> selectAvailable(@Param("teacherId") Long teacherId,
                                          @Param("startDate") LocalDate startDate,
                                          @Param("endDate") LocalDate endDate);
}
