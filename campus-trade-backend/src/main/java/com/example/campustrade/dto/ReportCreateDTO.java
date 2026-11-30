package com.example.campustrade.dto;

public class ReportCreateDTO {

    private Integer productId;
    private Integer reportedUserId;
    private String reason;
    private String description;

    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }
    public Integer getReportedUserId() { return reportedUserId; }
    public void setReportedUserId(Integer reportedUserId) { this.reportedUserId = reportedUserId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
