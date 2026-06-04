package com.questcert.modules.question.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class QuestionVO {
    private Long id;
    private Long categoryId;
    private String categoryName;
    private Integer questionType;
    private Integer difficulty;
    private String content;
    private String answer;
    private String analysis;
    private Integer status;
    private LocalDateTime createTime;
    private List<OptionVO> options;

    @Data
    public static class OptionVO {
        private Long id;
        private String optionLabel;
        private String optionContent;
    }
}
