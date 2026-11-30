package com.example.campustrade.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

public class ProductCreateDTO {

    @JsonAlias("title")
    private String name;
    private Integer categoryId;
    private Double price;
    private String description;
    private String imageUrl;
    private String conditionLevel;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getConditionLevel() { return conditionLevel; }
    public void setConditionLevel(String conditionLevel) { this.conditionLevel = conditionLevel; }
}
