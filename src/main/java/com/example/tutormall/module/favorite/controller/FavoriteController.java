package com.example.tutormall.module.favorite.controller;

import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.common.result.R;
import com.example.tutormall.common.utils.SecurityUtils;
import com.example.tutormall.module.favorite.service.FavoriteService;
import com.example.tutormall.module.teacher.vo.TeacherCardVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 家长端 - 收藏老师
 */
@Tag(name = "33. 家长端-收藏")
@RestController
@RequestMapping("/api/parent/favorites")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PARENT')")
public class FavoriteController {

    private final FavoriteService favoriteService;

    @Operation(summary = "收藏 / 取消收藏", description = "返回 true 表示当前已收藏")
    @PostMapping("/{teacherId}/toggle")
    public R<Boolean> toggle(@PathVariable Long teacherId) {
        boolean favorited = favoriteService.toggle(SecurityUtils.getUserId(), teacherId);
        return R.ok(favorited ? "已收藏" : "已取消收藏", favorited);
    }

    @Operation(summary = "我的收藏")
    @GetMapping
    public R<PageResult<TeacherCardVO>> page(PageQuery query) {
        return R.ok(favoriteService.page(SecurityUtils.getUserId(), query));
    }
}
