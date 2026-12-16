package com.fenglin.springboottest.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fenglin.springboottest.entity.TradeOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * 交易订单数据访问层。
 */
@Mapper
public interface TradeOrderMapper extends BaseMapper<TradeOrder> {
}
