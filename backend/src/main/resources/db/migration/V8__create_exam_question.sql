CREATE TABLE `exam_question` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `category_id`   BIGINT       NOT NULL COMMENT '分类ID',
    `question_type` TINYINT      NOT NULL COMMENT '题型：1-单选 2-多选 3-判断 4-填空 5-简答',
    `difficulty`    TINYINT      NOT NULL DEFAULT 1 COMMENT '难度：1-简单 2-中等 3-困难',
    `content`       TEXT         NOT NULL COMMENT '题干内容',
    `answer`        TEXT         NOT NULL COMMENT '正确答案',
    `analysis`      TEXT         DEFAULT NULL COMMENT '答案解析',
    `status`        TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    `create_by`     BIGINT       DEFAULT NULL COMMENT '创建人ID',
    `create_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_question_type` (`question_type`),
    KEY `idx_difficulty` (`difficulty`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='题目表';
