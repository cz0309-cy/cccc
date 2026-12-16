package com.fenglin.springboottest.service;

import com.fenglin.springboottest.entity.SysUser;

/**
 * 用户业务接口。
 */
public interface SysUserService {

    /**
     * 按账号查询用户，不存在返回 null。
     */
    SysUser getByUsername(String username);

    /**
     * 注册新用户；账号已存在时抛出 BusinessException。
     */
    void register(String username, String rawPassword);
}
