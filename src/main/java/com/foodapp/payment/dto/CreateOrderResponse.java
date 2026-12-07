package com.foodapp.payment.dto;

import java.math.BigDecimal;

public class CreateOrderResponse {
    private String razorpayOrderId;
    private BigDecimal amount;
    private String currency;
    private String keyId;
    private Long internalOrderId;

    public CreateOrderResponse() {}

    public CreateOrderResponse(String razorpayOrderId, BigDecimal amount, String currency, String keyId, Long internalOrderId) {
        this.razorpayOrderId = razorpayOrderId;
        this.amount = amount;
        this.currency = currency;
        this.keyId = keyId;
        this.internalOrderId = internalOrderId;
    }

    public String getRazorpayOrderId() { return razorpayOrderId; }
    public void setRazorpayOrderId(String razorpayOrderId) { this.razorpayOrderId = razorpayOrderId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getKeyId() { return keyId; }
    public void setKeyId(String keyId) { this.keyId = keyId; }
    public Long getInternalOrderId() { return internalOrderId; }
    public void setInternalOrderId(Long internalOrderId) { this.internalOrderId = internalOrderId; }
}
