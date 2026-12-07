package com.example.tutormall.module.course.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "课程")
public class CourseVO implements Serializable {

    private Long id;

    private Long teacherId;

    private Long subjectId;

    @Schema(description = "科目名称")
    private String subjectName;

    private Long gradeId;

    @Schema(description = "年级名称")
    private String gradeName;

    private String courseName;

    private Integer courseType;

    @Schema(description = "课程类型描述")
    private String courseTypeDesc;

    @Schema(description = "单次时长（分钟）")
    private Integer duration;

    private BigDecimal price;

    private Integer lessonCount;

    private Integer validDays;

    private String description;

    private Integer sales;

    private Integer status;

    private LocalDateTime createTime;
}
