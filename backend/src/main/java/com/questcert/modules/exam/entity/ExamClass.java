package com.questcert.modules.exam.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.questcert.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("exam_class")
public class ExamClass extends BaseEntity {
    private String name;
    private String description;
    private Long createBy;
}
