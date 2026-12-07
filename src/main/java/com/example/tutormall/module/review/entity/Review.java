package com.example.tutormall.module.review.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.example.tutormall.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 评价：一单一评，含三个维度打分
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("review")
public class Review extends BaseEntity {

    private Long orderId;

    private Long parentId;

    private Long studentId;

    private Long teacherId;

    private Long courseId;

    private Integer rating;

    private Integer attitudeScore;

    private Integer qualityScore;

    private Integer punctualityScore;

    private String content;

    private String images;

    private Integer isAnonymous;

    private String replyContent;

    private LocalDateTime replyTime;

    /** 0待审 1显示 2隐藏 */
    private Integer status;

    private Integer topFlag;
}
