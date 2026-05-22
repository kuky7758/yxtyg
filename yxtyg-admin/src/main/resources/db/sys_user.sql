CREATE TABLE IF NOT EXISTS sys_user (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username        VARCHAR(50) NOT NULL COMMENT '登录用户名',
    password        VARCHAR(64) NOT NULL COMMENT '密码（MD5加密）',
    real_name       VARCHAR(50) NOT NULL COMMENT '真实姓名',
    role            VARCHAR(20) NOT NULL COMMENT '角色：PRODUCT_MANAGER/DEVELOPER_ADMIN/SYSTEM_ADMIN',
    status          TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    deleted         TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    create_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 初始化数据（密码统一为 123456 的 MD5：e10adc3949ba59abbe56e057f20f883e）
INSERT INTO sys_user (username, password, real_name, role, status) VALUES
('zhangsan', 'e10adc3949ba59abbe56e057f20f883e', '张三', 'PRODUCT_MANAGER', 1),
('lisi', 'e10adc3949ba59abbe56e057f20f883e', '李四', 'PRODUCT_MANAGER', 1),
('admin', 'e10adc3949ba59abbe56e057f20f883e', '管理员', 'DEVELOPER_ADMIN', 1);
