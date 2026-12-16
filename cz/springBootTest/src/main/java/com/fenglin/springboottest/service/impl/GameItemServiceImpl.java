package com.fenglin.springboottest.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fenglin.springboottest.common.PageResult;
import com.fenglin.springboottest.dto.ItemQuery;
import com.fenglin.springboottest.entity.GameItem;
import com.fenglin.springboottest.mapper.GameItemMapper;
import com.fenglin.springboottest.service.GameItemService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 物资查询业务实现。用 MyBatis-Plus 的 Wrapper 拼装动态条件，手动分页避免额外插件依赖。
 */
@Service
public class GameItemServiceImpl implements GameItemService {

    private final GameItemMapper itemMapper;

    public GameItemServiceImpl(GameItemMapper itemMapper) {
        this.itemMapper = itemMapper;
    }

    @Override
    public PageResult<GameItem> queryItems(ItemQuery query) {
        int page = query.getPage() == null || query.getPage() < 1 ? 1 : query.getPage();
        int size = query.getSize() == null || query.getSize() < 1 ? 12 : query.getSize();
        if (size > 60) {
            size = 60;
        }

        LambdaQueryWrapper<GameItem> wrapper = new LambdaQueryWrapper<>();
        String keyword = query.getKeyword() == null ? "" : query.getKeyword().trim();
        if (!keyword.isEmpty()) {
            wrapper.like(GameItem::getName, keyword)
                    .or().like(GameItem::getDescription, keyword)
                    .or().like(GameItem::getCategory, keyword);
        }
        if (query.getCategory() != null && !query.getCategory().isBlank()
                && !"全部".equals(query.getCategory().trim())) {
            wrapper.eq(GameItem::getCategory, query.getCategory().trim());
        }
        if (query.getHot() != null && query.getHot() == 1) {
            wrapper.eq(GameItem::getHot, 1);
        }
        // 排序：默认热门在前、价格从高到低；支持 sortBy/sortOrder 指定
        String sortBy = query.getSortBy() == null ? "" : query.getSortBy().trim().toLowerCase();
        boolean asc = "asc".equalsIgnoreCase(query.getSortOrder());
        switch (sortBy) {
            case "price" -> wrapper.orderBy(true, asc, GameItem::getPrice);
            case "name" -> wrapper.orderBy(true, asc, GameItem::getName);
            case "hot" -> wrapper.orderBy(true, asc, GameItem::getHot);
            default -> wrapper.orderByDesc(GameItem::getHot).orderByDesc(GameItem::getPrice);
        }
        wrapper.orderByAsc(GameItem::getId); // 兜底保证稳定排序

        long total = itemMapper.selectCount(wrapper);
        long offset = (long) (page - 1) * size;
        wrapper.last("LIMIT " + offset + ", " + size);
        List<GameItem> list = itemMapper.selectList(wrapper);
        return new PageResult<>(list, total, page, size);
    }

    @Override
    public List<GameItem> listHot(int limit) {
        LambdaQueryWrapper<GameItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GameItem::getHot, 1).orderByDesc(GameItem::getPrice).last("LIMIT " + limit);
        return itemMapper.selectList(wrapper);
    }

    @Override
    public List<String> listCategories() {
        return itemMapper.selectList(new LambdaQueryWrapper<GameItem>()
                        .select(GameItem::getCategory)
                        .isNotNull(GameItem::getCategory)
                        .groupBy(GameItem::getCategory))
                .stream().map(GameItem::getCategory).sorted().toList();
    }

    @Override
    public GameItem getById(Long id) {
        return id == null ? null : itemMapper.selectById(id);
    }

    @Override
    public GameItem create(GameItem item) {
        // 主键置空交给数据库自增，避免覆盖已有记录
        item.setId(null);
        itemMapper.insert(item);
        return item;
    }

    @Override
    public boolean update(GameItem item) {
        if (item.getId() == null || getById(item.getId()) == null) {
            return false;
        }
        return itemMapper.updateById(item) > 0;
    }

    @Override
    public boolean delete(Long id) {
        if (id == null || getById(id) == null) {
            return false;
        }
        return itemMapper.deleteById(id) > 0;
    }
}
