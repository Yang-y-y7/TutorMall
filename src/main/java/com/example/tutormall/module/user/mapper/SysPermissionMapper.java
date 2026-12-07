package com.example.tutormall.module.user.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 权限查询（后台 RBAC）
 */
@Mapper
public interface SysPermissionMapper {

    /**
     * 查询某用户拥有的权限标识
     */
    @Select("""
            SELECT DISTINCT p.perm_code
              FROM sys_permission p
              JOIN sys_role_permission rp ON rp.permission_id = p.id
              JOIN sys_user_role ur ON ur.role_id = rp.role_id
             WHERE ur.user_id = #{userId}
               AND p.perm_code IS NOT NULL
               AND p.perm_code <> ''
               AND p.status = 1
               AND p.deleted = 0
            """)
    List<String> selectPermCodesByUserId(@Param("userId") Long userId);
}
