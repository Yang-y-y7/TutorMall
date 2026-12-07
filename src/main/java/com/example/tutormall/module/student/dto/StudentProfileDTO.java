package com.example.tutormall.module.student.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "学员档案新增/编辑参数")
public class StudentProfileDTO {

    @Schema(description = "学员姓名", example = "王小明")
    @NotBlank(message = "学员姓名不能为空")
    @Size(max = 50, message = "学员姓名不能超过 50 个字符")
    private String studentName;

    @Schema(description = "性别：0 未知，1 男，2 女")
    @Min(value = 0, message = "性别取值不正确")
    @Max(value = 2, message = "性别取值不正确")
    private Integer gender;

    @Schema(description = "出生年份", example = "2013")
    @Min(value = 1990, message = "出生年份不正确")
    @Max(value = 2025, message = "出生年份不正确")
    private Integer birthYear;

    @Schema(description = "当前年级ID", example = "8")
    @NotNull(message = "请选择学员年级")
    private Long gradeId;

    @Schema(description = "就读学校", example = "实验中学")
    @Size(max = 100, message = "学校名称不能超过 100 个字符")
    private String school;

    @Schema(description = "薄弱科目ID列表", example = "[2, 4]")
    private List<Long> weakSubjectIds;

    @Schema(description = "学习目标与需求", example = "希望两个月内把函数与几何补上来")
    @Size(max = 500, message = "学习目标不能超过 500 个字符")
    private String learnGoal;
}
