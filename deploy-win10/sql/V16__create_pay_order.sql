CREATE TABLE `pay_order` (
    `id`          BIGINT        NOT NULL AUTO_INCREMENT,
    `order_no`    VARCHAR(64)   NOT NULL COMMENT '订单号',
    `user_id`     BIGINT        NOT NULL COMMENT '用户ID',
    `order_type`  TINYINT       NOT NULL COMMENT '类型：1-充值 2-购买考试',
    `amount`      DECIMAL(10,2) NOT NULL COMMENT '金额',
    `exam_id`     BIGINT        DEFAULT NULL COMMENT '关联考试ID（购考时）',
    `status`      TINYINT       NOT NULL DEFAULT 1 COMMENT '0-待支付 1-已支付 2-已退款 3-已取消',
    `remark`      VARCHAR(200)  DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME      DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_exam_id` (`exam_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='支付订单表';
