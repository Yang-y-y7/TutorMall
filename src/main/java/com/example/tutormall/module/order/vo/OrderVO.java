package com.example.tutormall.module.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Schema(description = "订单列表项")
public class OrderVO implements Serializable {

    private Long id;

    private String orderNo;

    private Long parentId;

    @Schema(description = "家长昵称")
    private String parentNickname;

    private Long teacherId;

    @Schema(description = "老师姓名")
    private String teacherName;

    @Schema(description = "老师学校")
    private String teacherSchool;

    private Long courseId;

    private String courseName;

    private Long studentId;

    private String studentName;

    private String studentGrade;

    private String subjectName;

    private String gradeName;

    private LocalDate teachDate;

    private LocalTime startTime;

    private LocalTime endTime;

    private BigDecimal unitPrice;

    private BigDecimal payAmount;

    private BigDecimal platformFee;

    private BigDecimal teacherIncome;

    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    private Integer payType;

    private LocalDateTime payTime;

    private LocalDateTime createTime;

    private LocalDateTime expireTime;

    private String contactPhone;

    @Schema(description = "是否已评价")
    private Boolean reviewed;
}
