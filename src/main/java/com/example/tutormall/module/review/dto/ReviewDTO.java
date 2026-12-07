package com.example.tutormall.module.review.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "提交评价")
public class ReviewDTO {

    @Schema(description = "订单ID", example = "1")
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @Schema(description = "综合评分 1-5", example = "5")
    @NotNull(message = "请选择综合评分")
    @Min(value = 1, message = "评分范围 1-5")
    @Max(value = 5, message = "评分范围 1-5")
    private Integer rating;

    @Schema(description = "教学态度 1-5", example = "5")
    @Min(value = 1, message = "评分范围 1-5")
    @Max(value = 5, message = "评分范围 1-5")
    private Integer attitudeScore;

    @Schema(description = "授课质量 1-5", example = "5")
    @Min(value = 1, message = "评分范围 1-5")
    @Max(value = 5, message = "评分范围 1-5")
    private Integer qualityScore;

    @Schema(description = "守时情况 1-5", example = "5")
    @Min(value = 1, message = "评分范围 1-5")
    @Max(value = 5, message = "评分范围 1-5")
    private Integer punctualityScore;

    @Schema(description = "评价内容")
    @Size(max = 500, message = "评价内容不能超过 500 个字符")
    private String content;

    @Schema(description = "图片地址列表，最多 3 张")
    @Size(max = 3, message = "最多上传 3 张图片")
    private List<String> images;

    @Schema(description = "是否匿名")
    private Boolean anonymous;
}
