package com.foodapp.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderResponse {
    private Long orderId;
    private LocalDateTime date;
    private BigDecimal total;
    private String status;
    private String paymentMethod;
    private String houseNumber;
    private String city;
    private String state;
    private String pincode;
    private LocalDateTime estimatedDeliveryAt;
    private String deliveryStage;
    private List<OrderItemResponse> items;

    public OrderResponse() {}

    public OrderResponse(Long orderId, LocalDateTime date, BigDecimal total, String status,
                         String paymentMethod, String houseNumber, String city, String state,
                         String pincode, LocalDateTime estimatedDeliveryAt, String deliveryStage,
                         List<OrderItemResponse> items) {
        this.orderId = orderId;
        this.date = date;
        this.total = total;
        this.status = status;
        this.paymentMethod = paymentMethod;
        this.houseNumber = houseNumber;
        this.city = city;
        this.state = state;
        this.pincode = pincode;
        this.estimatedDeliveryAt = estimatedDeliveryAt;
        this.deliveryStage = deliveryStage;
        this.items = items;
    }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getHouseNumber() { return houseNumber; }
    public void setHouseNumber(String houseNumber) { this.houseNumber = houseNumber; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    public LocalDateTime getEstimatedDeliveryAt() { return estimatedDeliveryAt; }
    public void setEstimatedDeliveryAt(LocalDateTime estimatedDeliveryAt) { this.estimatedDeliveryAt = estimatedDeliveryAt; }
    public String getDeliveryStage() { return deliveryStage; }
    public void setDeliveryStage(String deliveryStage) { this.deliveryStage = deliveryStage; }
    public List<OrderItemResponse> getItems() { return items; }
    public void setItems(List<OrderItemResponse> items) { this.items = items; }
}
