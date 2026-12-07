package com.example.tutormall.common.aspect;

import com.example.tutormall.common.annotation.Log;
import com.example.tutormall.common.security.LoginUser;
import com.example.tutormall.common.utils.WebUtils;
import com.example.tutormall.module.system.log.entity.OperationLog;
import com.example.tutormall.module.system.log.mapper.OperationLogMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 操作日志切面
 * <p>只记录显式标注 {@link Log} 的方法，避免把读接口也写进日志表造成膨胀。
 * 密码类字段统一脱敏，日志写入失败不影响主流程。</p>
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class LogAspect {

    private static final int MAX_PARAM_LENGTH = 2000;
    private static final Pattern SENSITIVE = Pattern.compile(
            "(\"(?:password|confirmPassword|oldPassword|newPassword|code)\"\\s*:\\s*)\"[^\"]*\"");
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final OperationLogMapper operationLogMapper;

    @Around("@annotation(logAnnotation)")
    public Object around(ProceedingJoinPoint joinPoint, Log logAnnotation) throws Throwable {
        long start = System.currentTimeMillis();
        boolean success = true;
        String errorMsg = null;

        try {
            return joinPoint.proceed();
        } catch (Throwable throwable) {
            success = false;
            errorMsg = throwable.getMessage();
            throw throwable;
        } finally {
            try {
                save(joinPoint, logAnnotation, System.currentTimeMillis() - start, success, errorMsg);
            } catch (Exception e) {
                // 日志记录失败不能影响业务结果
                log.warn("操作日志写入失败：{}", e.getMessage());
            }
        }
    }

    private void save(ProceedingJoinPoint joinPoint, Log logAnnotation,
                      long cost, boolean success, String errorMsg) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        HttpServletRequest request = WebUtils.getRequest();

        OperationLog entity = new OperationLog();
        entity.setModule(logAnnotation.module());
        entity.setOperation(logAnnotation.operation());
        entity.setMethod(signature.getDeclaringTypeName() + "#" + signature.getName());
        if (request != null) {
            entity.setRequestUri(request.getRequestURI());
            entity.setRequestMethod(request.getMethod());
        }
        entity.setIp(WebUtils.getClientIp());
        entity.setCostTime(cost);
        entity.setStatus(success ? 1 : 0);
        entity.setErrorMsg(truncate(errorMsg, MAX_PARAM_LENGTH));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser) {
            entity.setUserId(loginUser.getUserId());
            entity.setUserName(loginUser.getNickname() == null
                    ? loginUser.getUsername() : loginUser.getNickname());
        }

        if (logAnnotation.saveParam()) {
            entity.setRequestParam(truncate(buildParam(joinPoint), MAX_PARAM_LENGTH));
        }
        operationLogMapper.insert(entity);
    }

    /**
     * 只序列化可读的普通参数：跳过文件、请求响应对象与绑定结果
     */
    private String buildParam(ProceedingJoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0) {
            return null;
        }
        List<Object> readable = new ArrayList<>();
        for (Object arg : args) {
            if (arg == null) {
                continue;
            }
            if (arg instanceof MultipartFile || arg instanceof ServletRequest
                    || arg instanceof ServletResponse || arg instanceof byte[]) {
                continue;
            }
            readable.add(arg);
        }
        if (readable.isEmpty()) {
            return null;
        }
        try {
            String json = MAPPER.writeValueAsString(readable);
            return SENSITIVE.matcher(json).replaceAll("$1\"***\"");
        } catch (Exception e) {
            return readable.toString();
        }
    }

    private String truncate(String value, int max) {
        if (value == null) {
            return null;
        }
        return value.length() <= max ? value : value.substring(0, max) + "...";
    }
}
