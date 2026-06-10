CREATE TABLE `exam_question_option` (
    `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `question_id`    BIGINT       NOT NULL COMMENT '题目ID',
    `option_label`   VARCHAR(10)  NOT NULL COMMENT '选项标签：A/B/C/D/E/F',
    `option_content` VARCHAR(1000) NOT NULL COMMENT '选项内容',
    `sort`           INT          NOT NULL DEFAULT 0 COMMENT '排序',
    PRIMARY KEY (`id`),
    KEY `idx_question_id` (`question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='题目选项表';
