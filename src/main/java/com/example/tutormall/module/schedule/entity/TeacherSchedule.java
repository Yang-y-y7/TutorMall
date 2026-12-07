package com.example.tutormall.module.schedule.entity;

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
 * 老师可预约时段
 * <p>防超卖核心表：status 状态位 + order_id + 唯一索引 + version 乐观锁。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("teacher_schedule")
public class TeacherSchedule extends BaseEntity {

    private Long teacherId;

    private Long courseId;

    private LocalDate teachDate;

    private LocalTime startTime;

    private LocalTime endTime;

    private BigDecimal price;

    /** 0可约 1已锁定 2已约 3已完成 4已取消释放 5停用 */
    private Integer status;

    private Long orderId;

    private LocalDateTime lockExpireTime;

    @Version
    private Integer version;

    private String remark;
}
