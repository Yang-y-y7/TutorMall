package com.example.tutormall.module.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.tutormall.module.order.entity.RefundRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.time.LocalDateTime;

@Mapper
public interface RefundRecordMapper extends BaseMapper<RefundRecord> {

    /**
     * 同一订单是否已有处理中的退款单（status 0 待审核 / 1 退款中）
     */
    @Select("""
            SELECT COUNT(*) FROM refund_record
             WHERE order_id = #{orderId} AND status IN (0, 1) AND deleted = 0
            """)
    Long countProcessing(@Param("orderId") Long orderId);

    /**
     * 审核退款单：以「原状态」为条件做 CAS，避免双管理员并发审核重复写流水
     */
    @Update("""
            UPDATE refund_record
               SET status = #{toStatus},
                   audit_user_id = #{auditorId},
                   audit_time = #{auditTime},
                   audit_remark = #{remark},
                   refund_time = #{refundTime},
                   channel_refund_no = #{channelRefundNo}
             WHERE id = #{id} AND status = #{fromStatus} AND deleted = 0
            """)
    int casAudit(@Param("id") Long id, @Param("fromStatus") Integer fromStatus,
                 @Param("toStatus") Integer toStatus, @Param("auditorId") Long auditorId,
                 @Param("auditTime") LocalDateTime auditTime, @Param("remark") String remark,
                 @Param("refundTime") LocalDateTime refundTime, @Param("channelRefundNo") String channelRefundNo);
}
