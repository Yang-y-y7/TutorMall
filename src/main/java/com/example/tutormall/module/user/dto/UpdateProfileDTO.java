package com.example.tutormall.module.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "更新个人资料（家长端 / 老师端自助）")
public class UpdateProfileDTO {

    @Schema(description = "昵称", example = "小明妈妈")
    @Size(max = 30, message = "昵称不能超过 30 个字符")
    private String nickname;

    @Schema(description = "手机号：传空串表示解绑，不传表示不修改", example = "13800000001")
    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
}
