package com.jscm.yxtyg.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 提交最终工作量请求DTO
 */
@Data
public class WorkloadSubmitDTO {

    @NotNull(message = "最终工作量不能为空")
    @DecimalMin(value = "0.00", message = "最终工作量不能为负数")
    private BigDecimal finalWorkload;
}
