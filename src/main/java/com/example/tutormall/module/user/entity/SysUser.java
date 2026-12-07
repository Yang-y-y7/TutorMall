package com.example.tutormall.module.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.example.tutormall.common.entity.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 用户主表（家长 / 家教老师 / 管理员共用）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

    private String username;

    /** BCrypt 密文，任何情况下都不返回给前端 */
    @JsonIgnore
    private String password;

    private String phone;

    private String email;

    private String nickname;

    private String avatar;

    /** 0未知 1男 2女 */
    private Integer gender;

    /** 1家长 2家教老师 3管理员 */
    private Integer userType;

    private String realName;

    /** 0禁用 1正常 2注销 */
    private Integer status;

    private LocalDateTime lastLoginTime;

    private String lastLoginIp;
}
