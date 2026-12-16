package com.fenglin.springboottest.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fenglin.springboottest.entity.GameItem;
import com.fenglin.springboottest.entity.TradeOrder;
import com.fenglin.springboottest.exception.BusinessException;
import com.fenglin.springboottest.mapper.GameItemMapper;
import com.fenglin.springboottest.mapper.TradeOrderMapper;
import com.fenglin.springboottest.service.TradeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * 交易业务实现。
 */
@Service
public class TradeServiceImpl implements TradeService {

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final TradeOrderMapper orderMapper;
    private final GameItemMapper itemMapper;

    public TradeServiceImpl(TradeOrderMapper orderMapper, GameItemMapper itemMapper) {
        this.orderMapper = orderMapper;
        this.itemMapper = itemMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TradeOrder buy(Long itemId, int quantity, String buyer) {
        if (itemId == null) {
            throw new BusinessException("请选择要购买的物资");
        }
        if (quantity < 1 || quantity > 99) {
            throw new BusinessException("购买数量需在 1-99 之间");
        }
        GameItem item = itemMapper.selectById(itemId);
        if (item == null) {
            throw new BusinessException("物资不存在");
        }
        int stock = item.getStock() == null ? 0 : item.getStock();
        if (stock < quantity) {
            throw new BusinessException("库存不足，当前仅剩 " + stock + " 件");
        }

        // 扣减库存（带乐观条件，防止并发超卖）
        item.setStock(stock - quantity);
        int updated = itemMapper.updateById(item);
        if (updated == 0) {
            throw new BusinessException("库存已变动，请重试");
        }

        int unitPrice = item.getPrice() == null ? 0 : item.getPrice();
        TradeOrder order = new TradeOrder();
        order.setOrderNo("TB" + java.time.LocalDateTime.now().format(TS)
                + UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase());
        order.setItemId(item.getId());
        order.setItemName(item.getName());
        order.setBuyer(buyer);
        order.setQuantity(quantity);
        order.setUnitPrice(unitPrice);
        order.setTotalPrice(unitPrice * quantity);
        orderMapper.insert(order);
        return order;
    }

    @Override
    public List<TradeOrder> listOrders(String buyer, int limit) {
        LambdaQueryWrapper<TradeOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TradeOrder::getBuyer, buyer).orderByDesc(TradeOrder::getId).last("LIMIT " + limit);
        return orderMapper.selectList(wrapper);
    }
}
