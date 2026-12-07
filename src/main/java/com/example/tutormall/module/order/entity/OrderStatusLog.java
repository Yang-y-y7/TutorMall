package com.example.tutormall.module.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 订单状态流转日志：既是详情页时间轴的数据源，也是退款驳回时回滚状态的依据
 */
@Data
@TableName("order_status_log")
public class OrderStatusLog implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private String orderNo;

    private Integer fromStatus;

    private Integer toStatus;

    private String event;

    private Long operatorId;

    /** 1家长 2老师 3系统 4管理员 */
    private Integer operatorType;

    private String remark;

    private LocalDateTime createTime;
}
