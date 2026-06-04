package com.questcert.modules.exam.controller;

import com.questcert.common.result.Result;
import com.questcert.config.security.RequireRole;
import com.questcert.modules.exam.dto.SaveAnswerDTO;
import com.questcert.modules.exam.service.ExamRecordService;
import com.questcert.modules.exam.vo.ExamRecordVO;
import com.questcert.modules.exam.vo.ExamTakeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/exam/records")
@RequiredArgsConstructor
public class ExamRecordController {

    private final ExamRecordService recordService;

    @PostMapping("/start")
    @RequireRole({"SUPER_ADMIN", "TEACHER", "STUDENT"})
    public Result<ExamTakeVO> start(@RequestParam Long examId) {
        return Result.success(recordService.startExam(examId));
    }

    @GetMapping("/{recordId}/take")
    @RequireRole({"SUPER_ADMIN", "TEACHER", "STUDENT"})
    public Result<ExamTakeVO> getTakeData(@PathVariable Long recordId) {
        return Result.success(recordService.getTakeData(recordId));
    }

    @PostMapping("/{recordId}/answers")
    @RequireRole({"SUPER_ADMIN", "TEACHER", "STUDENT"})
    public Result<Void> saveAnswer(@PathVariable Long recordId, @RequestBody SaveAnswerDTO dto) {
        recordService.saveAnswer(recordId, dto);
        return Result.success();
    }

    @PostMapping("/{recordId}/submit")
    @RequireRole({"SUPER_ADMIN", "TEACHER", "STUDENT"})
    public Result<Void> submit(@PathVariable Long recordId) {
        recordService.submitExam(recordId);
        return Result.success();
    }


    @PostMapping("/{recordId}/switch")
    @RequireRole({"SUPER_ADMIN", "TEACHER", "STUDENT"})
    public Result<java.util.Map<String, Object>> recordSwitch(@PathVariable Long recordId) {
        return Result.success(recordService.recordScreenSwitch(recordId));
    }

    @GetMapping("/{recordId}")
    @RequireRole({"SUPER_ADMIN", "TEACHER", "STUDENT"})
    public Result<ExamRecordVO> result(@PathVariable Long recordId) {
        return Result.success(recordService.getResult(recordId));
    }
}
