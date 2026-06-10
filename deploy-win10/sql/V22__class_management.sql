-- 班级表
CREATE TABLE `exam_class` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT,
    `name`        VARCHAR(100) NOT NULL COMMENT '班级名称',
    `description` VARCHAR(500) DEFAULT NULL,
    `create_by`   BIGINT       DEFAULT NULL,
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='班级表';

-- 班级学员关联表
CREATE TABLE `exam_class_user` (
    `id`          BIGINT   NOT NULL AUTO_INCREMENT,
    `class_id`    BIGINT   NOT NULL,
    `user_id`     BIGINT   NOT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_class_user` (`class_id`, `user_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='班级学员关联表';

-- 考试表增加参考范围
ALTER TABLE `exam_exam`
  ADD COLUMN `target_type` TINYINT NOT NULL DEFAULT 0 COMMENT '参考范围：0-全员 1-指定班级 2-指定学员' AFTER `shuffle_option`,
  ADD COLUMN `target_ids` VARCHAR(1000) DEFAULT NULL COMMENT '目标ID列表（逗号分隔）' AFTER `target_type`;
