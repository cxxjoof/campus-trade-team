package com.example.campustrade.vo;

public class OrderStatisticsVO {

    private String orderDate;
    private Integer orderCount;
    private Double finishedAmount;

    public String getOrderDate() { return orderDate; }
    public void setOrderDate(String orderDate) { this.orderDate = orderDate; }
    public Integer getOrderCount() { return orderCount; }
    public void setOrderCount(Integer orderCount) { this.orderCount = orderCount; }
    public Double getFinishedAmount() { return finishedAmount; }
    public void setFinishedAmount(Double finishedAmount) { this.finishedAmount = finishedAmount; }
}
