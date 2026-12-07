package com.example.tutormall.module.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.tutormall.module.order.entity.OrderStatusLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderStatusLogMapper extends BaseMapper<OrderStatusLog> {

    /**
     * 取「进入退款中」之前的状态，用于退款被驳回时回滚
     */
    @Select("""
            SELECT from_status FROM order_status_log
             WHERE order_id = #{orderId} AND to_status = #{refundingStatus}
             ORDER BY id DESC LIMIT 1
            """)
    Integer selectStatusBeforeRefunding(@Param("orderId") Long orderId,
                                        @Param("refundingStatus") Integer refundingStatus);

    @Select("""
            SELECT * FROM order_status_log WHERE order_id = #{orderId} ORDER BY id ASC
            """)
    List<OrderStatusLog> selectByOrderId(@Param("orderId") Long orderId);
}
