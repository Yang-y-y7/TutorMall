package com.example.tutormall.module.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(description = "用户列表项")
public class UserVO implements Serializable {

    private Long id;

    private String username;

    @Schema(description = "脱敏手机号")
    private String phone;

    private String nickname;

    private String realName;

    private String avatar;

    private Integer gender;

    private String genderDesc;

    private Integer userType;

    @Schema(description = "用户类型描述")
    private String userTypeDesc;

    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    private LocalDateTime lastLoginTime;

    private String lastLoginIp;

    private LocalDateTime createTime;

    @Schema(description = "老师状态描述（仅老师账号有值）：待审核 / 已通过未上架 / 已上架 / 已驳回 / 未入驻")
    private String teacherStatusDesc;
}
