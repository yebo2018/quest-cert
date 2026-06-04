package com.questcert.modules.exam.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ExamVO {
    private Long id;
    private String title;
    private Long paperId;
    private String paperTitle;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer duration;
    private Integer maxAttempts;
    private java.math.BigDecimal price;    private Integer status;
    private LocalDateTime createTime;
}
