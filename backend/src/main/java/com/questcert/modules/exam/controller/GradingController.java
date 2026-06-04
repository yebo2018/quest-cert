package com.questcert.modules.exam.controller;

import com.questcert.common.result.Result;
import com.questcert.config.security.RequireRole;
import com.questcert.modules.exam.service.GradingService;
import com.questcert.modules.exam.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/exam/grading")
@RequiredArgsConstructor
public class GradingController {

    private final GradingService gradingService;

    @GetMapping("/records")
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<List<GradingService.GradingRecordItem>> pendingRecords(@RequestParam Long examId) {
        return Result.success(gradingService.getPendingRecords(examId));
    }

    @PostMapping("/records/{recordId}/grade")
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<Void> grade(@PathVariable Long recordId, @RequestBody List<GradingService.GradeItem> grades) {
        gradingService.gradeRecord(recordId, grades);
        return Result.success();
    }
}
