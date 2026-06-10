CREATE TABLE `exam_paper_question` (
    `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `paper_id`    BIGINT   NOT NULL COMMENT '试卷ID',
    `question_id` BIGINT   NOT NULL COMMENT '题目ID',
    `score`       INT      NOT NULL DEFAULT 0 COMMENT '该题分值',
    `sort`        INT      NOT NULL DEFAULT 0 COMMENT '排序',
    PRIMARY KEY (`id`),
    KEY `idx_paper_id` (`paper_id`),
    KEY `idx_question_id` (`question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='试卷题目关联表';
