package com.example.tutormall.module.teacher.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "审核列表项")
public class TeacherAuditItemVO implements Serializable {

    private Long id;

    private Long userId;

    private String nickname;

    @Schema(description = "脱敏手机号")
    private String phone;

    private String realName;

    private String school;

    private String major;

    private String gradeLevelDesc;

    private String educationStageDesc;

    private String city;

    private String teachModeDesc;

    private BigDecimal hourlyPrice;

    private Integer auditStatus;

    private String auditStatusDesc;

    private String auditRemark;

    private LocalDateTime submitTime;

    private Integer auditTimes;

    @Schema(description = "认证材料数量")
    private Integer certCount;

    @Schema(description = "前 2 份认证材料的缩略图地址，审核队列行内展示用")
    private List<String> certThumbs;

    @Schema(description = "可教科目数量")
    private Integer subjectCount;

    private Integer status;
}
