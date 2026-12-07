package com.example.tutormall.module.order.controller;

import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.common.result.R;
import com.example.tutormall.module.order.dto.OrderCancelDTO;
import com.example.tutormall.module.order.service.OrderService;
import com.example.tutormall.module.order.vo.OrderDetailVO;
import com.example.tutormall.module.order.vo.OrderVO;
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
 * 老师端 - 接单与履约
 */
@Tag(name = "24. 老师端-订单")
@RestController
@RequestMapping("/api/teacher/orders")
@RequiredArgsConstructor
@PreAuthorize("hasRole('TEACHER')")
public class TeacherOrderController {

    private final OrderService orderService;

    @Operation(summary = "我接到的订单")
    @GetMapping
    public R<PageResult<OrderVO>> list(
            @Parameter(description = "订单状态，不传为全部") @RequestParam(required = false) Integer status,
            PageQuery query) {
        return R.ok(orderService.teacherOrders(status, query));
    }

    @Operation(summary = "订单详情")
    @GetMapping("/{id}")
    public R<OrderDetailVO> detail(@PathVariable Long id) {
        return R.ok(orderService.detail(id));
    }

    @Operation(summary = "确认接单")
    @PostMapping("/{id}/confirm")
    public R<Void> confirm(@PathVariable Long id) {
        orderService.confirmByTeacher(id);
        return R.ok("已确认接单", null);
    }

    @Operation(summary = "拒单 / 取消", description = "未支付直接拒单；已支付进入退款流程并通知家长")
    @PostMapping("/{id}/reject")
    public R<Void> reject(@PathVariable Long id, @Valid @RequestBody OrderCancelDTO dto) {
        orderService.rejectByTeacher(id, dto.getReason());
        return R.ok("已提交", null);
    }

    @Operation(summary = "开始上课")
    @PostMapping("/{id}/start")
    public R<Void> start(@PathVariable Long id) {
        orderService.startService(id);
        return R.ok("已开始上课", null);
    }

    @Operation(summary = "结束上课", description = "结束后进入待家长确认，7 天未确认自动完成")
    @PostMapping("/{id}/end")
    public R<Void> end(@PathVariable Long id) {
        orderService.endService(id);
        return R.ok("已结束上课", null);
    }
}
