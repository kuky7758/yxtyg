package com.jscm.yxtyg.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * 工作量核定需求新增请求DTO
 */
@Data
public class WorkloadRequirementDTO {

    @NotBlank(message = "需求名称不能为空")
    private String requirementName;

    @NotBlank(message = "需求描述不能为空")
    private String requirementDesc;

    @NotBlank(message = "产品经理不能为空")
    private String productManager;

    @NotBlank(message = "归属系统不能为空")
    private String systemName;

    @DecimalMin(value = "0.01", message = "初核工作量必须大于0")
    private BigDecimal estimatedWorkload;

    @DecimalMin(value = "0.00", message = "初核金额不能为负数")
    private BigDecimal estimatedAmount;
}
