package com.fenglin.springboottest.controller;

import com.fenglin.springboottest.common.PageResult;
import com.fenglin.springboottest.common.Result;
import com.fenglin.springboottest.dto.ItemQuery;
import com.fenglin.springboottest.entity.GameItem;
import com.fenglin.springboottest.service.GameItemService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 首页物资接口：分页展示、关键词搜索、分类筛选、热门推荐、分类列表。
 * 路径与前端 src/api/catalog.js 保持一致。
 */
@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final GameItemService itemService;

    public ItemController(GameItemService itemService) {
        this.itemService = itemService;
    }

    /**
     * 物资列表：keyword 搜索名称/描述/分类，category 筛选，hot=1 只看热门，支持分页。
     */
    @GetMapping
    public Result<PageResult<GameItem>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer hot,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "12") Integer size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortOrder) {
        ItemQuery query = new ItemQuery();
        query.setKeyword(keyword);
        query.setCategory(category);
        query.setHot(hot);
        query.setPage(page);
        query.setSize(size);
        query.setSortBy(sortBy);
        query.setSortOrder(sortOrder);
        return Result.ok(itemService.queryItems(query));
    }

    /**
     * 热门物资推荐。
     */
    @GetMapping("/hot")
    public Result<List<GameItem>> hot(@RequestParam(defaultValue = "6") Integer limit) {
        return Result.ok(itemService.listHot(limit));
    }

    /**
     * 排行榜：按价格或热度取 TOP N（公开接口）。
     */
    @GetMapping("/ranking")
    public Result<java.util.List<GameItem>> ranking(
            @RequestParam(defaultValue = "price") String sortBy,
            @RequestParam(defaultValue = "10") Integer limit) {
        ItemQuery query = new ItemQuery();
        query.setPage(1);
        query.setSize(Math.min(limit, 30));
        query.setSortBy(sortBy);
        query.setSortOrder("desc");
        return Result.ok(itemService.queryItems(query).getList());
    }

    /**
     * 全部分类，供首页导航/筛选使用。
     */
    @GetMapping("/categories")
    public Result<Map<String, Object>> categories() {
        List<String> categories = new ArrayList<>(itemService.listCategories());
        categories.add(0, "全部");
        return Result.ok(Map.of("categories", categories));
    }
}
