package com.fenglin.springboottest.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fenglin.springboottest.entity.GameItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 物资数据访问层。
 */
@Mapper
public interface GameItemMapper extends BaseMapper<GameItem> {
}
