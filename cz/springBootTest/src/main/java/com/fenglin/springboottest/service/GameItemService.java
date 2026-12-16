package com.fenglin.springboottest.service;

import com.fenglin.springboottest.common.PageResult;
import com.fenglin.springboottest.dto.ItemQuery;
import com.fenglin.springboottest.entity.GameItem;

import java.util.List;

/**
 * 物资查询业务。
 */
public interface GameItemService {

    /**
     * 分页查询物资，支持关键词、分类、热门筛选。
     */
    PageResult<GameItem> queryItems(ItemQuery query);

    /**
     * 热门物资（用于首页推荐位）。
     */
    List<GameItem> listHot(int limit);

    /**
     * 全部分类。
     */
    List<String> listCategories();

    /**
     * 按 id 查询，不存在返回 null。
     */
    GameItem getById(Long id);

    /**
     * 新增物资，返回带主键的实体。
     */
    GameItem create(GameItem item);

    /**
     * 更新物资，返回是否更新成功。
     */
    boolean update(GameItem item);

    /**
     * 删除物资，返回是否删除成功。
     */
    boolean delete(Long id);
}
