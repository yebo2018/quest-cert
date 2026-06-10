CREATE TABLE `exam_record` (
    `id`            BIGINT   NOT NULL AUTO_INCREMENT,
    `exam_id`       BIGINT   NOT NULL COMMENT '考试ID',
    `user_id`       BIGINT   NOT NULL COMMENT '考生ID',
    `start_time`    DATETIME DEFAULT NULL COMMENT '开始答题时间',
    `submit_time`   DATETIME DEFAULT NULL COMMENT '交卷时间',
    `objective_score` INT    DEFAULT 0 COMMENT '客观题得分',
    `subjective_score` INT   DEFAULT 0 COMMENT '主观题得分',
    `total_score`   INT      DEFAULT 0 COMMENT '总分',
    `status`        TINYINT  NOT NULL DEFAULT 0 COMMENT '0-进行中 1-已交卷 2-已评分',
    `create_time`   DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_exam_user` (`exam_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='考试记录表';
