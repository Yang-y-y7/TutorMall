package com.example.tutormall.module.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "短信验证码发送结果")
public class SmsCodeVO {

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "验证码有效期（秒）")
    private Integer expireSeconds;

    @Schema(description = "开发环境返回的验证码，生产环境为空")
    private String devCode;
}
