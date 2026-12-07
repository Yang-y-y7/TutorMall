package com.example.tutormall.module.teacher.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.example.tutormall.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 家教老师认证材料
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("teacher_certification")
public class TeacherCertification extends BaseEntity {

    private Long teacherId;

    /** 1学生证 2学信网验证报告 3身份证 4成绩单 5教师资格证 6其他 */
    private Integer certType;

    private String certName;

    private String certNo;

    private String fileUrl;

    private Integer auditStatus;

    private String auditRemark;

    private Integer sort;
}
