CREATE TABLE `sys_role` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `role_code`   VARCHAR(50)  NOT NULL COMMENT '角色编码',
    `role_name`   VARCHAR(100) NOT NULL COMMENT '角色名称',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '角色描述',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='系统角色表';

-- 初始角色数据
INSERT INTO `sys_role` (`role_code`, `role_name`, `description`) VALUES
('SUPER_ADMIN', '超级管理员', '负责系统整体配置、支付参数设置、权限管理、财务总览、退款审核、数据管理'),
('TEACHER',     '教师考官',   '负责题库维护、试卷组卷、发布考试、阅卷评分、成绩管理'),
('FINANCE',     '财务管理员', '负责订单管理、充值记录、流水对账、收费报表统计'),
('STUDENT',     '学生考生',   '注册登录、参加考试、查看成绩、在线充值、购买考试');
