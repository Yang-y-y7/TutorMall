package com.example.tutormall.module.review.controller;

import com.example.tutormall.common.annotation.Log;
import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.common.result.R;
import com.example.tutormall.module.review.service.ReviewService;
import com.example.tutormall.module.review.vo.ReviewVO;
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
 * 管理端 - 评价管理
 */
@Tag(name = "19. 管理端-评价管理")
@RestController
@RequestMapping("/api/admin/reviews")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminReviewController {

    private final ReviewService reviewService;

    @Operation(summary = "评价列表", description = "可查看全部评价，含被隐藏的")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('review:list')")
    @GetMapping
    public R<PageResult<ReviewVO>> page(
            @Parameter(description = "评价内容关键字") @RequestParam(required = false) String keyword,
            @Parameter(description = "0 待审 1 显示 2 隐藏") @RequestParam(required = false) Integer status,
            PageQuery query) {
        return R.ok(reviewService.adminPage(keyword, status, query));
    }

    @Operation(summary = "隐藏 / 恢复评价", description = "隐藏后不计入老师均分，并重新计算评分")
    @Log(module = "评价管理", operation = "隐藏或恢复评价")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('review:hide')")
    @PostMapping("/{id}/status")
    public R<Void> updateStatus(@PathVariable Long id,
                                @Parameter(description = "true 显示，false 隐藏") @RequestParam boolean visible) {
        reviewService.updateStatus(id, visible);
        return R.ok(visible ? "已恢复显示" : "已隐藏", null);
    }
}
