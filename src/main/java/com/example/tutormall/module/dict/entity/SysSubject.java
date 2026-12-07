package com.example.tutormall.module.dict.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.example.tutormall.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 科目字典
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_subject")
public class SysSubject extends BaseEntity {

    private String subjectName;

    private String subjectCode;

    private String icon;

    private Integer sort;

    /** 0停用 1启用 */
    private Integer status;
}
