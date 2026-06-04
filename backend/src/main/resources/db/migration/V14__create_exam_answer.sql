CREATE TABLE `exam_answer` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT,
    `record_id`   BIGINT       NOT NULL COMMENT '考试记录ID',
    `question_id` BIGINT       NOT NULL COMMENT '题目ID',
    `answer`      TEXT         DEFAULT NULL COMMENT '考生答案',
    `is_correct`  TINYINT      DEFAULT NULL COMMENT '是否正确：1-正确 0-错误 NULL-待评',
    `score`       INT          DEFAULT 0 COMMENT '得分',
    PRIMARY KEY (`id`),
    KEY `idx_record_id` (`record_id`),
    UNIQUE KEY `uk_record_question` (`record_id`, `question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='答题记录表';
