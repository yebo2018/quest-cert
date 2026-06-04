package com.questcert.modules.exam.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ExamTakeVO {
    private Long recordId;
    private String examTitle;
    private Integer duration;
    private LocalDateTime startTime;
    private LocalDateTime deadline;
    private List<QuestionItem> questions;
    private List<SavedAnswer> savedAnswers;

    @Data
    public static class QuestionItem {
        private Long questionId;
        private Integer questionType;
        private String content;
        private Integer score;
        private Integer sort;
        private List<OptionItem> options;
    }

    @Data
    public static class OptionItem {
        private String optionLabel;
        private String optionContent;
    }

    @Data
    public static class SavedAnswer {
        private Long questionId;
        private String answer;
    }
}
