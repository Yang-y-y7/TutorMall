package com.example.tutormall.module.teacher.controller;

import com.example.tutormall.common.result.R;
import com.example.tutormall.module.teacher.service.TeacherCacheService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 管理端 - 缓存观测
 */
@Tag(name = "17. 管理端-缓存观测")
@RestController
@RequestMapping("/api/admin/cache")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminCacheController {

    private final TeacherCacheService teacherCacheService;

    @Operation(summary = "老师主页缓存命中统计", description = "本地缓存命中数、未命中数、命中率与缓存条目数")
    @GetMapping("/stats")
    public R<Map<String, Object>> stats() {
        return R.ok(teacherCacheService.stats());
    }
}
