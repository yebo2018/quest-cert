CREATE TABLE `sys_operation_log` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id`     BIGINT       DEFAULT NULL COMMENT '操作用户ID',
    `username`    VARCHAR(50)  DEFAULT NULL COMMENT '操作用户名',
    `operation`   VARCHAR(200) DEFAULT NULL COMMENT '操作描述',
    `method`      VARCHAR(200) DEFAULT NULL COMMENT '请求方法',
    `params`      TEXT         DEFAULT NULL COMMENT '请求参数',
    `ip`          VARCHAR(50)  DEFAULT NULL COMMENT '请求IP',
    `status`      TINYINT      DEFAULT 1 COMMENT '操作状态：1-成功 0-失败',
    `error_msg`   TEXT         DEFAULT NULL COMMENT '错误信息',
    `duration`    BIGINT       DEFAULT NULL COMMENT '执行时长（毫秒）',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='操作日志表';
