package com.example.tutormall.module.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.tutormall.module.order.entity.BookingOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface BookingOrderMapper extends BaseMapper<BookingOrder> {

    /**
     * 状态 CAS：只有当前状态仍等于 fromStatus 时才更新，天然防并发重复流转
     */
    @Update("""
            UPDATE booking_order
               SET status = #{toStatus}, version = version + 1, update_time = NOW()
             WHERE id = #{id} AND status = #{fromStatus} AND deleted = 0
            """)
    int casUpdateStatus(@Param("id") Long id,
                        @Param("fromStatus") Integer fromStatus,
                        @Param("toStatus") Integer toStatus);

    /**
     * 流转到终态：同时释放 active_schedule_id，让该时段可以被重新下单
     */
    @Update("""
            UPDATE booking_order
               SET status = #{toStatus}, active_schedule_id = NULL, version = version + 1, update_time = NOW()
             WHERE id = #{id} AND status = #{fromStatus} AND deleted = 0
            """)
    int casUpdateToTerminal(@Param("id") Long id,
                            @Param("fromStatus") Integer fromStatus,
                            @Param("toStatus") Integer toStatus);

    /**
     * 超时未支付订单
     */
    @Select("""
            SELECT * FROM booking_order
             WHERE status = #{status} AND expire_time IS NOT NULL AND expire_time < NOW() AND deleted = 0
             ORDER BY expire_time ASC LIMIT #{limit}
            """)
    List<BookingOrder> selectExpired(@Param("status") Integer status, @Param("limit") int limit);

    /**
     * 到期待家长确认的订单
     */
    @Select("""
            SELECT * FROM booking_order
             WHERE status = #{status} AND auto_confirm_time IS NOT NULL AND auto_confirm_time < NOW() AND deleted = 0
             ORDER BY auto_confirm_time ASC LIMIT #{limit}
            """)
    List<BookingOrder> selectAutoConfirmable(@Param("status") Integer status, @Param("limit") int limit);

    /**
     * 某时段是否已有活跃订单（active_schedule_id 非空）
     */
    @Select("""
            SELECT COUNT(*) FROM booking_order
             WHERE active_schedule_id = #{scheduleId} AND deleted = 0
            """)
    Long countActiveBySchedule(@Param("scheduleId") Long scheduleId);
}
