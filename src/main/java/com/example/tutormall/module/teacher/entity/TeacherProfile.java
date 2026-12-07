package com.example.tutormall.module.teacher.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.example.tutormall.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 家教老师档案（在校大学生）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("teacher_profile")
public class TeacherProfile extends BaseEntity {

    private Long userId;

    private String realName;

    private Integer gender;

    /* ---------- 学籍信息 ---------- */

    private String school;

    private String major;

    private Integer enrollYear;

    /** 当前年级：1大一 ... 7研三 */
    private Integer gradeLevel;

    /** 学历阶段：1本科在读 2硕士在读 3博士在读 */
    private Integer educationStage;

    private Integer isNormalMajor;

    /* ---------- 学业优势 ---------- */

    private String gaokaoProvince;

    private Integer gaokaoScore;

    private String advantageDesc;

    /* ---------- 授课信息 ---------- */

    private BigDecimal teachYears;

    private String city;

    private String district;

    private Integer teachMode;

    private String intro;

    private String teachStyle;

    private BigDecimal hourlyPrice;

    /* ---------- 运营数据 ---------- */

    private BigDecimal ratingAvg;

    private Integer ratingCount;

    private Integer orderCount;

    private Integer viewCount;

    /* ---------- 审核与状态 ---------- */

    private Integer auditStatus;

    private String auditRemark;

    private Long auditorId;

    private LocalDateTime auditTime;

    private LocalDateTime submitTime;

    private Integer auditTimes;

    private Integer status;

    private Integer isRecommend;

    private Integer creditScore;

    private BigDecimal balance;

    private BigDecimal frozenBalance;
}
