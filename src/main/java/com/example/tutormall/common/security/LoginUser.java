package com.example.tutormall.common.security;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.example.tutormall.module.user.entity.SysUser;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 登录用户：既作为 Spring Security 的 principal，也作为 Redis 中的登录态缓存对象
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LoginUser implements UserDetails, Serializable {

    private static final long serialVersionUID = 1L;

    private Long userId;
    private String username;
    private String password;
    private String nickname;
    private String avatar;
    private Integer userType;
    private Integer status;
    private Set<String> permissions;

    /** 当前请求所用 token 的 jti，不入缓存 */
    private transient String jti;

    public static LoginUser from(SysUser user) {
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(user.getId());
        loginUser.setUsername(user.getUsername());
        loginUser.setPassword(user.getPassword());
        loginUser.setNickname(user.getNickname());
        loginUser.setAvatar(user.getAvatar());
        loginUser.setUserType(user.getUserType());
        loginUser.setStatus(user.getStatus());
        return loginUser;
    }

    @Override
    @JsonIgnore
    public Collection<? extends GrantedAuthority> getAuthorities() {
        java.util.Set<String> authorities = new java.util.HashSet<>();
        // 角色标识，配合 @PreAuthorize("hasRole('ADMIN')") 使用
        if (userType != null) {
            switch (userType) {
                case 1 -> authorities.add("ROLE_PARENT");
                case 2 -> authorities.add("ROLE_TEACHER");
                case 3 -> authorities.add("ROLE_ADMIN");
                default -> authorities.add("ROLE_USER");
            }
        } else {
            authorities.add("ROLE_USER");
        }
        // 管理端细粒度权限标识，配合 @PreAuthorize("hasAuthority('dict:add')")
        if (permissions != null) {
            authorities.addAll(permissions);
        }
        return authorities.stream().map(SimpleGrantedAuthority::new).collect(Collectors.toList());
    }

    @Override
    @JsonIgnore
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    @JsonIgnore
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    @JsonIgnore
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    @JsonIgnore
    public boolean isEnabled() {
        return status != null && status == 1;
    }
}
