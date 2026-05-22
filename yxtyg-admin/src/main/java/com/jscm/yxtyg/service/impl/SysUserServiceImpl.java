package com.jscm.yxtyg.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jscm.yxtyg.dto.LoginDTO;
import com.jscm.yxtyg.dto.SysUserQueryDTO;
import com.jscm.yxtyg.dto.SysUserSaveDTO;
import com.jscm.yxtyg.dto.SysUserUpdateDTO;
import com.jscm.yxtyg.entity.SysUser;
import com.jscm.yxtyg.mapper.SysUserMapper;
import com.jscm.yxtyg.service.SysUserService;
import com.jscm.yxtyg.util.RedisUtil;
import com.jscm.yxtyg.vo.LoginVO;
import com.jscm.yxtyg.vo.SysUserVO;
import com.jscm.yxtyg.vo.UserInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 系统用户服务实现类
 */
@Slf4j
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private static final String TOKEN_PREFIX = "yxtyg:token:";
    private static final long TOKEN_EXPIRE_HOURS = 2;
    private static final String DEFAULT_PASSWORD = "123456";

    @Resource
    private RedisUtil redisUtil;

    @Override
    public LoginVO login(LoginDTO dto) {
        log.info("用户登录：username={}", dto.getUsername());

        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, dto.getUsername())
                .eq(SysUser::getDeleted, 0);

        SysUser user = this.getOne(wrapper);
        if (user == null) {
            log.warn("登录失败，用户不存在：username={}", dto.getUsername());
            throw new RuntimeException("用户名或密码错误");
        }

        if (user.getStatus() != 1) {
            log.warn("登录失败，用户已禁用：username={}", dto.getUsername());
            throw new RuntimeException("用户已被禁用");
        }

        String inputPassword = DigestUtil.md5Hex(dto.getPassword());
        if (!inputPassword.equals(user.getPassword())) {
            log.warn("登录失败，密码错误：username={}", dto.getUsername());
            throw new RuntimeException("用户名或密码错误");
        }

        String token = UUID.randomUUID().toString().replace("-", "");
        String redisKey = TOKEN_PREFIX + token;
        UserInfoVO userInfo = new UserInfoVO();
        BeanUtils.copyProperties(user, userInfo);
        redisUtil.set(redisKey, JSON.toJSONString(userInfo), TOKEN_EXPIRE_HOURS, TimeUnit.HOURS);

        log.info("登录成功：username={}, token={}", dto.getUsername(), token);

        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setRealName(user.getRealName());
        loginVO.setRole(user.getRole());
        return loginVO;
    }

    @Override
    public UserInfoVO getUserInfo(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        String redisKey = TOKEN_PREFIX + token;
        Object value = redisUtil.get(redisKey);
        if (value == null) {
            return null;
        }
        String json = value.toString();
        return JSON.parseObject(json, UserInfoVO.class);
    }

    @Override
    public void logout(String token) {
        if (token == null || token.isEmpty()) {
            return;
        }
        String redisKey = TOKEN_PREFIX + token;
        redisUtil.delete(redisKey);
        log.info("用户登出，token={}", token);
    }

    @Override
    public IPage<SysUserVO> queryPage(SysUserQueryDTO dto) {
        log.info("查询用户列表，page={}, size={}, keyword={}, role={}",
                dto.getPage(), dto.getSize(), dto.getKeyword(), dto.getRole());

        Page<SysUser> page = new Page<>(dto.getPage(), dto.getSize());
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getDeleted, 0);

        if (dto.getRole() != null && !dto.getRole().isEmpty()) {
            wrapper.eq(SysUser::getRole, dto.getRole());
        }

        if (dto.getKeyword() != null && !dto.getKeyword().isEmpty()) {
            wrapper.and(w -> w.like(SysUser::getUsername, dto.getKeyword())
                    .or()
                    .like(SysUser::getRealName, dto.getKeyword()));
        }

        wrapper.orderByDesc(SysUser::getCreateTime);
        IPage<SysUser> entityPage = this.page(page, wrapper);

        List<SysUserVO> voList = new ArrayList<>();
        for (SysUser entity : entityPage.getRecords()) {
            voList.add(entityToVO(entity));
        }

        IPage<SysUserVO> resultPage = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
        resultPage.setRecords(voList);
        resultPage.setPages(entityPage.getPages());

        log.info("查询用户列表完成，共{}条记录", resultPage.getTotal());
        return resultPage;
    }

    @Override
    public void saveUser(SysUserSaveDTO dto) {
        log.info("新增用户：username={}", dto.getUsername());

        long count = this.count(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername())
                .eq(SysUser::getDeleted, 0));
        if (count > 0) {
            throw new RuntimeException("用户名已存在");
        }

        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(DigestUtil.md5Hex(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setRole(dto.getRole());
        user.setStatus(1);
        user.setDeleted(0);

        this.save(user);
        log.info("新增用户成功：id={}", user.getId());
    }

    @Override
    public void updateUser(Long id, SysUserUpdateDTO dto) {
        log.info("编辑用户：id={}", id);

        SysUser user = this.getById(id);
        if (user == null || user.getDeleted() == 1) {
            throw new RuntimeException("用户不存在");
        }

        user.setRealName(dto.getRealName());
        user.setRole(dto.getRole());
        user.setStatus(dto.getStatus());

        this.updateById(user);
        log.info("编辑用户成功：id={}", id);
    }

    @Override
    public void deleteUser(Long id) {
        log.info("删除用户：id={}", id);

        SysUser user = this.getById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        this.removeById(id);
        log.info("删除用户成功：id={}", id);
    }

    @Override
    public void resetPassword(Long id) {
        log.info("重置密码：id={}", id);

        SysUser user = this.getById(id);
        if (user == null || user.getDeleted() == 1) {
            throw new RuntimeException("用户不存在");
        }

        user.setPassword(DigestUtil.md5Hex(DEFAULT_PASSWORD));
        this.updateById(user);
        log.info("重置密码成功：id={}", id);
    }

    private SysUserVO entityToVO(SysUser entity) {
        SysUserVO vo = new SysUserVO();
        BeanUtils.copyProperties(entity, vo);
        vo.setRoleText(convertRoleToText(entity.getRole()));
        vo.setStatusText(entity.getStatus() != null && entity.getStatus() == 1 ? "启用" : "禁用");
        return vo;
    }

    private String convertRoleToText(String role) {
        if ("PRODUCT_MANAGER".equals(role)) {
            return "产品经理";
        }
        if ("DEVELOPER_ADMIN".equals(role)) {
            return "开发管理员";
        }
        if ("SYSTEM_ADMIN".equals(role)) {
            return "系统管理员";
        }
        return role;
    }
}
