package com.example.tutormall.module.stat.controller;

import com.example.tutormall.common.result.R;
import com.example.tutormall.module.stat.service.DashboardService;
import com.example.tutormall.module.stat.vo.DashboardChartsVO;
import com.example.tutormall.module.stat.vo.DashboardOverviewVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端数据看板
 */
@Tag(name = "11. 管理端-数据看板")
@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class DashboardController {

    private final DashboardService dashboardService;

    @Operation(summary = "核心指标", description = "用户数、老师数、待审核数、订单数、GMV、平台抽成")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('dashboard:view')")
    @GetMapping("/overview")
    public R<DashboardOverviewVO> overview() {
        return R.ok(dashboardService.overview());
    }

    @Operation(summary = "图表数据", description = "近 N 天订单/成交/新增家长趋势，科目与状态分布，老师成交排行")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('dashboard:view')")
    @GetMapping("/charts")
    public R<DashboardChartsVO> charts(
            @Parameter(description = "统计天数，7-90，默认 30") 
            @RequestParam(defaultValue = "30") int days) {
        return R.ok(dashboardService.charts(days));
    }
}
