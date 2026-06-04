package com.questcert.modules.exam.controller;

import com.questcert.common.result.Result;
import com.questcert.config.security.RequireRole;
import com.questcert.modules.exam.service.StudentExamService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/exam/my")
@RequiredArgsConstructor
public class StudentExamController {

    private final StudentExamService studentExamService;

    @GetMapping("/records")
    @RequireRole({"SUPER_ADMIN", "TEACHER", "STUDENT"})
    public Result<List<StudentExamService.MyRecordItem>> myRecords() {
        return Result.success(studentExamService.getMyRecords());
    }

    @GetMapping("/wrong-questions")
    @RequireRole({"SUPER_ADMIN", "TEACHER", "STUDENT"})
    public Result<List<StudentExamService.WrongQuestionItem>> wrongQuestions() {
        return Result.success(studentExamService.getWrongQuestions());
    }
}
