package com.elder.preconsult.vo;

import java.util.Map;

/**
 * 量表统计出参。
 * 所有数值由 Service 从数据库实时聚合得出，禁止硬编码（AGENT.md 硬性规则 B-4）。
 */
public class ScaleStatsVO {

    /** 启用量表总数 */
    private int totalScales;

    /** 覆盖的分类数 */
    private int totalCategories;

    /** 全部量表的题目总数 */
    private int totalItems;

    /** 各分类的量表数量 */
    private Map<String, Long> categoryCount;

    public ScaleStatsVO() {
    }

    public ScaleStatsVO(int totalScales, int totalCategories, int totalItems,
                        Map<String, Long> categoryCount) {
        this.totalScales = totalScales;
        this.totalCategories = totalCategories;
        this.totalItems = totalItems;
        this.categoryCount = categoryCount;
    }

    public int getTotalScales() {
        return totalScales;
    }

    public void setTotalScales(int totalScales) {
        this.totalScales = totalScales;
    }

    public int getTotalCategories() {
        return totalCategories;
    }

    public void setTotalCategories(int totalCategories) {
        this.totalCategories = totalCategories;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(int totalItems) {
        this.totalItems = totalItems;
    }

    public Map<String, Long> getCategoryCount() {
        return categoryCount;
    }

    public void setCategoryCount(Map<String, Long> categoryCount) {
        this.categoryCount = categoryCount;
    }
}
