package com.fenglin.springboottest.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fenglin.springboottest.entity.SysUser;
import com.fenglin.springboottest.exception.BusinessException;
import com.fenglin.springboottest.mapper.SysUserMapper;
import com.fenglin.springboottest.service.SysUserService;
import com.fenglin.springboottest.util.PasswordUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户业务实现。
 */
@Service
public class SysUserServiceImpl implements SysUserService {

    private final SysUserMapper userMapper;

    public SysUserServiceImpl(SysUserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public SysUser getByUsername(String username) {
        if (username == null || username.isBlank()) {
            return null;
        }
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username.trim());
        return userMapper.selectOne(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(String username, String rawPassword) {
        String name = username == null ? "" : username.trim();
        if (getByUsername(name) != null) {
            throw new BusinessException("账号已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(name);
        user.setPassword(PasswordUtil.encode(rawPassword));
        user.setNickname(name);
        user.setStatus(1);
        userMapper.insert(user);
    }
}
