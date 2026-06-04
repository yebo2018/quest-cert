package com.questcert.modules.paper.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class PaperDTO {
    @NotBlank(message = "试卷标题不能为空")
    private String title;
    private Integer passScore = 60;

    @NotEmpty(message = "题目列表不能为空")
    private List<PaperQuestionItem> questions;

    @Data
    public static class PaperQuestionItem {
        private Long questionId;
        private Integer score;
        private Integer sort;
    }
}
