package com.questcert.modules.question.dto;

import lombok.Data;

@Data
public class QuestionQueryDTO {
    private Integer page = 1;
    private Integer size = 10;
    private Long categoryId;
    private Integer questionType;
    private Integer difficulty;
    private Integer status;
    private String keyword;
}
