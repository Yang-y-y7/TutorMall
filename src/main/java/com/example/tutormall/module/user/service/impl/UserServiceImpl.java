package com.example.tutormall.module.user.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.tutormall.common.constant.RedisKeyConstant;
import com.example.tutormall.common.enums.UserTypeEnum;
import com.example.tutormall.common.exception.BizException;
import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.common.result.ResultCode;
import com.example.tutormall.common.security.LoginUser;
import com.example.tutormall.common.utils.SecurityUtils;
import com.example.tutormall.common.utils.WebUtils;
import com.example.tutormall.module.user.entity.SysUser;
import com.example.tutormall.module.user.mapper.SysUserMapper;
import com.example.tutormall.module.user.service.UserService;
import com.example.tutormall.module.teacher.entity.TeacherProfile;
import com.example.tutormall.module.user.dto.UpdateProfileDTO;
import com.example.tutormall.module.teacher.mapper.TeacherProfileMapper;
import com.example.tutormall.module.user.vo.MyProfileVO;
import com.example.tutormall.module.user.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 用户管理实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final SysUserMapper sysUserMapper;
    private final TeacherProfileMapper teacherProfileMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public PageResult<UserVO> page(String keyword, Integer userType, Integer status, PageQuery query) {
        var wrapper = Wrappers.<SysUser>lambdaQuery().orderByDesc(SysUser::getId);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SysUser::getUsername, keyword)
                    .or().like(SysUser::getNickname, keyword)
                    .or().like(SysUser::getPhone, keyword)
                    .or().like(SysUser::getRealName, keyword));
        }
        if (userType != null) {
            wrapper.eq(SysUser::getUserType, userType);
        }
        if (status != null) {
            wrapper.eq(SysUser::getStatus, status);
        }

        Page<SysUser> page = query.toPage();
        IPage<SysUser> result = sysUserMapper.selectPage(page, wrapper);

        /* 老师账号补「入驻/上架状态」：避免管理端看到的是账号、家长端看到的是上架老师，两边口径对不上被误判为 bug */
        List<Long> teacherUserIds = result.getRecords().stream()
                .filter(u -> Objects.equals(u.getUserType(), UserTypeEnum.TEACHER.getCode()))
                .map(SysUser::getId)
                .collect(Collectors.toList());
        Map<Long, TeacherProfile> teacherMap = teacherUserIds.isEmpty()
                ? Map.of()
                : teacherProfileMapper.selectList(Wrappers.<TeacherProfile>lambdaQuery()
                        .in(TeacherProfile::getUserId, teacherUserIds))
                .stream().collect(Collectors.toMap(TeacherProfile::getUserId, Function.identity(), (a, b) -> a));

        List<UserVO> records = new ArrayList<>(result.getRecords().size());
        for (SysUser user : result.getRecords()) {
            UserVO vo = toVO(user);
            if (Objects.equals(user.getUserType(), UserTypeEnum.TEACHER.getCode())) {
                vo.setTeacherStatusDesc(teacherStatusDesc(teacherMap.get(user.getId())));
            }
            records.add(vo);
        }
        PageResult<UserVO> pageResult = new PageResult<>();
        pageResult.setTotal(result.getTotal());
        pageResult.setPageNum(result.getCurrent());
        pageResult.setPageSize(result.getSize());
        pageResult.setRecords(records);
        return pageResult;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long userId, boolean enabled) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ResultCode.USER_NOT_FOUND);
        }
        if (Objects.equals(user.getUserType(), UserTypeEnum.ADMIN.getCode())) {
            throw new BizException(ResultCode.OPERATION_FAILED, "管理员账号不支持在此处禁用");
        }
        if (Objects.equals(userId, SecurityUtils.getUserId())) {
            throw new BizException(ResultCode.OPERATION_FAILED, "不能操作自己的账号");
        }

        sysUserMapper.update(null, Wrappers.<SysUser>lambdaUpdate()
                .eq(SysUser::getId, userId)
                .set(SysUser::getStatus, enabled ? 1 : 0));

        if (!enabled) {
            // 清掉登录态缓存：下一次请求回源数据库时发现已禁用，立即返回未登录
            redisTemplate.delete(RedisKeyConstant.loginUser(userId));
            log.info("已禁用用户 {} 并清理其登录态", userId);
        }
    }

    /**
     * 老师账号的入驻状态描述，口径与「找老师」列表一致：只有「已通过 + 已上架」才会出现在家长端
     */
    private String teacherStatusDesc(TeacherProfile profile) {
        if (profile == null || profile.getSubmitTime() == null) {
            return "未入驻";
        }
        Integer audit = profile.getAuditStatus();
        if (Objects.equals(audit, 0)) {
            return "待审核";
        }
        if (Objects.equals(audit, 2)) {
            return "已驳回";
        }
        if (Objects.equals(audit, 1)) {
            return Objects.equals(profile.getStatus(), 1) ? "已上架" : "已通过未上架";
        }
        return "";
    }

    private UserVO toVO(SysUser user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setPhone(WebUtils.maskPhone(user.getPhone()));
        vo.setNickname(user.getNickname());
        vo.setRealName(user.getRealName());
        vo.setAvatar(user.getAvatar());
        vo.setGender(user.getGender());
        vo.setGenderDesc(genderDesc(user.getGender()));
        vo.setUserType(user.getUserType());
        UserTypeEnum type = UserTypeEnum.fromCode(user.getUserType());
        vo.setUserTypeDesc(type == null ? "" : type.getDesc());
        vo.setStatus(user.getStatus());
        vo.setStatusDesc(switch (user.getStatus() == null ? 0 : user.getStatus()) {
            case 1 -> "正常";
            case 2 -> "已注销";
            default -> "已禁用";
        });
        vo.setLastLoginTime(user.getLastLoginTime());
        vo.setLastLoginIp(user.getLastLoginIp());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }

    private String genderDesc(Integer gender) {
        if (gender == null) {
            return "未知";
        }
        return switch (gender) {
            case 1 -> "男";
            case 2 -> "女";
            default -> "未知";
        };
    }

    /* ==================== 家长端 / 老师端：我的资料 ==================== */

    @Override
    public MyProfileVO myProfile() {
        SysUser user = sysUserMapper.selectById(SecurityUtils.getUserId());
        if (user == null) {
            throw new BizException(ResultCode.USER_NOT_FOUND);
        }
        return toMyProfileVO(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MyProfileVO updateMyProfile(UpdateProfileDTO dto) {
        Long userId = SecurityUtils.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ResultCode.USER_NOT_FOUND);
        }

        var update = Wrappers.<SysUser>lambdaUpdate().eq(SysUser::getId, userId);
        boolean touched = false;

        if (StringUtils.hasText(dto.getNickname())) {
            update.set(SysUser::getNickname, dto.getNickname().trim());
            touched = true;
        }

        /* phone 传 null 表示不修改，传空串表示解绑 */
        if (dto.getPhone() != null) {
            String phone = dto.getPhone().trim();
            if (StringUtils.hasText(phone)) {
                Long exists = sysUserMapper.selectCount(Wrappers.<SysUser>lambdaQuery()
                        .eq(SysUser::getPhone, phone)
                        .ne(SysUser::getId, userId));
                if (exists != null && exists > 0) {
                    throw new BizException(ResultCode.PHONE_EXISTS);
                }
            }
            update.set(SysUser::getPhone, StringUtils.hasText(phone) ? phone : null);
            touched = true;
        }

        if (touched) {
            sysUserMapper.update(null, update);
        }

        SysUser latest = sysUserMapper.selectById(userId);
        refreshLoginState(latest);
        return toMyProfileVO(latest);
    }

    /** 同步刷新 Redis 登录态里的昵称，避免改完昵称页面还显示旧值（不清缓存，避免把用户踢下线） */
    private void refreshLoginState(SysUser user) {
        String key = RedisKeyConstant.loginUser(user.getId());
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached instanceof LoginUser loginUser) {
            loginUser.setNickname(user.getNickname());
            loginUser.setAvatar(user.getAvatar());
            Long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);
            if (ttl != null && ttl > 0) {
                redisTemplate.opsForValue().set(key, loginUser, ttl, TimeUnit.SECONDS);
            }
        }
    }

    private MyProfileVO toMyProfileVO(SysUser user) {
        MyProfileVO vo = new MyProfileVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setPhone(user.getPhone());
        vo.setPhoneBound(StringUtils.hasText(user.getPhone()));
        vo.setUserType(user.getUserType());
        UserTypeEnum type = UserTypeEnum.fromCode(user.getUserType());
        vo.setUserTypeDesc(type == null ? "" : type.getDesc());
        vo.setAvatar(user.getAvatar());
        return vo;
    }
}
