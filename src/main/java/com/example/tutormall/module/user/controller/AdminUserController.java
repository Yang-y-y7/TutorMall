package com.example.tutormall.module.user.controller;

import com.example.tutormall.common.annotation.Log;
import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.common.result.R;
import com.example.tutormall.module.user.service.UserService;
import com.example.tutormall.module.user.vo.UserVO;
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
 * 管理端 - 用户管理
 */
@Tag(name = "18. 管理端-用户管理")
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UserService userService;

    @Operation(summary = "用户列表", description = "支持账号/昵称/手机号/姓名关键字，按角色与状态筛选")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('user:list')")
    @GetMapping
    public R<PageResult<UserVO>> page(
            @Parameter(description = "账号 / 昵称 / 手机号 / 姓名") @RequestParam(required = false) String keyword,
            @Parameter(description = "1 家长 2 老师 3 管理员") @RequestParam(required = false) Integer userType,
            @Parameter(description = "0 禁用 1 正常 2 注销") @RequestParam(required = false) Integer status,
            PageQuery query) {
        return R.ok(userService.page(keyword, userType, status, query));
    }

    @Operation(summary = "启用 / 禁用账号", description = "禁用后会清理该用户的登录态，下一次请求立即失效")
    @Log(module = "用户管理", operation = "启用或禁用账号")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('user:edit')")
    @PostMapping("/{id}/status")
    public R<Void> updateStatus(@PathVariable Long id,
                                @Parameter(description = "true 启用，false 禁用") @RequestParam boolean enabled) {
        userService.updateStatus(id, enabled);
        return R.ok(enabled ? "已启用" : "已禁用", null);
    }
}
