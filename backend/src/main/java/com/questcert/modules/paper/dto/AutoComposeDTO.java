package com.questcert.modules.paper.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class AutoComposeDTO {
    @NotBlank(message = "试卷标题不能为空")
    private String title;
    private Integer passScore = 60;
    private Long categoryId;

    @NotEmpty(message = "组卷规则不能为空")
    private List<ComposeRule> rules;

    @Data
    public static class ComposeRule {
        private Integer questionType;
        private Integer difficulty;
        private Integer count;
        private Integer scorePerQuestion;
    }
}
