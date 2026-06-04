package com.questcert.modules.system.controller;

import com.questcert.common.result.Result;
import com.questcert.modules.system.dto.AdminLoginDTO;
import com.questcert.modules.system.dto.ChangePasswordDTO;
import com.questcert.modules.system.dto.LoginDTO;
import com.questcert.modules.system.dto.RegisterDTO;
import com.questcert.modules.system.service.AuthService;
import com.questcert.modules.system.vo.LoginVO;
import com.questcert.modules.system.vo.UserInfoVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * 普通用户登录（学生/教师/财务）
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(authService.login(dto));
    }

    /**
     * 管理员独立登录入口（需额外密钥）
     */
    @PostMapping("/admin-login")
    public Result<LoginVO> adminLogin(@Valid @RequestBody AdminLoginDTO dto) {
        return Result.success(authService.adminLogin(dto));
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
