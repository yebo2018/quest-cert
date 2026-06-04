CREATE TABLE `exam_paper` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `title`        VARCHAR(200) NOT NULL COMMENT '试卷标题',
    `total_score`  INT          NOT NULL DEFAULT 0 COMMENT '总分',
    `pass_score`   INT          NOT NULL DEFAULT 60 COMMENT '及格分',
    `question_count` INT        NOT NULL DEFAULT 0 COMMENT '题目数量',
    `status`       TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0-草稿 1-已发布 2-已归档',
    `create_by`    BIGINT       DEFAULT NULL COMMENT '创建人ID',
    `create_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`      TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='试卷表';
