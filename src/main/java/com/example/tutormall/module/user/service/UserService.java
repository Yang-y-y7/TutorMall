package com.example.tutormall.module.user.service;

import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.module.user.dto.UpdateProfileDTO;
import com.example.tutormall.module.user.vo.MyProfileVO;
import com.example.tutormall.module.user.vo.UserVO;

/**
 * 用户管理（管理端）
 */
public interface UserService {

    PageResult<UserVO> page(String keyword, Integer userType, Integer status, PageQuery query);

    /**
     * 启用 / 禁用账号。禁用时同步清理登录态，让该用户下一次请求立即失效。
     */
    void updateStatus(Long userId, boolean enabled);

    /** 我的个人资料（家长端 / 老师端共用，手机号本人可见明文） */
    MyProfileVO myProfile();

    /** 更新昵称 / 绑定或解绑手机号 */
    MyProfileVO updateMyProfile(UpdateProfileDTO dto);
}
