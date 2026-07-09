package com.questcert.config.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.questcert.modules.system.entity.SysOperationLog;
import com.questcert.modules.system.mapper.SysOperationLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final ObjectMapper objectMapper;
    private final SysOperationLogMapper operationLogMapper;

    @Around("@annotation(operationLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperationLog operationLog) throws Throwable {
        long startTime = System.currentTimeMillis();
        SysOperationLog logEntity = new SysOperationLog();
        logEntity.setOperation(operationLog.value());
        logEntity.setMethod(joinPoint.getSignature().toShortString());
        logEntity.setUserId(SecurityUtils.getCurrentUserId());
        logEntity.setUsername(SecurityUtils.getCurrentUsername());
        logEntity.setCreateTime(LocalDateTime.now());

        try {
            // 获取 IP
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                logEntity.setIp(getClientIp(request));
            }
            // 参数（限制长度）；对含密钥的参数脱敏，避免明文落库
            try {
                Object[] args = joinPoint.getArgs();
                Object[] safeArgs = new Object[args.length];
                for (int i = 0; i < args.length; i++) {
                    Object a = args[i];
                    if (a instanceof com.questcert.modules.payment.entity.PayConfig pc) {
                        safeArgs[i] = pc.maskedForLog();
                    } else {
                        safeArgs[i] = a;
                    }
                }
                String params = objectMapper.writeValueAsString(safeArgs);
                logEntity.setParams(params.length() > 2000 ? params.substring(0, 2000) : params);
            } catch (Exception ignored) {}

            Object result = joinPoint.proceed();
            logEntity.setStatus(1); // 成功
            logEntity.setDuration(System.currentTimeMillis() - startTime);
            operationLogMapper.insert(logEntity);
            return result;
        } catch (Throwable e) {
            logEntity.setStatus(0); // 失败
            logEntity.setErrorMsg(e.getMessage() != null ? e.getMessage().substring(0, Math.min(e.getMessage().length(), 500)) : "");
            logEntity.setDuration(System.currentTimeMillis() - startTime);
            operationLogMapper.insert(logEntity);
            throw e;
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) ip = request.getHeader("X-Real-IP");
        if (ip == null || ip.isEmpty()) ip = request.getRemoteAddr();
        return ip.contains(",") ? ip.split(",")[0].trim() : ip;
    }
}
