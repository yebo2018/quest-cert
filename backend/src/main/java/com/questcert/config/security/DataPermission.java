package com.questcert.config.security;

import com.questcert.common.exception.BusinessException;
import com.questcert.common.result.ResultCode;

import java.util.List;

/**
 * 数据权限校验工具 - 防止越权访问他人数据
 */
public final class DataPermission {

    private DataPermission() {}

    /**
     * 校验当前用户是否为数据所有者或管理员
     */
    public static void checkOwnerOrAdmin(Long dataOwnerId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        List<String> roles = SecurityUtils.getCurrentRoles();

        if (roles.contains("SUPER_ADMIN")) return; // 管理员无限制

        if (!currentUserId.equals(dataOwnerId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权访问该数据");
        }
    }

    /**
     * 校验当前用户是否为数据所有者
     */
    public static void checkOwner(Long dataOwnerId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (!currentUserId.equals(dataOwnerId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权操作该数据");
        }
    }

    /**
     * 校验是否拥有指定角色之一
     */
    public static void requireAnyRole(String... requiredRoles) {
        List<String> currentRoles = SecurityUtils.getCurrentRoles();
        for (String role : requiredRoles) {
            if (currentRoles.contains(role)) return;
        }
        throw new BusinessException(ResultCode.FORBIDDEN, "无权限访问");
    }
}
