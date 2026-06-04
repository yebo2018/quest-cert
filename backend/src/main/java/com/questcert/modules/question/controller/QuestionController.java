package com.questcert.modules.question.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questcert.common.result.Result;
import com.questcert.config.security.RequireRole;
import com.questcert.modules.question.dto.QuestionDTO;
import com.questcert.modules.question.dto.QuestionQueryDTO;
import com.questcert.modules.question.service.QuestionExcelService;
import com.questcert.modules.question.service.QuestionService;
import com.questcert.modules.question.vo.QuestionVO;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@RequestMapping("/question/questions")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;
    private final QuestionExcelService excelService;

    @GetMapping
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<Page<QuestionVO>> list(QuestionQueryDTO dto) {
        return Result.success(questionService.pageQuestions(dto));
    }

    @GetMapping("/{id}")
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<QuestionVO> detail(@PathVariable Long id) {
        return Result.success(questionService.getDetail(id));
    }

    @PostMapping
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<Void> create(@Valid @RequestBody QuestionDTO dto) {
        questionService.createQuestion(dto);
        return Result.success();
    }

    @PutMapping("/{id}")
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody QuestionDTO dto) {
        questionService.updateQuestion(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<Void> delete(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<Void> toggleStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        questionService.toggleStatus(id, body.get("status"));
        return Result.success();
    }

    @GetMapping("/template")
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public void downloadTemplate(HttpServletResponse response) throws IOException {
        byte[] data = excelService.generateTemplate();
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" +
                URLEncoder.encode("题目导入模板.xlsx", StandardCharsets.UTF_8));
        response.getOutputStream().write(data);
    }

    @PostMapping("/import")
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<Map<String, Object>> importQuestions(@RequestParam("file") MultipartFile file) throws IOException {
        return Result.success(excelService.importQuestions(file));
    }

    @GetMapping("/export")
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public void exportQuestions(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer questionType,
            @RequestParam(required = false) Integer difficulty,
            HttpServletResponse response) throws IOException {
        byte[] data = excelService.exportQuestions(categoryId, questionType, difficulty);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" +
                URLEncoder.encode("题目导出.xlsx", StandardCharsets.UTF_8));
        response.getOutputStream().write(data);
    }
}
