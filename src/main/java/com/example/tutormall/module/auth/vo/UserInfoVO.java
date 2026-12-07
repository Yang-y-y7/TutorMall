package com.example.tutormall.module.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.Set;

@Data
@Builder
@Schema(description = "登录用户信息")
public class UserInfoVO implements Serializable {

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "登录账号")
    private String username;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "脱敏手机号")
    private String phone;

    @Schema(description = "用户类型：1 学生/家长 2 老师 3 管理员")
    private Integer userType;

    @Schema(description = "用户类型描述")
    private String userTypeDesc;

    @Schema(description = "权限标识集合")
    private Set<String> permissions;
}
