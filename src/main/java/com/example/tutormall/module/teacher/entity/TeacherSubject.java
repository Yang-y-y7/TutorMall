package com.example.tutormall.module.teacher.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.example.tutormall.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 家教老师可教科目与定价
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("teacher_subject")
public class TeacherSubject extends BaseEntity {

    private Long teacherId;

    private Long subjectId;

    private Long gradeId;

    private BigDecimal price;

    private Integer status;
}
