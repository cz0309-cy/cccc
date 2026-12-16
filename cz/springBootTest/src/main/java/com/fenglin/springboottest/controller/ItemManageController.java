package com.fenglin.springboottest.controller;

import com.fenglin.springboottest.common.Result;
import com.fenglin.springboottest.entity.GameItem;
import com.fenglin.springboottest.exception.BusinessException;
import com.fenglin.springboottest.service.GameItemService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 物资管理接口（需管理员 JWT），路径 /api/items/manage/**。
 * 由 WebConfig 的 AuthInterceptor 保护，只有 role=ADMIN 的 token 可访问。
 */
@RestController
@RequestMapping("/api/items/manage")
public class ItemManageController {

    private final GameItemService itemService;

    public ItemManageController(GameItemService itemService) {
        this.itemService = itemService;
    }

    /** 查询单个物资。 */
    @GetMapping("/{id}")
    public Result<GameItem> get(@PathVariable Long id) {
        GameItem item = itemService.getById(id);
        if (item == null) {
            throw new BusinessException("物资不存在");
        }
        return Result.ok(item);
    }

    /** 新增物资。 */
    @PostMapping
    public Result<GameItem> create(@RequestBody GameItem item) {
        validate(item);
        GameItem created = itemService.create(item);
        return Result.ok(created);
    }

    /** 修改物资。 */
    @PutMapping("/{id}")
    public Result<GameItem> update(@PathVariable Long id, @RequestBody GameItem item) {
        validate(item);
        item.setId(id);
        if (!itemService.update(item)) {
            throw new BusinessException("物资不存在，无法更新");
        }
        return Result.ok(itemService.getById(id));
    }

    /** 删除物资。 */
    @DeleteMapping("/{id}")
    public Result<Map<String, Object>> delete(@PathVariable Long id) {
        if (!itemService.delete(id)) {
            throw new BusinessException("物资不存在，无法删除");
        }
        return Result.ok(Map.of("id", id, "deleted", true));
    }

    private void validate(GameItem item) {
        if (item == null || item.getName() == null || item.getName().isBlank()) {
            throw new BusinessException("物资名称不能为空");
        }
        if (item.getCategory() == null || item.getCategory().isBlank()) {
            throw new BusinessException("物资分类不能为空");
        }
        if (item.getPrice() == null || item.getPrice() < 0) {
            throw new BusinessException("价格必须为非负数");
        }
        if (item.getRarity() == null || item.getRarity().isBlank()) {
            item.setRarity("普通");
        }
        if (item.getStock() == null) {
            item.setStock(0);
        }
        if (item.getHot() == null) {
            item.setHot(0);
        }
    }
}
