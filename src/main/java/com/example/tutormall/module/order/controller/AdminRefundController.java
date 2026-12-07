package com.example.tutormall.module.order.controller;

import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.common.annotation.Log;
import com.example.tutormall.common.result.R;
import com.example.tutormall.module.system.export.service.ExportService;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import com.example.tutormall.module.order.dto.RefundAuditDTO;
import com.example.tutormall.module.order.service.RefundService;
import com.example.tutormall.module.order.vo.RefundVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端 - 退款审核
 */
@Tag(name = "14. 管理端-退款审核")
@RestController
@RequestMapping("/api/admin/refunds")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminRefundController {

    private final RefundService refundService;
    private final ExportService exportService;

    @Operation(summary = "退款单列表")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('refund:list')")
    @GetMapping
    public R<PageResult<RefundVO>> list(
            @Parameter(description = "0待审核 1退款中 2成功 3驳回 4失败") @RequestParam(required = false) Integer status,
            PageQuery query) {
        return R.ok(refundService.adminPage(status, query));
    }

    @Operation(summary = "退款单详情")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('refund:list')")
    @GetMapping("/{id}")
    public R<RefundVO> detail(@PathVariable Long id) {
        return R.ok(refundService.detail(id));
    }

    @Operation(summary = "审核退款", description = "通过后模拟原路退回并释放时段；驳回则订单回到退款前状态")
    @Log(module = "退款审核", operation = "审核退款单")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('refund:audit')")
    @PostMapping("/{id}/audit")
    public R<Void> audit(@PathVariable Long id, @Valid @RequestBody RefundAuditDTO dto) {
        refundService.audit(id, dto.getApproved(), dto.getRemark());
        return R.ok(dto.getApproved() ? "已同意退款" : "已驳回", null);
    }

    @Operation(summary = "导出退款单 Excel")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('refund:list')")
    @GetMapping("/export")
    public void export(
            @Parameter(description = "0待审核 1退款中 2成功 3驳回 4失败") @RequestParam(required = false) Integer status,
            HttpServletResponse response) throws IOException {
        exportService.exportRefunds(response, status);
    }
}
