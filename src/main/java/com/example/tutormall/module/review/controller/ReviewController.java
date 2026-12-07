package com.example.tutormall.module.review.controller;

import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.common.result.R;
import com.example.tutormall.common.utils.SecurityUtils;
import com.example.tutormall.module.review.dto.ReviewDTO;
import com.example.tutormall.module.review.dto.ReviewReplyDTO;
import com.example.tutormall.module.review.service.ReviewService;
import com.example.tutormall.module.review.vo.ReviewVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * 评价：家长提交与查看，老师回复
 */
@Tag(name = "32. 评价")
@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @Operation(summary = "提交评价", description = "一单一评，课程完成后才能评价")
    @PostMapping
    @PreAuthorize("hasRole('PARENT')")
    public R<Long> create(@Valid @RequestBody ReviewDTO dto) {
        return R.ok("评价成功", reviewService.create(SecurityUtils.getUserId(), dto));
    }

    @Operation(summary = "我的评价")
    @GetMapping("/my")
    @PreAuthorize("hasRole('PARENT')")
    public R<PageResult<ReviewVO>> my(PageQuery query) {
        return R.ok(reviewService.myReviews(SecurityUtils.getUserId(), query));
    }

    @Operation(summary = "老师收到的评价")
    @GetMapping("/teacher")
    @PreAuthorize("hasRole('TEACHER')")
    public R<PageResult<ReviewVO>> teacher(PageQuery query) {
        return R.ok(reviewService.teacherReviews(SecurityUtils.getUserId(), query));
    }

    @Operation(summary = "老师回复评价")
    @PostMapping("/{id}/reply")
    @PreAuthorize("hasRole('TEACHER')")
    public R<Void> reply(@PathVariable Long id, @RequestBody @Valid ReviewReplyDTO body) {
        reviewService.reply(SecurityUtils.getUserId(), id, body.getContent());
        return R.ok("回复成功", null);
    }
}
