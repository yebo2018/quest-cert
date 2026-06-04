package com.questcert.modules.exam.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questcert.common.result.Result;
import com.questcert.config.security.OperationLog;
import com.questcert.config.security.RequireRole;
import com.questcert.modules.exam.entity.ExamClass;
import com.questcert.modules.exam.entity.ExamClassUser;
import com.questcert.modules.exam.service.ClassService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/exam/classes")
@RequiredArgsConstructor
public class ClassController {

    private final ClassService classService;

    @GetMapping
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<Page<ExamClass>> list(@RequestParam(defaultValue = "1") int page,
                                         @RequestParam(defaultValue = "10") int size,
                                         @RequestParam(required = false) String keyword) {
        return Result.success(classService.pageClasses(page, size, keyword));
    }

    @PostMapping
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    @OperationLog("创建班级")
    public Result<Void> create(@RequestBody Map<String, String> body) {
        classService.createClass(body.get("name"), body.get("description"));
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    @OperationLog("删除班级")
    public Result<Void> delete(@PathVariable Long id) {
        classService.deleteClass(id);
        return Result.success();
    }

    @GetMapping("/{classId}/users")
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<List<ExamClassUser>> getUsers(@PathVariable Long classId) {
        return Result.success(classService.getClassUsers(classId));
    }

    @PostMapping("/{classId}/users")
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    @OperationLog("添加班级学员")
    public Result<Void> addUsers(@PathVariable Long classId, @RequestBody Map<String, List<Long>> body) {
        classService.addUsers(classId, body.get("userIds"));
        return Result.success();
    }

    @DeleteMapping("/{classId}/users/{userId}")
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<Void> removeUser(@PathVariable Long classId, @PathVariable Long userId) {
        classService.removeUser(classId, userId);
        return Result.success();
    }
}
