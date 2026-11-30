package com.example.campustrade.vo;

public class DashboardStatisticsVO {

    private Integer totalUsers;
    private Integer totalProducts;
    private Integer onSaleProducts;
    private Integer soldProducts;
    private Integer totalOrders;
    private Double totalAmount;
    private Integer pendingReports;

    public Integer getTotalUsers() { return totalUsers; }
    public void setTotalUsers(Integer totalUsers) { this.totalUsers = totalUsers; }
    public Integer getTotalProducts() { return totalProducts; }
    public void setTotalProducts(Integer totalProducts) { this.totalProducts = totalProducts; }
    public Integer getOnSaleProducts() { return onSaleProducts; }
    public void setOnSaleProducts(Integer onSaleProducts) { this.onSaleProducts = onSaleProducts; }
    public Integer getSoldProducts() { return soldProducts; }
    public void setSoldProducts(Integer soldProducts) { this.soldProducts = soldProducts; }
    public Integer getTotalOrders() { return totalOrders; }
    public void setTotalOrders(Integer totalOrders) { this.totalOrders = totalOrders; }
    public Double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }
    public Integer getPendingReports() { return pendingReports; }
    public void setPendingReports(Integer pendingReports) { this.pendingReports = pendingReports; }
}
