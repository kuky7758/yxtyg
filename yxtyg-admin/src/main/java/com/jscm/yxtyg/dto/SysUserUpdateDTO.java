package com.jscm.yxtyg.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

/**
 * 编辑用户请求DTO
 */
@Data
public class SysUserUpdateDTO {

    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    @NotBlank(message = "角色不能为空")
    @Pattern(regexp = "^(PRODUCT_MANAGER|DEVELOPER_ADMIN|SYSTEM_ADMIN)$", message = "角色不合法")
    private String role;

    @NotNull(message = "状态不能为空")
    private Integer status;
}
