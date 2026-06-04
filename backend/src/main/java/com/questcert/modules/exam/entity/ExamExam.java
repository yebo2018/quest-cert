package com.questcert.modules.exam.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.questcert.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("exam_exam")
public class ExamExam extends BaseEntity {
    private String title;
    private Long paperId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer duration;
    private Integer maxAttempts;
    private BigDecimal price;
    private Integer enableAntiCheat;
    private Integer maxSwitchCount;
    private Integer shuffleQuestion;
    private Integer shuffleOption;
    private Integer targetType;
    private String targetIds;
    private Integer status;
    private Long createBy;
}
