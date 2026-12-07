package com.example.tutormall.module.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "注册请求（账号注册，不需要手机号与验证码；手机号可在家长端/老师端个人资料里绑定）")
public class RegisterDTO {

    @Schema(description = "登录账号，4-20 位字母数字下划线", example = "parent02")
    @NotBlank(message = "账号不能为空")
    @Pattern(regexp = "^[a-zA-Z0-9_]{4,20}$", message = "账号需为 4-20 位字母、数字或下划线")
    private String username;

    @Schema(description = "密码，6-20 位", example = "123456")
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度需在 6-20 位之间")
    private String password;

    @Schema(description = "确认密码", example = "123456")
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;

    @Schema(description = "昵称，可选，默认与账号一致", example = "小明妈妈")
    private String nickname;

    @Schema(description = "用户类型：1 学生/家长，2 老师", example = "1")
    @NotNull(message = "请选择注册身份")
    private Integer userType;
}
