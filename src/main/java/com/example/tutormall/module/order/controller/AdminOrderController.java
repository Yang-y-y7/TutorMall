package com.example.tutormall.module.order.controller;

import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.common.annotation.Log;
import com.example.tutormall.common.result.R;
import com.example.tutormall.module.system.export.service.ExportService;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import com.example.tutormall.module.order.service.OrderService;
import com.example.tutormall.module.order.vo.OrderDetailVO;
import com.example.tutormall.module.order.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端 - 订单管理
 */
@Tag(name = "13. 管理端-订单管理")
@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderController {

    private final OrderService orderService;
    private final ExportService exportService;

    @Operation(summary = "全量订单")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('order:list')")
    @GetMapping
    public R<PageResult<OrderVO>> list(
            @Parameter(description = "订单状态，不传为全部") @RequestParam(required = false) Integer status,
            @Parameter(description = "订单号 / 学员姓名 / 联系电话") @RequestParam(required = false) String keyword,
            PageQuery query) {
        return R.ok(orderService.adminOrders(status, keyword, query));
    }

    @Operation(summary = "订单详情")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('order:list')")
    @GetMapping("/{id}")
    public R<OrderDetailVO> detail(@PathVariable Long id) {
        return R.ok(orderService.detail(id));
    }

    @Operation(summary = "强制关闭待支付订单")
    @Log(module = "订单管理", operation = "强制关闭订单")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('order:close')")
    @PostMapping("/{id}/close")
    public R<Void> close(@PathVariable Long id,
                         @RequestParam(required = false, defaultValue = "管理员关闭") String reason) {
        orderService.adminClose(id, reason);
        return R.ok("已关闭", null);
    }

    @Operation(summary = "导出订单 Excel", description = "按当前筛选条件导出，单次上限 1 万条")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('order:export')")
    @GetMapping("/export")
    public void export(
            @Parameter(description = "订单状态，不传为全部") @RequestParam(required = false) Integer status,
            @Parameter(description = "订单号 / 学员姓名 / 联系电话") @RequestParam(required = false) String keyword,
            HttpServletResponse response) throws IOException {
        exportService.exportOrders(response, status, keyword);
    }
}
