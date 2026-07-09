-- ============================================================
-- V23: 安全加固 + 数据备份
-- 1) 登录审计日志表
-- 2) 数据库备份记录表
-- 3) 管理员密钥改为 BCrypt 哈希存储（消除明文）
-- ============================================================

-- 1) 登录审计日志（安全审计流水，只增不改）
CREATE TABLE `sys_login_log` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT,
    `username`    VARCHAR(50)  DEFAULT NULL COMMENT '尝试登录的用户名',
    `login_type`  VARCHAR(10)  DEFAULT NULL COMMENT '登录入口 USER/ADMIN',
    `success`     TINYINT      NOT NULL DEFAULT 0 COMMENT '1成功 0失败',
    `fail_reason` VARCHAR(100) DEFAULT NULL COMMENT '失败原因',
    `ip`          VARCHAR(64)  DEFAULT NULL COMMENT '客户端IP',
    `user_agent`  VARCHAR(500) DEFAULT NULL COMMENT 'User-Agent',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_username` (`username`),
    KEY `idx_ip` (`ip`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='登录审计日志';

-- 2) 数据库备份记录
CREATE TABLE `sys_backup_record` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT,
    `file_name`    VARCHAR(200) NOT NULL COMMENT '备份文件名',
    `file_path`    VARCHAR(500) NOT NULL COMMENT '备份文件绝对路径',
    `file_size`    BIGINT       DEFAULT 0 COMMENT '文件大小(字节)',
    `trigger_type` VARCHAR(10)  DEFAULT NULL COMMENT 'AUTO自动 MANUAL手动',
    `status`       TINYINT      NOT NULL DEFAULT 0 COMMENT '1成功 0失败',
    `error_msg`    VARCHAR(500) DEFAULT NULL COMMENT '失败信息',
    `operator`     VARCHAR(50)  DEFAULT NULL COMMENT '操作人',
    `create_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='数据库备份记录';

-- 3) 管理员密钥改为 BCrypt(strength=12) 哈希，消除明文暴露
--    原文为 QC-ADMIN-2026-SECRET，登录时由后端用 BCrypt matches 比对。
UPDATE `sys_admin_secret`
   SET `secret_key` = '$2a$12$Kvb8bf0V/.nkC9SzMiOOUervdP69Trl9XxTHeZYZobEtDrA9y3KEi'
 WHERE `secret_key` = 'QC-ADMIN-2026-SECRET';
