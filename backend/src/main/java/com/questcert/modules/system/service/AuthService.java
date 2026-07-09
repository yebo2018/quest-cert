package com.questcert.modules.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.questcert.common.exception.BusinessException;
import com.questcert.common.result.ResultCode;
import com.questcert.config.security.JwtUtils;
import com.questcert.config.security.SecurityUtils;
import com.questcert.modules.system.dto.AdminLoginDTO;
import com.questcert.modules.system.dto.ChangePasswordDTO;
import com.questcert.modules.system.dto.LoginDTO;
import com.questcert.modules.system.dto.RegisterDTO;
import com.questcert.modules.system.entity.SysUser;
import com.questcert.modules.system.entity.SysUserRole;
import com.questcert.modules.system.mapper.SysAdminSecretMapper;
import com.questcert.modules.system.mapper.SysRoleMapper;
import com.questcert.modules.system.mapper.SysUserMapper;
import com.questcert.modules.system.mapper.SysUserRoleMapper;
import com.questcert.modules.system.vo.LoginVO;
import com.questcert.modules.system.vo.UserInfoVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysAdminSecretMapper adminSecretMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    private static final int MAX_FAIL_COUNT = 5;
    private static final int LOCK_MINUTES = 30;

    /**
     * 普通用户登录（学生/教师/财务）
     */
    public LoginVO login(LoginDTO dto) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, dto.getUsername()));

        // 统一返回模糊错误，防止枚举用户名
        if (user == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户名或密码错误");
        }

        // 检查锁定状态
        checkAccountLock(user);

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            handleLoginFailure(user);
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户名或密码错误");
        }

        if (user.getStatus() == 0) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号已被禁用");
        }

        List<String> roles = roleMapper.selectRoleCodesByUserId(user.getId());

        // 普通登录入口不允许超级管理员登录
        if (roles.contains("SUPER_ADMIN")) {
            throw new BusinessException(ResultCode.FORBIDDEN, "请使用管理员专属入口登录");
        }

        // 登录成功，重置失败计数
        resetLoginFailure(user);

        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), roles);
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setExpiresIn(jwtUtils.getExpiration());
        vo.setUserInfo(buildUserInfoVO(user, roles));
        return vo;
    }

    /**
     * 管理员独立登录入口（需要密钥验证）
     */
    public LoginVO adminLogin(AdminLoginDTO dto) {
        // 验证管理员密钥（BCrypt 哈希比对，密钥在库中以哈希存储，不再明文）
        if (!verifyAdminSecret(dto.getSecretKey())) {
            log.warn("管理员登录密钥验证失败: username={}", dto.getUsername());
            throw new BusinessException(ResultCode.FORBIDDEN, "密钥验证失败");
        }

        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, dto.getUsername()));

        if (user == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户名或密码错误");
        }

        checkAccountLock(user);

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            handleLoginFailure(user);
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户名或密码错误");
        }

        if (user.getStatus() == 0) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号已被禁用");
        }

        List<String> roles = roleMapper.selectRoleCodesByUserId(user.getId());
        if (!roles.contains("SUPER_ADMIN")) {
            throw new BusinessException(ResultCode.FORBIDDEN, "非管理员账号无法使用此入口");
        }

        resetLoginFailure(user);

        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), roles);
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setExpiresIn(jwtUtils.getExpiration());
        vo.setUserInfo(buildUserInfoVO(user, roles));
        return vo;
    }

    /**
     * 学生自主注册
     */
    @Transactional
    public void register(RegisterDTO dto) {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户名已存在");
        }

        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setStatus(1);
        user.setLoginFailCount(0);
        userMapper.insert(user);

        // 默认分配 STUDENT 角色
        SysUserRole userRole = new SysUserRole();
        userRole.setUserId(user.getId());
        userRole.setRoleId(4L); // STUDENT
        userRoleMapper.insert(userRole);
    }

    public UserInfoVO getCurrentUser() {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) throw new BusinessException(ResultCode.UNAUTHORIZED);

        SysUser user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException(ResultCode.UNAUTHORIZED);
        if (user.getStatus() == 0) throw new BusinessException(ResultCode.FORBIDDEN, "账号已被禁用");

        List<String> roles = roleMapper.selectRoleCodesByUserId(userId);
        return buildUserInfoVO(user, roles);
    }

    public void changePassword(ChangePasswordDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        SysUser user = userMapper.selectById(userId);
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "原密码错误");
        }
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userMapper.updateById(user);
    }

    public LoginVO refreshToken() {
        Long userId = SecurityUtils.getCurrentUserId();
        SysUser user = userMapper.selectById(userId);
        if (user == null || user.getStatus() == 0) throw new BusinessException(ResultCode.UNAUTHORIZED);
        List<String> roles = roleMapper.selectRoleCodesByUserId(userId);
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), roles);
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setExpiresIn(jwtUtils.getExpiration());
        vo.setUserInfo(buildUserInfoVO(user, roles));
        return vo;
    }

    // === 安全工具方法 ===

    /**
     * BCrypt 哈希比对管理员密钥。密钥在库中以 BCrypt 哈希存储（见迁移 V23），
     * 兼容历史明文兜底。
     */
    private boolean verifyAdminSecret(String rawSecret) {
        if (rawSecret == null || rawSecret.isBlank()) {
            return false;
        }
        List<String> hashes = adminSecretMapper.selectActiveSecretHashes();
        for (String stored : hashes) {
            if (stored == null) continue;
            if (stored.startsWith("$2a$") || stored.startsWith("$2b$") || stored.startsWith("$2y$")) {
                if (passwordEncoder.matches(rawSecret, stored)) {
                    return true;
                }
            } else if (stored.equals(rawSecret)) {
                return true; // 历史明文兜底（V23 后不应出现）
            }
        }
        return false;
    }

    private void checkAccountLock(SysUser user) {
        if (user.getLockUntil() != null && user.getLockUntil().isAfter(LocalDateTime.now())) {
            throw new BusinessException(ResultCode.FORBIDDEN,
                    "账号已锁定，请" + LOCK_MINUTES + "分钟后再试");
        }
    }

    private void handleLoginFailure(SysUser user) {
        int failCount = (user.getLoginFailCount() != null ? user.getLoginFailCount() : 0) + 1;
        user.setLoginFailCount(failCount);
        if (failCount >= MAX_FAIL_COUNT) {
            user.setLockUntil(LocalDateTime.now().plusMinutes(LOCK_MINUTES));
            log.warn("账号已锁定: userId={}, username={}", user.getId(), user.getUsername());
        }
        userMapper.updateById(user);
    }

    private void resetLoginFailure(SysUser user) {
        if (user.getLoginFailCount() != null && user.getLoginFailCount() > 0) {
            user.setLoginFailCount(0);
            user.setLockUntil(null);
            userMapper.updateById(user);
        }
    }

    private UserInfoVO buildUserInfoVO(SysUser user, List<String> roles) {
        UserInfoVO vo = new UserInfoVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setPhone(user.getPhone());
        vo.setAvatar(user.getAvatar());
        vo.setRoles(roles);
        return vo;
    }
}
