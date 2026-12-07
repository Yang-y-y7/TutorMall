package com.example.tutormall.module.order.controller;

import com.example.tutormall.common.annotation.RateLimit;
import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.common.result.R;
import com.example.tutormall.module.order.dto.OrderCancelDTO;
import com.example.tutormall.module.order.dto.OrderCreateDTO;
import com.example.tutormall.module.order.dto.PayDTO;
import com.example.tutormall.module.order.service.OrderService;
import com.example.tutormall.module.order.service.PaymentService;
import com.example.tutormall.module.order.vo.OrderDetailVO;
import com.example.tutormall.module.order.vo.OrderVO;
import com.example.tutormall.module.order.vo.PayResultVO;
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
 * 家长端 - 订单与支付
 */
@Tag(name = "31. 家长端-订单与支付")
@RestController
@RequestMapping("/api/parent/orders")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PARENT')")
public class ParentOrderController {

    private final OrderService orderService;
    private final PaymentService paymentService;

    @Operation(summary = "获取下单幂等令牌", description = "创建订单前先获取，10 分钟内有效")
    @GetMapping("/token")
    public R<String> token() {
        return R.ok(orderService.createOrderToken());
    }

    @Operation(summary = "创建订单", description = "CAS 抢占时段并锁定 15 分钟，超时自动关闭")
    @RateLimit(key = "order-create", limit = 20, seconds = 60, message = "下单过于频繁，请稍后再试")
    @PostMapping
    public R<Long> create(@Valid @RequestBody OrderCreateDTO dto) {
        return R.ok("下单成功，请尽快支付", orderService.createOrder(dto));
    }

    @Operation(summary = "我的订单列表", description = "status 不传为全部")
    @GetMapping
    public R<PageResult<OrderVO>> list(
            @Parameter(description = "订单状态：10待支付 20已支付 25已确认 30上课中 40待确认 50已完成 90退款中 100已退款")
            @RequestParam(required = false) Integer status,
            PageQuery query) {
        return R.ok(orderService.parentOrders(status, query));
    }

    @Operation(summary = "订单详情", description = "含状态时间轴与退款单")
    @GetMapping("/{id}")
    public R<OrderDetailVO> detail(@PathVariable Long id) {
        return R.ok(orderService.detail(id));
    }

    @Operation(summary = "取消订单", description = "未支付直接关闭；已支付走退款流程（不足 24 小时扣 20% 违约金）")
    @PostMapping("/{id}/cancel")
    public R<Void> cancel(@PathVariable Long id, @Valid @RequestBody OrderCancelDTO dto) {
        orderService.cancelByParent(id, dto.getReason());
        return R.ok("已提交", null);
    }

    @Operation(summary = "确认完成")
    @PostMapping("/{id}/confirm")
    public R<Void> confirm(@PathVariable Long id) {
        orderService.confirmByParent(id);
        return R.ok("已确认完成", null);
    }

    @Operation(summary = "发起模拟支付", description = "返回支付单号，前端据此调用模拟回调")
    @PostMapping("/{id}/pay")
    public R<PayResultVO> pay(@PathVariable Long id, @Valid @RequestBody PayDTO dto) {
        return R.ok(paymentService.createPayment(id, dto.getPayType()));
    }

    @Operation(summary = "模拟支付回调", description = "演示用：真实场景由支付渠道异步调用，重复回调只生效一次")
    @PostMapping("/pay/callback")
    public R<Void> payCallback(@RequestParam String payNo) {
        paymentService.mockCallback(payNo);
        return R.ok("支付成功", null);
    }
}
