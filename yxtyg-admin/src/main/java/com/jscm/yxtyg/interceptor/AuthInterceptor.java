package com.jscm.yxtyg.interceptor;

import com.alibaba.fastjson2.JSON;
import com.jscm.yxtyg.common.Result;
import com.jscm.yxtyg.service.SysUserService;
import com.jscm.yxtyg.vo.UserInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;

/**
 * 登录认证拦截器
 */
@Slf4j
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Resource
    private SysUserService sysUserService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();

        // 登录接口放行
        if (uri.equals("/api/auth/login")) {
            return true;
        }

        String token = request.getHeader("X-Token");
        if (token == null || token.isEmpty()) {
            log.warn("请求未携带token，uri={}", uri);
            writeUnauthorized(response);
            return false;
        }

        UserInfoVO userInfo = sysUserService.getUserInfo(token);
        if (userInfo == null) {
            log.warn("token无效或已过期，uri={}", uri);
            writeUnauthorized(response);
            return false;
        }

        // 将用户信息存入request属性，供后续使用
        request.setAttribute("currentUser", userInfo);
        return true;
    }

    private void writeUnauthorized(HttpServletResponse response) throws Exception {
        response.setStatus(401);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(JSON.toJSONString(Result.error(401, "未登录或登录已过期")));
    }
}
