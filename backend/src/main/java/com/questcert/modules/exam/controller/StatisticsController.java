package com.questcert.modules.exam.controller;

import com.questcert.common.result.Result;
import com.questcert.config.security.RequireRole;
import com.questcert.modules.exam.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/exam/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/{examId}")
    @RequireRole({"SUPER_ADMIN", "TEACHER"})
    public Result<StatisticsService.ExamStatisticsVO> getStatistics(@PathVariable Long examId) {
        return Result.success(statisticsService.getStatistics(examId));
    }
}
