package com.example.tutormall.module.teacher.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "家教老师入驻资料")
public class TeacherProfileDTO {

    @Schema(description = "真实姓名", example = "王浩然")
    @NotBlank(message = "请填写真实姓名")
    @Size(max = 50, message = "姓名不能超过 50 个字符")
    private String realName;

    @Schema(description = "性别：0 未知，1 男，2 女")
    @Min(value = 0, message = "性别取值不正确")
    @Max(value = 2, message = "性别取值不正确")
    private Integer gender;

    @Schema(description = "就读高校", example = "华东师范大学")
    @NotBlank(message = "请填写就读高校")
    @Size(max = 100, message = "高校名称不能超过 100 个字符")
    private String school;

    @Schema(description = "所学专业", example = "数学与应用数学")
    @NotBlank(message = "请填写所学专业")
    @Size(max = 100, message = "专业名称不能超过 100 个字符")
    private String major;

    @Schema(description = "入学年份", example = "2023")
    @Min(value = 2000, message = "入学年份不正确")
    @Max(value = 2030, message = "入学年份不正确")
    private Integer enrollYear;

    @Schema(description = "当前年级：1 大一 ... 7 研三", example = "2")
    @NotNull(message = "请选择当前年级")
    @Min(value = 1, message = "年级取值不正确")
    @Max(value = 7, message = "年级取值不正确")
    private Integer gradeLevel;

    @Schema(description = "学历阶段：1 本科在读，2 硕士在读，3 博士在读", example = "1")
    @NotNull(message = "请选择学历阶段")
    @Min(value = 1, message = "学历阶段取值不正确")
    @Max(value = 3, message = "学历阶段取值不正确")
    private Integer educationStage;

    @Schema(description = "是否师范类专业")
    private Boolean isNormalMajor;

    @Schema(description = "高考省份", example = "江苏")
    private String gaokaoProvince;

    @Schema(description = "高考总分", example = "651")
    @Min(value = 0, message = "高考分数不正确")
    @Max(value = 750, message = "高考分数不正确")
    private Integer gaokaoScore;

    @Schema(description = "优势科目与成绩", example = "数学 145 分，物理竞赛省二等奖")
    @Size(max = 255, message = "优势说明不能超过 255 个字符")
    private String advantageDesc;

    @Schema(description = "家教经验年限", example = "1.5")
    @DecimalMin(value = "0", message = "家教经验不能为负")
    @DecimalMax(value = "30", message = "家教经验不能超过 30 年")
    private BigDecimal teachYears;

    @Schema(description = "授课城市", example = "上海")
    private String city;

    @Schema(description = "区县", example = "闵行区")
    private String district;

    @Schema(description = "授课方式：1 线上，2 线下，3 均可", example = "3")
    @NotNull(message = "请选择授课方式")
    private Integer teachMode;

    @Schema(description = "自我介绍")
    @Size(max = 1000, message = "自我介绍不能超过 1000 个字符")
    private String intro;

    @Schema(description = "教学风格标签", example = "耐心细致,善于拆解难题")
    @Size(max = 500, message = "教学风格不能超过 500 个字符")
    private String teachStyle;

    @Schema(description = "期望时薪（元/小时）", example = "120")
    @NotNull(message = "请填写期望时薪")
    @DecimalMin(value = "1", message = "时薪必须大于 0")
    @DecimalMax(value = "5000", message = "时薪超出合理范围")
    private BigDecimal hourlyPrice;
}
