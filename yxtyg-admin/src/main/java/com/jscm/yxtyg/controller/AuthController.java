package com.jscm.yxtyg.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jscm.yxtyg.common.Result;
import com.jscm.yxtyg.dto.LoginDTO;
import com.jscm.yxtyg.dto.SysUserQueryDTO;
import com.jscm.yxtyg.dto.SysUserSaveDTO;
import com.jscm.yxtyg.dto.SysUserUpdateDTO;
import com.jscm.yxtyg.service.SysUserService;
import com.jscm.yxtyg.vo.LoginVO;
import com.jscm.yxtyg.vo.SysUserVO;
import com.jscm.yxtyg.vo.UserInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private SysUserService sysUserService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        log.info("收到登录请求：username={}", dto.getUsername());
        LoginVO vo = sysUserService.login(dto);
        return Result.success("登录成功", vo);
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/info")
    public Result<UserInfoVO> info(HttpServletRequest request) {
        UserInfoVO userInfo = (UserInfoVO) request.getAttribute("currentUser");
        if (userInfo == null) {
            return Result.error(401, "未登录");
        }
        return Result.success(userInfo);
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String token = request.getHeader("X-Token");
        sysUserService.logout(token);
        return Result.success("登出成功", null);
    }

    /**
     * 分页查询用户列表
     */
    @GetMapping("/user/list")
    public Result<IPage<SysUserVO>> userList(SysUserQueryDTO dto) {
        log.info("收到查询用户列表请求，page={}, size={}", dto.getPage(), dto.getSize());
        IPage<SysUserVO> page = sysUserService.queryPage(dto);
        return Result.success(page);
    }

    /**
     * 新增用户
     */
    @PostMapping("/user")
    public Result<Void> saveUser(@Valid @RequestBody SysUserSaveDTO dto) {
        log.info("收到新增用户请求：username={}", dto.getUsername());
        sysUserService.saveUser(dto);
        return Result.success("新增成功", null);
    }

    /**
     * 编辑用户
     */
    @PutMapping("/user/{id}")
    public Result<Void> updateUser(@PathVariable Long id, @Valid @RequestBody SysUserUpdateDTO dto) {
        log.info("收到编辑用户请求：id={}", id);
        sysUserService.updateUser(id, dto);
        return Result.success("编辑成功", null);
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/user/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        log.info("收到删除用户请求：id={}", id);
        sysUserService.deleteUser(id);
        return Result.success("删除成功", null);
    }

    /**
     * 重置密码
     */
    @PostMapping("/user/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id) {
        log.info("收到重置密码请求：id={}", id);
        sysUserService.resetPassword(id);
        return Result.success("密码已重置为123456", null);
    }
}
