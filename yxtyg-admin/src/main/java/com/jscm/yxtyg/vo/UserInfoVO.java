package com.jscm.yxtyg.vo;

import lombok.Data;

/**
 * 当前用户信息VO
 */
@Data
public class UserInfoVO {

    private Long id;

    private String username;

    private String realName;

    private String role;
}
