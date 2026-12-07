package com.foodapp.admin.dto;

import java.math.BigDecimal;
import java.util.Map;

public class ReportResponse {
    private BigDecimal totalRevenue;
    private Long totalOrders;
    private Long totalItemsSold;
    private Map<String, Object> details;

    public ReportResponse() {}

    public ReportResponse(BigDecimal totalRevenue, Long totalOrders, Long totalItemsSold, Map<String, Object> details) {
        this.totalRevenue = totalRevenue;
        this.totalOrders = totalOrders;
        this.totalItemsSold = totalItemsSold;
        this.details = details;
    }

    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }
    public Long getTotalOrders() { return totalOrders; }
    public void setTotalOrders(Long totalOrders) { this.totalOrders = totalOrders; }
    public Long getTotalItemsSold() { return totalItemsSold; }
    public void setTotalItemsSold(Long totalItemsSold) { this.totalItemsSold = totalItemsSold; }
    public Map<String, Object> getDetails() { return details; }
    public void setDetails(Map<String, Object> details) { this.details = details; }
}
