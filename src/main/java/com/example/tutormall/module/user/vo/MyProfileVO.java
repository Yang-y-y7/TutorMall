package com.example.tutormall.module.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "我的个人资料")
public class MyProfileVO implements Serializable {

    private Long id;

    private String username;

    private String nickname;

    @Schema(description = "手机号（本人可见明文，未绑定时为 null）")
    private String phone;

    private Integer userType;

    private String userTypeDesc;

    private String avatar;

    @Schema(description = "是否已绑定手机号")
    private Boolean phoneBound;
}
