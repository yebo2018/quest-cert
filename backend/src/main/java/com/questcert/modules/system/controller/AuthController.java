package com.questcert.modules.system.controller;

import com.questcert.common.exception.BusinessException;
import com.questcert.common.result.Result;
import com.questcert.common.result.ResultCode;
import com.questcert.config.security.CaptchaService;
import com.questcert.config.security.LoginGuardService;
import com.questcert.modules.system.dto.AdminLoginDTO;
import com.questcert.modules.system.dto.ChangePasswordDTO;
import com.questcert.modules.system.dto.LoginDTO;
import com.questcert.modules.system.dto.RegisterDTO;
import com.questcert.modules.system.service.AuthService;
import com.questcert.modules.system.vo.LoginVO;
import com.questcert.modules.system.vo.UserInfoVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final CaptchaService captchaService;
    private final LoginGuardService loginGuardService;

    /**
     * 获取图形验证码。前端在登录/注册界面被要求验证码时调用。
     */
    @GetMapping("/captcha")
    public Result<CaptchaService.CaptchaResult> captcha() {
        return Result.success(captchaService.generate());
    }

    /**
     * 普通用户登录（学生/教师/财务）
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto, HttpServletRequest request) {
        String ip = loginGuardService.clientIp(request);
        guardBeforeLogin(ip, dto.getCaptchaId(), dto.getCaptchaCode());
        try {
            LoginVO vo = authService.login(dto);
            loginGuardService.recordSuccess(ip);
            return Result.success(vo);
        } catch (RuntimeException e) {
            loginGuardService.recordFailure(ip);
            throw e;
        }
    }

    /**
     * 管理员独立登录入口（需额外密钥）
     */
    @PostMapping("/admin-login")
    public Result<LoginVO> adminLogin(@Valid @RequestBody AdminLoginDTO dto, HttpServletRequest request) {
        String ip = loginGuardService.clientIp(request);
        guardBeforeLogin(ip, dto.getCaptchaId(), dto.getCaptchaCode());
        try {
            LoginVO vo = authService.adminLogin(dto);
            loginGuardService.recordSuccess(ip);
            return Result.success(vo);
        } catch (RuntimeException e) {
            loginGuardService.recordFailure(ip);
            throw e;
        }
    }

    /**
     * 登录前防护校验：IP 封禁拦截 + 验证码校验（当该 IP 已触发验证码要求时）。
     */
    private void guardBeforeLogin(String ip, String captchaId, String captchaCode) {
        if (loginGuardService.isBlocked(ip)) {
            throw new BusinessException(ResultCode.FORBIDDEN,
                    "登录尝试过于频繁，请" + loginGuardService.blockRemainMinutes(ip) + "分钟后再试");
        }
        if (loginGuardService.captchaRequired(ip)) {
            if (!captchaService.verify(captchaId, captchaCode)) {
                loginGuardService.recordFailure(ip);
                throw new BusinessException(ResultCode.BAD_REQUEST, "验证码错误或已失效");
            }
        }
    }

    /**
     * 前端可先查询该 IP 是否需要验证码，用于决定是否展示验证码输入框。
     */
    @GetMapping("/captcha/required")
    public Result<Map<String, Boolean>> captchaRequired(HttpServletRequest request) {
        String ip = loginGuardService.clientIp(request);
        Map<String, Boolean> map = new HashMap<>();
        map.put("required", loginGuardService.captchaRequired(ip));
        return Result.success(map);
    }

    /**
     * 学生自主注册
     */
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        authService.register(dto);
        return Result.success();
    }

    @GetMapping("/me")
    public Result<UserInfoVO> me() {
        return Result.success(authService.getCurrentUser());
    }

    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordDTO dto) {
        authService.changePassword(dto);
        return Result.success();
    }

    @PostMapping("/refresh")
    public Result<LoginVO> refresh() {
        return Result.success(authService.refreshToken());
    }
}
