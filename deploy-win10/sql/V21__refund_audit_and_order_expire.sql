-- 订单增加退款审核字段
ALTER TABLE `pay_order`
  ADD COLUMN `refund_status` TINYINT DEFAULT 0 COMMENT '退款状态：0-无 1-申请中 2-已通过 3-已拒绝' AFTER `pay_channel`,
  ADD COLUMN `refund_reason` VARCHAR(200) DEFAULT NULL COMMENT '退款原因' AFTER `refund_status`,
  ADD COLUMN `expire_time` DATETIME DEFAULT NULL COMMENT '订单过期时间' AFTER `refund_reason`;
