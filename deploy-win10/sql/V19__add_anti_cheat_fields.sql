ALTER TABLE `exam_exam`
  ADD COLUMN `enable_anti_cheat` TINYINT NOT NULL DEFAULT 0 COMMENT '启用防作弊' AFTER `price`,
  ADD COLUMN `max_switch_count` INT NOT NULL DEFAULT 5 COMMENT '最大切屏次数' AFTER `enable_anti_cheat`,
  ADD COLUMN `shuffle_question` TINYINT NOT NULL DEFAULT 0 COMMENT '题目乱序' AFTER `max_switch_count`,
  ADD COLUMN `shuffle_option` TINYINT NOT NULL DEFAULT 0 COMMENT '选项乱序' AFTER `shuffle_question`;

ALTER TABLE `exam_record`
  ADD COLUMN `switch_count` INT NOT NULL DEFAULT 0 COMMENT '切屏次数' AFTER `status`;
