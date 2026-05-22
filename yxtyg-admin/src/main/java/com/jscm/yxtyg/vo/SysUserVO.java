package com.jscm.yxtyg.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户列表返回VO
 */
@Data
public class SysUserVO {

    private Long id;

    private String username;

    private String realName;

    private String role;

    private String roleText;

    private Integer status;

    private String statusText;

    private LocalDateTime createTime;
}
