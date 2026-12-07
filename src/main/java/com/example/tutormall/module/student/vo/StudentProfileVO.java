package com.example.tutormall.module.student.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "学员档案")
public class StudentProfileVO implements Serializable {

    private Long id;

    @Schema(description = "学员姓名")
    private String studentName;

    private Integer gender;

    @Schema(description = "性别描述")
    private String genderDesc;

    @Schema(description = "年龄")
    private Integer age;

    private Long gradeId;

    @Schema(description = "年级名称")
    private String gradeName;

    private String school;

    @Schema(description = "薄弱科目ID列表")
    private List<Long> weakSubjectIds;

    @Schema(description = "薄弱科目名称，便于前端直接展示")
    private List<String> weakSubjectNames;

    private String learnGoal;

    @Schema(description = "是否默认学员")
    private Boolean isDefault;

    private LocalDateTime createTime;
}
