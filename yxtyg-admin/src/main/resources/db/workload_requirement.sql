CREATE TABLE IF NOT EXISTS requirement (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    requirement_name VARCHAR(200) NOT NULL COMMENT '需求名称',
    requirement_desc TEXT NOT NULL COMMENT '需求描述',
    product_manager  VARCHAR(50) NOT NULL COMMENT '产品经理姓名',
    system_name      VARCHAR(100) NOT NULL COMMENT '归属系统',
    estimated_workload DECIMAL(10,2) NOT NULL COMMENT '初核工作量（人天）',
    estimated_amount   DECIMAL(12,2) NOT NULL COMMENT '初核金额（元）',
    final_workload     DECIMAL(10,2) NULL COMMENT '最终核定工作量（人天）',
    reduced_workload   DECIMAL(10,2) NULL COMMENT '核减工作量（人天）',
    status             TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-待填写，1-已填写，2-已核定',
    deleted            TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    create_time        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_status (status),
    INDEX idx_product_manager (product_manager),
    INDEX idx_system_name (system_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工作量核定需求表';
