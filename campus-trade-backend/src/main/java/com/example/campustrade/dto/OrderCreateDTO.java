package com.example.campustrade.dto;

public class OrderCreateDTO {

    private Integer productId;
    private String remark;

    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
