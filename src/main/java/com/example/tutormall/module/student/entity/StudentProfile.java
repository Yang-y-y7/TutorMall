package com.example.tutormall.module.student.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.example.tutormall.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 学员档案：家长名下的孩子
 * <p>一个家长账号可维护多个孩子，下单时选择具体学员。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("student_profile")
public class StudentProfile extends BaseEntity {

    private Long parentId;

    private String studentName;

    /** 0未知 1男 2女 */
    private Integer gender;

    private Integer birthYear;

    private Long gradeId;

    /** 年级名称快照，避免列表页反复 JOIN 字典表 */
    private String gradeName;

    private String school;

    /** 薄弱科目ID，逗号分隔 */
    private String weakSubjectIds;

    private String learnGoal;

    /** 0否 1默认学员 */
    private Integer isDefault;

    /** 0停用 1正常 */
    private Integer status;
}
