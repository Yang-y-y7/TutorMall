package com.example.tutormall.module.course.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.example.tutormall.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 课程 / 服务定价
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("course")
public class Course extends BaseEntity {

    private Long teacherId;

    private Long subjectId;

    private Long gradeId;

    private String courseName;

    /** 1试听课 2正式课1对1 3小班课 */
    private Integer courseType;

    /** 单次时长（分钟） */
    private Integer duration;

    private BigDecimal price;

    private Integer lessonCount;

    private Integer validDays;

    private String description;

    private Integer sales;

    /** 0下架 1上架 */
    private Integer status;
}
