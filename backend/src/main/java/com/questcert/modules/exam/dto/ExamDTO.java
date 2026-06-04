package com.questcert.modules.exam.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ExamDTO {
    @NotBlank(message = "考试名称不能为空")
    private String title;
    @NotNull(message = "试卷不能为空")
    private Long paperId;
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;
    private Integer duration = 120;
    private Integer maxAttempts = 1;
    private java.math.BigDecimal price = java.math.BigDecimal.ZERO;
    private Integer enableAntiCheat = 0;
    private Integer maxSwitchCount = 5;
    private Integer shuffleQuestion = 0;
    private Integer shuffleOption = 0;}
