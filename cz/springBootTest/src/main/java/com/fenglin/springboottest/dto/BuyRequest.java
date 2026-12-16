package com.fenglin.springboottest.dto;

/**
 * 购买请求。
 */
public class BuyRequest {

    private Long itemId;

    private Integer quantity;

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
