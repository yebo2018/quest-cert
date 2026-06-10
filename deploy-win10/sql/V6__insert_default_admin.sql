-- 插入默认超级管理员账号（密码: admin123456）
INSERT IGNORE INTO `sys_user` (`username`, `password`, `nickname`, `status`) VALUES
('admin', '$2b$10$f90GJGwS1ax7qoFEMZSIneA8jUmwJtHNfkDCnOyzkJDekOA6H4WY.', '超级管理员', 1);

-- 为 admin 分配 SUPER_ADMIN 角色
INSERT IGNORE INTO `sys_user_role` (`user_id`, `role_id`)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username = 'admin' AND r.role_code = 'SUPER_ADMIN';
