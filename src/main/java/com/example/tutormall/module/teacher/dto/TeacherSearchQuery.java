package com.example.tutormall.module.teacher.dto;

import com.example.tutormall.common.result.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "老师搜索条件")
public class TeacherSearchQuery extends PageQuery {

    @Schema(description = "关键字：姓名、学校、专业、优势说明")
    private String keyword;

    @Schema(description = "科目ID")
    private Long subjectId;

    @Schema(description = "年级ID")
    private Long gradeId;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "授课方式：1 线上 2 线下 3 均可")
    private Integer teachMode;

    @Schema(description = "最低时薪")
    private BigDecimal minPrice;

    @Schema(description = "最高时薪")
    private BigDecimal maxPrice;

    @Schema(description = "排序：default 综合、rating 评分、price_asc 价格升、price_desc 价格降、orders 成交")
    private String sort;
}
