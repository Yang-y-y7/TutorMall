package com.example.tutormall.module.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "账号密码登录请求")
public class LoginDTO {

    @Schema(description = "账号或手机号", example = "admin")
    @NotBlank(message = "账号不能为空")
    private String account;

    @Schema(description = "密码", example = "admin123")
    @NotBlank(message = "密码不能为空")
    private String password;
}
