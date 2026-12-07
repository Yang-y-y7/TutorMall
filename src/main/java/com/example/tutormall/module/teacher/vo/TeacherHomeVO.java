package com.example.tutormall.module.teacher.vo;

import com.example.tutormall.module.course.vo.CourseVO;
import com.example.tutormall.module.schedule.vo.DaySlotsVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "老师主页")
public class TeacherHomeVO extends TeacherCardVO {

    private String advantageDesc;

    private String gaokaoProvince;

    private Integer gaokaoScore;

    private Integer enrollYear;

    private BigDecimal teachYears;

    private Boolean isNormalMajor;

    private Integer viewCount;

    @Schema(description = "认证材料（家长可见的部分）")
    private List<CertItem> certificates;

    @Schema(description = "上架课程")
    private List<CourseVO> courses;

    @Schema(description = "近 14 天可约时段")
    private List<DaySlotsVO> schedules;

    @Schema(description = "最近评价")
    private List<ReviewItem> reviews;

    @Schema(description = "当前家长是否已收藏")
    private Boolean favorited;

    @Data
    @Schema(description = "认证材料")
    public static class CertItem implements Serializable {
        private Long id;
        private Integer certType;
        private String certTypeDesc;
        private String fileUrl;
    }

    @Data
    @Schema(description = "评价")
    public static class ReviewItem implements Serializable {
        private Long id;
        private Integer rating;
        private Integer attitudeScore;
        private Integer qualityScore;
        private Integer punctualityScore;
        private String content;
        private String images;
        private String reviewerName;
        private String replyContent;
        private String createTime;
    }
}
