-- ============================================================
-- V24: 支付渠道配置（支持超级管理员在后台动态配置微信/支付宝）
--   原来配置写死在 application.yml，无法在后台修改。
--   改为存数据库，超管保存后由 WechatPayService/AlipayService 运行时重载。
--   读接口对 apiV3Key/privateKey 等敏感字段做脱敏返回。
-- ============================================================

CREATE TABLE `sys_pay_config` (
    `id`               BIGINT       NOT NULL AUTO_INCREMENT,
    `channel`          VARCHAR(20)  NOT NULL COMMENT '渠道: WECHAT / ALIPAY',
    `enabled`          TINYINT      NOT NULL DEFAULT 0 COMMENT '是否启用 1是 0否',

    -- 微信支付字段
    `wx_app_id`        VARCHAR(64)  DEFAULT NULL COMMENT '微信 AppID',
    `wx_mch_id`        VARCHAR(64)  DEFAULT NULL COMMENT '微信商户号',
    `wx_api_v3_key`    VARCHAR(128) DEFAULT NULL COMMENT '微信 APIv3 密钥',
    `wx_serial_number` VARCHAR(128) DEFAULT NULL COMMENT '商户证书序列号',
    `wx_private_key`   TEXT         DEFAULT NULL COMMENT '商户私钥内容(PEM)',

    -- 支付宝字段
    `ali_app_id`           VARCHAR(64) DEFAULT NULL COMMENT '支付宝 AppID',
    `ali_private_key`      TEXT        DEFAULT NULL COMMENT '应用私钥(PEM)',
    `ali_public_key`       TEXT        DEFAULT NULL COMMENT '支付宝公钥(PEM)',
    `ali_gateway`          VARCHAR(200) DEFAULT NULL COMMENT '支付宝网关地址',

    -- 通用回调/跳转
    `notify_url`       VARCHAR(300) DEFAULT NULL COMMENT '异步通知回调地址',
    `return_url`       VARCHAR(300) DEFAULT NULL COMMENT '同步跳转地址(支付宝)',

    `update_by`        VARCHAR(50)  DEFAULT NULL COMMENT '最后修改人',
    `update_time`      DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `create_time`      DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_channel` (`channel`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='支付渠道配置';

-- 初始化两行空配置（超管进后台填写并启用）
INSERT INTO `sys_pay_config` (`channel`, `enabled`)
SELECT 'WECHAT', 0
WHERE NOT EXISTS (SELECT 1 FROM `sys_pay_config` WHERE `channel` = 'WECHAT');

INSERT INTO `sys_pay_config` (`channel`, `enabled`, `ali_gateway`)
SELECT 'ALIPAY', 0, 'https://openapi.alipay.com/gateway.do'
WHERE NOT EXISTS (SELECT 1 FROM `sys_pay_config` WHERE `channel` = 'ALIPAY');
