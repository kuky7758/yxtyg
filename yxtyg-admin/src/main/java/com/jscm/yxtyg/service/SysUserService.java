package com.jscm.yxtyg.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.jscm.yxtyg.dto.LoginDTO;
import com.jscm.yxtyg.dto.SysUserQueryDTO;
import com.jscm.yxtyg.dto.SysUserSaveDTO;
import com.jscm.yxtyg.dto.SysUserUpdateDTO;
import com.jscm.yxtyg.entity.SysUser;
import com.jscm.yxtyg.vo.LoginVO;
import com.jscm.yxtyg.vo.SysUserVO;
import com.jscm.yxtyg.vo.UserInfoVO;

/**
 * 系统用户服务接口
 */
public interface SysUserService extends IService<SysUser> {

    /**
     * 用户登录
     * @param dto 登录信息
     * @return 登录成功返回token等信息
     */
    LoginVO login(LoginDTO dto);

    /**
     * 根据token获取用户信息
     * @param token 登录token
     * @return 用户信息，token无效返回null
     */
    UserInfoVO getUserInfo(String token);

    /**
     * 用户登出
     * @param token 登录token
     */
    void logout(String token);

    /**
     * 分页查询用户列表
     * @param dto 查询条件
     * @return 分页结果
     */
    IPage<SysUserVO> queryPage(SysUserQueryDTO dto);

    /**
     * 新增用户
     * @param dto 用户信息
     */
    void saveUser(SysUserSaveDTO dto);

    /**
     * 编辑用户
     * @param id 用户ID
     * @param dto 用户信息
     */
    void updateUser(Long id, SysUserUpdateDTO dto);

    /**
     * 删除用户（逻辑删除）
     * @param id 用户ID
     */
    void deleteUser(Long id);

    /**
     * 重置密码
     * @param id 用户ID
     */
    void resetPassword(Long id);
}
