package com.questcert.modules.question.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("exam_question_option")
public class ExamQuestionOption implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long questionId;
    private String optionLabel;
    private String optionContent;
    private Integer sort;
}
