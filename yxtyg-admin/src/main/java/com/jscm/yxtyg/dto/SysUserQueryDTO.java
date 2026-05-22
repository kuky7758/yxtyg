package com.jscm.yxtyg.dto;

import lombok.Data;

/**
 * 用户列表查询DTO
 */
@Data
public class SysUserQueryDTO {

    private Integer page = 1;

    private Integer size = 10;

    private String keyword;

    private String role;
}
