package com.questcert.modules.paper.vo;

import com.questcert.modules.question.vo.QuestionVO;
import lombok.Data;

import java.util.List;

@Data
public class PaperDetailVO {
    private Long id;
    private String title;
    private Integer totalScore;
    private Integer passScore;
    private Integer questionCount;
    private Integer status;
    private List<PaperQuestionVO> questions;

    @Data
    public static class PaperQuestionVO {
        private Long id;
        private Long questionId;
        private Integer score;
        private Integer sort;
        private QuestionVO question;
    }
}
