package com.questcert.modules.paper.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PaperVO {
    private Long id;
    private String title;
    private Integer totalScore;
    private Integer passScore;
    private Integer questionCount;
    private Integer status;
    private LocalDateTime createTime;
}
