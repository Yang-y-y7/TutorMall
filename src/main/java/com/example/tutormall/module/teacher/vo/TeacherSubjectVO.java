package com.example.tutormall.module.teacher.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(description = "可教科目与定价")
public class TeacherSubjectVO implements Serializable {

    private Long id;

    private Long teacherId;

    private Long subjectId;

    @Schema(description = "科目名称")
    private String subjectName;

    private Long gradeId;

    @Schema(description = "年级名称")
    private String gradeName;

    private BigDecimal price;

    private Integer status;
}
