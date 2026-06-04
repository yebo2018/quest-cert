package com.questcert.modules.exam.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questcert.common.result.Result;
import com.questcert.config.security.RequireRole;
import com.questcert.modules.exam.dto.ExamDTO;
import com.questcert.modules.exam.service.ExamService;
import com.questcert.modules.exam.vo.ExamVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/exam/exams")
@RequiredArgsConstructor
public class ExamController {

    private final ExamService examService;

    @PostMapping
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<Void> create(@Valid @RequestBody ExamDTO dto) {
        examService.createExam(dto);
        return Result.success();
    }

    @GetMapping
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<Page<ExamVO>> list(@RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     @RequestParam(required = false) String keyword) {
        return Result.success(examService.pageExams(page, size, keyword));
    }

    @GetMapping("/available")
    @RequireRole({"SUPER_ADMIN", "TEACHER", "STUDENT"})
    public Result<List<ExamVO>> available() {
        return Result.success(examService.getAvailableExams());
    }

    @DeleteMapping("/{id}")
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<Void> delete(@PathVariable Long id) {
        examService.deleteExam(id);
        return Result.success();
    }
}
