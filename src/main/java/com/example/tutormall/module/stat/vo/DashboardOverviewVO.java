package com.example.tutormall.module.stat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(description = "管理端核心指标")
public class DashboardOverviewVO implements Serializable {

    @Schema(description = "家长账号数")
    private Long parentCount;

    @Schema(description = "学员档案数")
    private Long studentCount;

    @Schema(description = "在架家教老师数")
    private Long teacherCount;

    @Schema(description = "待审核老师数")
    private Long pendingAuditCount;

    @Schema(description = "订单总数")
    private Long orderCount;

    @Schema(description = "今日新增订单数")
    private Long todayOrderCount;

    @Schema(description = "成交总额 GMV")
    private BigDecimal gmv;

    @Schema(description = "平台抽成")
    private BigDecimal platformFee;
}
