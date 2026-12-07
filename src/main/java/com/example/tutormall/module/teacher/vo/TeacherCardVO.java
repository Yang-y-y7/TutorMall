package com.example.tutormall.module.teacher.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(description = "老师列表卡片")
public class TeacherCardVO implements Serializable {

    private Long id;

    private Long userId;

    private String nickname;

    private String avatar;

    private String realName;

    private String school;

    private String major;

    private Integer gradeLevel;

    @Schema(description = "当前年级描述，如「大二」")
    private String gradeLevelDesc;

    private Integer educationStage;

    private String educationStageDesc;

    private String city;

    private String district;

    private Integer teachMode;

    private String teachModeDesc;

    private BigDecimal hourlyPrice;

    private BigDecimal ratingAvg;

    private Integer ratingCount;

    private Integer orderCount;

    private String teachStyle;

    private String intro;
}
