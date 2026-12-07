package com.example.tutormall.module.dict.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(description = "年级")
public class GradeVO implements Serializable {

    private Long id;
    private String gradeName;
    private String gradeCode;
    private Integer stage;
    private String stageDesc;
    private Integer sort;
    private Integer status;
    private LocalDateTime createTime;
}
