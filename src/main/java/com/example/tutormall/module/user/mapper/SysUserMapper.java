package com.example.tutormall.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.tutormall.module.user.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户表 Mapper
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
}
