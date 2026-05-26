package com.projectmanager.common.aspect;

import com.alibaba.fastjson2.JSON;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.entity.sys.OperationLog;
import com.projectmanager.mapper.OperationLogMapper;
import com.projectmanager.security.UserDetailsServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class LogAspect {

    private final OperationLogMapper operationLogMapper;

    @Pointcut("@annotation(com.projectmanager.common.annotation.Log)")
    public void logPointcut() {
    }

    @Around("logPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = null;
        Throwable error = null;

        try {
            result = joinPoint.proceed();
            return result;
        } catch (Throwable e) {
            error = e;
            throw e;
        } finally {
            try {
                saveOperationLog(joinPoint, startTime, result, error);
            } catch (Exception e) {
                log.error("Failed to save operation log", e);
            }
        }
    }

    private void saveOperationLog(ProceedingJoinPoint joinPoint, long startTime, Object result, Throwable error) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Log logAnnotation = method.getAnnotation(Log.class);

        long elapsedTime = System.currentTimeMillis() - startTime;

        OperationLog operationLog = new OperationLog();
        operationLog.setModule(logAnnotation.value());
        operationLog.setOperationType(logAnnotation.value());
        operationLog.setMethod(method.getDeclaringClass().getName() + "." + method.getName());
        operationLog.setRequestParams(JSON.toJSONString(joinPoint.getArgs()));
        operationLog.setCostTime(elapsedTime);
        operationLog.setOperationTime(LocalDateTime.now());
        operationLog.setCreateTime(LocalDateTime.now());

        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof UserDetailsServiceImpl.LoginUser loginUser) {
                operationLog.setOperatorId(loginUser.getUser().getId());
                operationLog.setOperatorName(loginUser.getUser().getUsername());
            } else if (principal instanceof String username) {
                operationLog.setOperatorName(username);
            }
        } catch (Exception e) {
            operationLog.setOperatorName("unknown");
        }

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            operationLog.setIp(getClientIp(request));
            operationLog.setRequestUrl(request.getRequestURI());
            operationLog.setRequestMethod(request.getMethod());
        }

        if (error != null) {
            operationLog.setStatus(0);
            operationLog.setErrorMsg(error.getMessage());
        } else {
            operationLog.setStatus(1);
            operationLog.setResponseResult(JSON.toJSONString(result));
        }

        operationLogMapper.insert(operationLog);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.substring(0, ip.indexOf(","));
        }
        return ip;
    }
}
