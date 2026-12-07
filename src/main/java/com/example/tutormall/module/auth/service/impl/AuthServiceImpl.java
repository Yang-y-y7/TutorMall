package com.example.tutormall.module.auth.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.tutormall.common.constant.RedisKeyConstant;
import com.example.tutormall.common.enums.UserTypeEnum;
import com.example.tutormall.common.exception.BizException;
import com.example.tutormall.common.result.ResultCode;
import com.example.tutormall.common.security.JwtTokenProvider;
import com.example.tutormall.common.security.LoginUser;
import com.example.tutormall.common.utils.SecurityUtils;
import com.example.tutormall.common.utils.WebUtils;
import com.example.tutormall.module.auth.dto.LoginDTO;
import com.example.tutormall.module.auth.dto.RegisterDTO;
import com.example.tutormall.module.auth.dto.SmsLoginDTO;
import com.example.tutormall.module.auth.service.AuthService;
import com.example.tutormall.module.auth.vo.LoginVO;
import com.example.tutormall.module.auth.vo.SmsCodeVO;
import com.example.tutormall.module.auth.vo.UserInfoVO;
import com.example.tutormall.module.user.entity.SysUser;
import com.example.tutormall.module.user.mapper.SysPermissionMapper;
import com.example.tutormall.module.user.mapper.SysUserMapper;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final int SMS_CODE_EXPIRE_SECONDS = 300;
    private static final int SMS_SEND_INTERVAL_SECONDS = 60;
    private static final String SCENE_REGISTER = "register";
    private static final String SCENE_LOGIN = "login";

    private final SysUserMapper sysUserMapper;
    private final SysPermissionMapper sysPermissionMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${tutor.sms.mock:true}")
    private boolean smsMock;

    @Override
    public SmsCodeVO sendSmsCode(String phone, String scene) {
        String actualScene = StringUtils.hasText(scene) ? scene : SCENE_LOGIN;

        // 1. 频控：同一手机号 60 秒内只能发送一次
        String limitKey = RedisKeyConstant.smsSendLimit(phone);
        if (redisTemplate.hasKey(limitKey)) {
            throw new BizException(ResultCode.SMS_SEND_TOO_FREQUENT);
        }

        // 2. 生成验证码并写入 Redis，TTL 即生命周期，无需建表
        String code = RandomUtil.randomNumbers(6);
        redisTemplate.opsForValue().set(RedisKeyConstant.smsCode(actualScene, phone), code,
                SMS_CODE_EXPIRE_SECONDS, TimeUnit.SECONDS);
        redisTemplate.opsForValue().set(limitKey, "1", SMS_SEND_INTERVAL_SECONDS, TimeUnit.SECONDS);

        log.info("【模拟短信】手机号={} 场景={} 验证码={}", phone, actualScene, code);

        return new SmsCodeVO(phone, SMS_CODE_EXPIRE_SECONDS, smsMock ? code : null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO register(RegisterDTO dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new BizException(ResultCode.PASSWORD_CONFIRM_ERROR);
        }
        if (!UserTypeEnum.PARENT.getCode().equals(dto.getUserType())
                && !UserTypeEnum.TEACHER.getCode().equals(dto.getUserType())) {
            throw new BizException(ResultCode.PARAM_ERROR, "注册身份只能是家长或家教老师");
        }

        /* 账号注册：不需要手机号与验证码，手机号由家长端/老师端个人资料自行绑定 */
        Long sameUsername = sysUserMapper.selectCount(
                Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, dto.getUsername()));
        if (sameUsername != null && sameUsername > 0) {
            throw new BizException(ResultCode.USERNAME_EXISTS);
        }

        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(StringUtils.hasText(dto.getNickname()) ? dto.getNickname() : dto.getUsername());
        user.setUserType(dto.getUserType());
        user.setGender(0);
        user.setStatus(1);
        sysUserMapper.insert(user);

        return buildLoginResult(user);
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        SysUser user = sysUserMapper.selectOne(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getUsername, dto.getAccount())
                .or()
                .eq(SysUser::getPhone, dto.getAccount()));
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException(ResultCode.PASSWORD_ERROR);
        }
        assertUserAvailable(user);
        recordLogin(user.getId());
        return buildLoginResult(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO loginBySms(SmsLoginDTO dto) {
        verifySmsCode(dto.getPhone(), SCENE_LOGIN, dto.getCode());

        SysUser user = sysUserMapper.selectOne(
                Wrappers.<SysUser>lambdaQuery().eq(SysUser::getPhone, dto.getPhone()));

        /* 注册统一走「账号注册」，短信登录不再自动建号：手机号未绑定账号时提示去注册或先绑定 */
        if (user == null) {
            throw new BizException(ResultCode.USER_NOT_FOUND, "该手机号尚未绑定账号，请使用账号密码注册/登录后再绑定手机号");
        }
        assertUserAvailable(user);

        recordLogin(user.getId());
        return buildLoginResult(user);
    }

    @Override
    public UserInfoVO currentUser() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser user = sysUserMapper.selectById(loginUser.getUserId());
        if (user == null) {
            throw new BizException(ResultCode.USER_NOT_FOUND);
        }
        UserTypeEnum typeEnum = UserTypeEnum.fromCode(user.getUserType());
        return UserInfoVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .phone(WebUtils.maskPhone(user.getPhone()))
                .userType(user.getUserType())
                .userTypeDesc(typeEnum == null ? "" : typeEnum.getDesc())
                .permissions(loadPermissions(user))
                .build();
    }

    @Override
    public void logout(String token) {
        if (!StringUtils.hasText(token)) {
            return;
        }
        try {
            Claims claims = jwtTokenProvider.parseToken(token);
            String jti = claims.getId();
            long remaining = jwtTokenProvider.getRemainingSeconds(claims);
            if (remaining > 0) {
                redisTemplate.opsForValue().set(RedisKeyConstant.tokenBlacklist(jti), "1",
                        remaining, TimeUnit.SECONDS);
            }
            Long userId = Long.valueOf(claims.getSubject());
            redisTemplate.delete(RedisKeyConstant.loginUser(userId));
            redisTemplate.delete(RedisKeyConstant.tokenValid(userId, jti));
        } catch (Exception e) {
            log.debug("退出登录时 token 解析失败，忽略: {}", e.getMessage());
        }
    }

    // ------------------------------------------------------------------

    private void verifySmsCode(String phone, String scene, String code) {
        String key = RedisKeyConstant.smsCode(scene, phone);
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached == null) {
            throw new BizException(ResultCode.SMS_CODE_EXPIRED);
        }
        if (!cached.toString().equals(code)) {
            throw new BizException(ResultCode.SMS_CODE_ERROR);
        }
        redisTemplate.delete(key);
    }

    private void assertUserAvailable(SysUser user) {
        if (user.getStatus() == null || user.getStatus() == 0) {
            throw new BizException(ResultCode.USER_DISABLED);
        }
        if (user.getStatus() == 2) {
            throw new BizException(ResultCode.USER_NOT_FOUND, "该账号已注销");
        }
    }

    private void recordLogin(Long userId) {
        SysUser update = new SysUser();
        update.setId(userId);
        update.setLastLoginTime(LocalDateTime.now());
        update.setLastLoginIp(WebUtils.getClientIp());
        sysUserMapper.updateById(update);
    }

    private LoginVO buildLoginResult(SysUser user) {
        LoginUser loginUser = LoginUser.from(user);
        loginUser.setPermissions(loadPermissions(user));

        String token = jwtTokenProvider.createToken(loginUser);
        long expireSeconds = jwtTokenProvider.getExpireSeconds();

        // 登录态写入 Redis：既做鉴权缓存，也是后续「踢人」的抓手
        redisTemplate.opsForValue().set(RedisKeyConstant.loginUser(user.getId()), loginUser,
                expireSeconds, TimeUnit.SECONDS);
        redisTemplate.opsForValue().set(RedisKeyConstant.tokenValid(user.getId(), loginUser.getJti()), "1",
                expireSeconds, TimeUnit.SECONDS);

        UserTypeEnum typeEnum = UserTypeEnum.fromCode(user.getUserType());
        UserInfoVO userInfo = UserInfoVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .phone(WebUtils.maskPhone(user.getPhone()))
                .userType(user.getUserType())
                .userTypeDesc(typeEnum == null ? "" : typeEnum.getDesc())
                .permissions(loginUser.getPermissions())
                .build();

        return new LoginVO(token, "Bearer", expireSeconds, userInfo);
    }

    private Set<String> loadPermissions(SysUser user) {
        if (!UserTypeEnum.ADMIN.getCode().equals(user.getUserType())) {
            return new HashSet<>();
        }
        List<String> codes = sysPermissionMapper.selectPermCodesByUserId(user.getId());
        return new HashSet<>(codes);
    }
}
