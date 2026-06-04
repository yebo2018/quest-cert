package com.questcert.modules.exam.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ExamRecordVO {
    private Long id;
    private Long examId;
    private String examTitle;
    private Integer objectiveScore;
    private Integer subjectiveScore;
    private Integer totalScore;
    private Integer paperTotalScore;
    private Integer status;
    private LocalDateTime startTime;
    private LocalDateTime submitTime;
    private List<AnswerDetailVO> answers;

    @Data
    public static class AnswerDetailVO {
        private Long questionId;
        private String content;
        private Integer questionType;
        private String studentAnswer;
        private String correctAnswer;
        private Integer isCorrect;
        private Integer score;
        private Integer maxScore;
        private List<OptionVO> options;
    }

    @Data
    public static class OptionVO {
        private String optionLabel;
        private String optionContent;
    }
}
