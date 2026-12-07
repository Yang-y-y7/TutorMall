package com.example.tutormall.module.dict.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.example.tutormall.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 年级字典
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_grade")
public class SysGrade extends BaseEntity {

    private String gradeName;

    private String gradeCode;

    /** 1小学 2初中 3高中 */
    private Integer stage;

    private Integer sort;

    /** 0停用 1启用 */
    private Integer status;
}
