package com.example.tutormall.module.review.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 老师回复评价的入参。
 * 原先用 Map&lt;String,String&gt; 接收，缺什么参数都不会报错，这里补齐校验。
 */
@Data
@Schema(description = "老师回复评价")
public class ReviewReplyDTO {

    @Schema(description = "回复内容", example = "感谢认可，下次继续加油")
    @NotBlank(message = "回复内容不能为空")
    @Size(max = 500, message = "回复内容不能超过 500 字")
    private String content;
}
