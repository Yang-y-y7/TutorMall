package com.example.tutormall.module.dict.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(description = "科目")
public class SubjectVO implements Serializable {

    private Long id;
    private String subjectName;
    private String subjectCode;
    private String icon;
    private Integer sort;
    private Integer status;
    private LocalDateTime createTime;
}
