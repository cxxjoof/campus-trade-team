package com.example.campustrade.dto;

public class ProductQueryDTO {

    private String keyword;
    private Integer categoryId;
    private Double minPrice;
    private Double maxPrice;
    private String status;

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
    public Double getMinPrice() { return minPrice; }
    public void setMinPrice(Double minPrice) { this.minPrice = minPrice; }
    public Double getMaxPrice() { return maxPrice; }
    public void setMaxPrice(Double maxPrice) { this.maxPrice = maxPrice; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
