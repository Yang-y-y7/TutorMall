package com.example.tutormall.module.auth.service;

import com.example.tutormall.module.auth.dto.LoginDTO;
import com.example.tutormall.module.auth.dto.RegisterDTO;
import com.example.tutormall.module.auth.dto.SmsLoginDTO;
import com.example.tutormall.module.auth.vo.LoginVO;
import com.example.tutormall.module.auth.vo.SmsCodeVO;
import com.example.tutormall.module.auth.vo.UserInfoVO;

/**
 * 认证服务
 */
public interface AuthService {

    /**
     * 发送短信验证码（当前为模拟发送，验证码写入 Redis 并在响应中回显）
     *
     * @param phone 手机号
     * @param scene 场景：register / login
     */
    SmsCodeVO sendSmsCode(String phone, String scene);

    /**
     * 注册并自动登录
     */
    LoginVO register(RegisterDTO dto);

    /**
     * 账号密码登录
     */
    LoginVO login(LoginDTO dto);

    /**
     * 短信验证码登录（手机号未注册时自动注册为学生账号）
     */
    LoginVO loginBySms(SmsLoginDTO dto);

    /**
     * 当前登录用户信息
     */
    UserInfoVO currentUser();

    /**
     * 退出登录：把当前 token 的 jti 加入黑名单
     */
    void logout(String token);
}
