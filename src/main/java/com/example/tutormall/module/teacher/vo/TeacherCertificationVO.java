package com.example.tutormall.module.teacher.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(description = "认证材料")
public class TeacherCertificationVO implements Serializable {

    private Long id;

    private Integer certType;

    @Schema(description = "材料类型描述")
    private String certTypeDesc;

    private String certName;

    private String certNo;

    private String fileUrl;

    private Integer auditStatus;

    private String auditStatusDesc;

    private String auditRemark;

    private LocalDateTime createTime;
}
