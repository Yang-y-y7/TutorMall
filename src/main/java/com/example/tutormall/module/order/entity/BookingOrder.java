package com.example.tutormall.module.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.example.tutormall.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 预约订单
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("booking_order")
public class BookingOrder extends BaseEntity {

    private String orderNo;

    private Long parentId;

    private Long studentId;

    private Long teacherId;

    private Long courseId;

    private Long scheduleId;

    private Long subjectId;

    private Long gradeId;

    private String studentName;

    private String studentGrade;

    private String contactPhone;

    private LocalDate teachDate;

    private LocalTime startTime;

    private LocalTime endTime;

    private Integer lessonCount;

    private BigDecimal unitPrice;

    private BigDecimal totalAmount;

    private BigDecimal discountAmount;

    private BigDecimal payAmount;

    private BigDecimal platformFee;

    private BigDecimal teacherIncome;

    private Integer status;

    private Integer payType;

    private LocalDateTime payTime;

    private LocalDateTime expireTime;

    private LocalDateTime autoConfirmTime;

    private LocalDateTime actualStartTime;

    private LocalDateTime actualEndTime;

    private LocalDateTime finishTime;

    private LocalDateTime cancelTime;

    private String cancelReason;

    private Integer cancelBy;

    private Integer refundStatus;

    /** 活跃订单等于 schedule_id，终态置 NULL，配合唯一索引阻止同一时段重复锁单 */
    private Long activeScheduleId;

    private String remark;

    @Version
    private Integer version;
}
