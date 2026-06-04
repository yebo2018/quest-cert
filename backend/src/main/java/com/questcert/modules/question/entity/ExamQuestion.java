package com.questcert.modules.question.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.questcert.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("exam_question")
public class ExamQuestion extends BaseEntity {
    private Long categoryId;
    private Integer questionType;
    private Integer difficulty;
    private String content;
    private String answer;
    private String analysis;
    private Integer status;
    private Long createBy;
}
