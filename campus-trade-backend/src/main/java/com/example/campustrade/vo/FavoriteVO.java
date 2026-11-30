package com.example.campustrade.vo;

public class FavoriteVO {

    private Integer id;
    private Integer productId;
    private String productTitle;
    private Double productPrice;
    private String productImageUrl;
    private String productStatus;
    private Integer sellerId;
    private String sellerName;
    private String favoriteTime;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }
    public String getProductTitle() { return productTitle; }
    public void setProductTitle(String productTitle) { this.productTitle = productTitle; }
    public Double getProductPrice() { return productPrice; }
    public void setProductPrice(Double productPrice) { this.productPrice = productPrice; }
    public String getProductImageUrl() { return productImageUrl; }
    public void setProductImageUrl(String productImageUrl) { this.productImageUrl = productImageUrl; }
    public String getProductStatus() { return productStatus; }
    public void setProductStatus(String productStatus) { this.productStatus = productStatus; }
    public Integer getSellerId() { return sellerId; }
    public void setSellerId(Integer sellerId) { this.sellerId = sellerId; }
    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }
    public String getFavoriteTime() { return favoriteTime; }
    public void setFavoriteTime(String favoriteTime) { this.favoriteTime = favoriteTime; }
}
