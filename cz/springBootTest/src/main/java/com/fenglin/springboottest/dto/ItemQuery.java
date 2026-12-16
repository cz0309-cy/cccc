package com.fenglin.springboottest.dto;

/**
 * 物资查询条件。keyword 匹配名称或描述，category/hot 精确筛选。
 */
public class ItemQuery {

    private String keyword;

    private String category;

    private Integer hot;

    private Integer page;

    private Integer size;

    /** 排序字段: price / hot / name / default */
    private String sortBy;

    /** 排序方向: asc / desc */
    private String sortOrder;

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public String getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(String sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getHot() {
        return hot;
    }

    public void setHot(Integer hot) {
        this.hot = hot;
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getSize() {
        return size;
    }

    public void setSize(Integer size) {
        this.size = size;
    }
}
