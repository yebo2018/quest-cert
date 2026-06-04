ALTER TABLE `exam_exam` ADD COLUMN `price` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '考试价格，0为免费' AFTER `max_attempts`;
