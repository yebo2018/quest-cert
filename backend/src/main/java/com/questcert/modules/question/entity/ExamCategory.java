package com.questcert.modules.question.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.questcert.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("exam_category")
public class ExamCategory extends BaseEntity {
    private String name;
    private Long parentId;
    private Integer sort;
    private Integer status;
}
