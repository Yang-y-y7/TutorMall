package com.example.tutormall.module.review.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "评价")
public class ReviewVO implements Serializable {

    private Long id;

    private Long orderId;

    private Long teacherId;

    private String teacherName;

    private String studentName;

    private Integer rating;

    private Integer attitudeScore;

    private Integer qualityScore;

    private Integer punctualityScore;

    private String content;

    private List<String> images;

    private String reviewerName;

    private Integer status;

    @Schema(description = "状态描述：显示中 / 已隐藏")
    private String statusDesc;

    private String replyContent;

    private LocalDateTime replyTime;

    private LocalDateTime createTime;
}
