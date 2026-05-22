package com.jscm.yxtyg.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 工作量核定需求实体类
 */
@Data
@TableName("requirement")
public class WorkloadRequirement implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 需求名称 */
    private String requirementName;

    /** 需求描述 */
    private String requirementDesc;

    /** 产品经理姓名 */
    private String productManager;

    /** 归属系统 */
    private String systemName;

    /** 初核工作量（人天） */
    private BigDecimal estimatedWorkload;

    /** 初核金额（元） */
    private BigDecimal estimatedAmount;

    /** 最终核定工作量（人天） */
    private BigDecimal finalWorkload;

    /** 核减工作量（人天） */
    private BigDecimal reducedWorkload;

    /** 状态：0-待填写，1-已填写，2-已核定 */
    private Integer status;

    /** 逻辑删除：0-未删除，1-已删除 */
    private Integer deleted;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
