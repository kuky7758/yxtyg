package com.jscm.yxtyg.vo;

import lombok.Data;

/**
 * 登录响应VO
 */
@Data
public class LoginVO {

    private String token;

    private String realName;

    private String role;
}
