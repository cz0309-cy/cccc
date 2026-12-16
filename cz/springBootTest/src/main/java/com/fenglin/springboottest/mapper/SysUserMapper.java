package com.fenglin.springboottest.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fenglin.springboottest.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户数据访问层，继承 MyBatis-Plus BaseMapper 获得基础 CRUD。
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
}
