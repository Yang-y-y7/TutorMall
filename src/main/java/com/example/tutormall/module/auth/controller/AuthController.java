package com.example.tutormall.module.auth.controller;

import com.example.tutormall.common.annotation.RateLimit;
import com.example.tutormall.common.result.R;
import com.example.tutormall.common.security.JwtTokenProvider;
import com.example.tutormall.module.auth.dto.LoginDTO;
import com.example.tutormall.module.auth.dto.RegisterDTO;
import com.example.tutormall.module.auth.dto.SmsLoginDTO;
import com.example.tutormall.module.auth.service.AuthService;
import com.example.tutormall.module.auth.vo.LoginVO;
import com.example.tutormall.module.auth.vo.SmsCodeVO;
import com.example.tutormall.module.auth.vo.UserInfoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口
 */
@Tag(name = "01. 认证")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtTokenProvider jwtTokenProvider;

    @Operation(summary = "发送短信验证码", description = "开发环境（tutor.sms.mock=true）会在响应中回显验证码，方便演示")
    @PostMapping("/sms-code")
    public R<SmsCodeVO> sendSmsCode(@RequestParam String phone,
                                    @RequestParam(defaultValue = "login") String scene) {
        return R.ok(authService.sendSmsCode(phone, scene));
    }

    @Operation(summary = "注册", description = "userType：1 学生/家长，2 老师；注册成功后直接返回登录令牌")
    @PostMapping("/register")
    public R<LoginVO> register(@Valid @RequestBody RegisterDTO dto) {
        return R.ok("注册成功", authService.register(dto));
    }

    @Operation(summary = "账号密码登录", description = "account 支持账号或手机号")
    @RateLimit(key = "login", limit = 10, seconds = 60, byIp = true, message = "登录过于频繁，请 1 分钟后再试")
    @PostMapping("/login")
    public R<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return R.ok("登录成功", authService.login(dto));
    }

    @Operation(summary = "短信验证码登录", description = "手机号未注册时将自动创建学生账号")
    @PostMapping("/login/sms")
    public R<LoginVO> loginBySms(@Valid @RequestBody SmsLoginDTO dto) {
        return R.ok("登录成功", authService.loginBySms(dto));
    }

    @Operation(summary = "当前登录用户信息")
    @GetMapping("/me")
    public R<UserInfoVO> me() {
        return R.ok(authService.currentUser());
    }

    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public R<Void> logout(HttpServletRequest request) {
        String header = request.getHeader(jwtTokenProvider.getHeader());
        String token = header;
        String prefix = jwtTokenProvider.getPrefix();
        if (header != null && prefix != null && header.startsWith(prefix)) {
            token = header.substring(prefix.length());
        }
        authService.logout(token);
        return R.ok("已退出登录", null);
    }
}
