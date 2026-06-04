package com.questcert.modules.paper.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.questcert.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("exam_paper")
public class ExamPaper extends BaseEntity {
    private String title;
    private Integer totalScore;
    private Integer passScore;
    private Integer questionCount;
    private Integer status;
    private Long createBy;
}
