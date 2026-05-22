package com.jscm.yxtyg.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 工作量核定需求列表返回VO
 */
@Data
public class WorkloadRequirementVO {

    private Long id;

    private String requirementName;

    private String productManager;

    private String systemName;

    private BigDecimal estimatedWorkload;

    private BigDecimal estimatedAmount;

    private String statusText;

    private LocalDateTime createTime;
}
