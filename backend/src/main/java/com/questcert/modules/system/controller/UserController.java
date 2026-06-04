package com.questcert.modules.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questcert.common.result.Result;
import com.questcert.config.security.RequireRole;
import com.questcert.modules.system.dto.CreateUserDTO;
import com.questcert.modules.system.dto.UpdateUserDTO;
import com.questcert.modules.system.dto.UserQueryDTO;
import com.questcert.modules.system.service.UserService;
import com.questcert.modules.system.vo.UserPageVO;
import jakarta.validation.Valid;
import com.questcert.config.security.OperationLog;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    @RequireRole("SUPER_ADMIN")
    public Result<Page<UserPageVO>> list(UserQueryDTO dto) {
        return Result.success(userService.pageUsers(dto));
    }

    @PostMapping
    @RequireRole("SUPER_ADMIN")
    @OperationLog("创建用户")
    public Result<Void> create(@Valid @RequestBody CreateUserDTO dto) {
        userService.createUser(dto);
        return Result.success();
    }

    @PutMapping("/{id}")
    @RequireRole("SUPER_ADMIN")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody UpdateUserDTO dto) {
        userService.updateUser(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequireRole("SUPER_ADMIN")
    @OperationLog("删除用户")
    public Result<Void> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    @RequireRole("SUPER_ADMIN")
    public Result<Void> toggleStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        userService.toggleStatus(id, body.get("status"));
        return Result.success();
    }

    @PutMapping("/{id}/password")
    @RequireRole("SUPER_ADMIN")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> body) {
        userService.resetPassword(id, body.get("password"));
        return Result.success();
    }

    @PutMapping("/{id}/roles")
    @RequireRole("SUPER_ADMIN")
    public Result<Void> assignRoles(@PathVariable Long id, @RequestBody Map<String, List<Long>> body) {
        userService.assignRoles(id, body.get("roleIds"));
        return Result.success();
    }
}
