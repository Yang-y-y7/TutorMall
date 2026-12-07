package com.example.tutormall.common.utils;

import com.example.tutormall.common.enums.UserTypeEnum;
import com.example.tutormall.common.exception.BizException;
import com.example.tutormall.common.result.ResultCode;
import com.example.tutormall.common.security.LoginUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 当前登录人上下文工具
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static LoginUser getLoginUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser loginUser)) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }
        return loginUser;
    }

    public static Long getUserId() {
        return getLoginUser().getUserId();
    }

    /**
     * 可选登录场景（如公开的老师主页要判断是否已收藏）：未登录返回 null 而不是抛异常
     */
    public static Long getUserIdOrNull() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser) {
            return loginUser.getUserId();
        }
        return null;
    }

    public static Integer getUserType() {
        return getLoginUser().getUserType();
    }

    public static boolean isAdmin() {
        return UserTypeEnum.ADMIN.getCode().equals(getUserType());
    }

    public static boolean isTeacher() {
        return UserTypeEnum.TEACHER.getCode().equals(getUserType());
    }

    public static boolean isParent() {
        return UserTypeEnum.PARENT.getCode().equals(getUserType());
    }

    /**
     * 校验资源归属：非本人且非管理员则拒绝
     */
    public static void assertOwner(Long ownerId) {
        if (!isAdmin() && !getUserId().equals(ownerId)) {
            throw new BizException(ResultCode.FORBIDDEN, "只能操作自己的数据");
        }
    }
}
