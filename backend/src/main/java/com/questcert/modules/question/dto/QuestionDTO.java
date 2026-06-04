package com.questcert.modules.question.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class QuestionDTO {
    @NotNull(message = "分类不能为空")
    private Long categoryId;

    @NotNull(message = "题型不能为空")
    private Integer questionType;

    @NotNull(message = "难度不能为空")
    private Integer difficulty;

    @NotBlank(message = "题干不能为空")
    private String content;

    @NotBlank(message = "答案不能为空")
    private String answer;

    private String analysis;
    private List<OptionDTO> options;

    @Data
    public static class OptionDTO {
        private String optionLabel;
        private String optionContent;
    }
}
