package com.questcert.modules.exam.dto;

import lombok.Data;

@Data
public class SaveAnswerDTO {
    private Long questionId;
    private String answer;
}
