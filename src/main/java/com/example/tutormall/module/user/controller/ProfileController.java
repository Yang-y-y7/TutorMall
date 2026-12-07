package com.example.tutormall.module.user.controller;

import com.example.tutormall.common.annotation.Log;
import com.example.tutormall.common.result.R;
import com.example.tutormall.module.user.dto.UpdateProfileDTO;
import com.example.tutormall.module.user.service.UserService;
import com.example.tutormall.module.user.vo.MyProfileVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 家长端 / 老师端 - 我的资料（昵称、手机号绑定）
 */
@Tag(name = "20. 家长端/老师端-个人资料")
@RestController
@RequestMapping("/api/user/profile")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('PARENT','TEACHER','ADMIN')")
public class ProfileController {

    private final UserService userService;

    @Operation(summary = "我的资料", description = "手机号本人可见明文，未绑定时 phone 为 null")
    @GetMapping
    public R<MyProfileVO> myProfile() {
        return R.ok(userService.myProfile());
    }

    @Operation(summary = "更新昵称 / 绑定或解绑手机号", description = "phone 不传表示不修改，传空串表示解绑")
    @Log(module = "个人资料", operation = "更新个人资料")
    @PutMapping
    public R<MyProfileVO> update(@Valid @RequestBody UpdateProfileDTO dto) {
        return R.ok("已保存", userService.updateMyProfile(dto));
    }
}
