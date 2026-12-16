package com.fenglin.springboottest.service;

import com.fenglin.springboottest.entity.TradeOrder;

import java.util.List;

/**
 * 交易业务。
 */
public interface TradeService {

    /**
     * 购买物资：校验库存、扣减库存、生成订单（事务）。
     */
    TradeOrder buy(Long itemId, int quantity, String buyer);

    /**
     * 查询某买家的订单，最新在前。
     */
    List<TradeOrder> listOrders(String buyer, int limit);
}
