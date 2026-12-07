package com.example.tutormall.module.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "登录结果")
public class LoginVO {

    @Schema(description = "访问令牌，放入请求头 Authorization: Bearer {token}")
    private String token;

    @Schema(description = "令牌类型")
    private String tokenType;

    @Schema(description = "有效期（秒）")
    private Long expireSeconds;

    @Schema(description = "用户信息")
    private UserInfoVO userInfo;
}
