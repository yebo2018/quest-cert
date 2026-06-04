-- 用户表增加登录安全字段
ALTER TABLE `sys_user`
  ADD COLUMN `login_fail_count` INT NOT NULL DEFAULT 0 COMMENT '连续登录失败次数' AFTER `status`,
  ADD COLUMN `lock_until` DATETIME DEFAULT NULL COMMENT '锁定截止时间' AFTER `login_fail_count`;

-- 管理员登录密钥表（超级管理员独立入口需要额外密钥验证）
CREATE TABLE `sys_admin_secret` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT,
    `secret_key`  VARCHAR(64) NOT NULL COMMENT '管理员登录密钥',
    `status`      TINYINT     NOT NULL DEFAULT 1,
    `create_time` DATETIME    DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='管理员登录密钥';

-- 初始密钥（生产环境需修改）
INSERT INTO `sys_admin_secret` (`secret_key`, `status`) VALUES ('QC-ADMIN-2026-SECRET', 1);

-- 支付安全：订单增加签名字段防篡改
ALTER TABLE `pay_order`
  ADD COLUMN `sign` VARCHAR(64) DEFAULT NULL COMMENT '订单签名' AFTER `remark`,
  ADD COLUMN `pay_channel` VARCHAR(20) DEFAULT NULL COMMENT '支付渠道' AFTER `sign`;
