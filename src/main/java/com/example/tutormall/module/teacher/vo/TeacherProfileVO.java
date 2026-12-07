package com.example.tutormall.module.teacher.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "家教老师档案")
public class TeacherProfileVO implements Serializable {

    private Long id;

    private Long userId;

    @Schema(description = "登录昵称")
    private String nickname;

    @Schema(description = "脱敏手机号")
    private String phone;

    private String realName;

    private Integer gender;

    private String genderDesc;

    /* ---------- 学籍 ---------- */

    private String school;

    private String major;

    private Integer enrollYear;

    private Integer gradeLevel;

    @Schema(description = "当前年级描述，如「大二」")
    private String gradeLevelDesc;

    private Integer educationStage;

    @Schema(description = "学历阶段描述，如「本科在读」")
    private String educationStageDesc;

    private Boolean isNormalMajor;

    /* ---------- 学业优势 ---------- */

    private String gaokaoProvince;

    private Integer gaokaoScore;

    private String advantageDesc;

    /* ---------- 授课 ---------- */

    private BigDecimal teachYears;

    private String city;

    private String district;

    private Integer teachMode;

    private String teachModeDesc;

    private String intro;

    private String teachStyle;

    private BigDecimal hourlyPrice;

    private BigDecimal ratingAvg;

    private Integer ratingCount;

    private Integer orderCount;

    /* ---------- 审核 ---------- */

    private Integer auditStatus;

    private String auditStatusDesc;

    private String auditRemark;

    private LocalDateTime submitTime;

    private LocalDateTime auditTime;

    private Integer auditTimes;

    @Schema(description = "是否草稿（尚未提交审核）")
    private Boolean draft;

    private Integer status;

    @Schema(description = "上架状态描述")
    private String statusDesc;

    private List<TeacherCertificationVO> certificates;

    private List<TeacherSubjectVO> subjects;
}
