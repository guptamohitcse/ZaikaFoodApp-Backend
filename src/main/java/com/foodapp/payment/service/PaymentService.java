package com.foodapp.payment.service;

import com.foodapp.payment.dto.CreateOrderRequest;
import com.foodapp.payment.dto.CreateOrderResponse;
import com.foodapp.payment.dto.PaymentVerifyRequest;

public interface PaymentService {
    CreateOrderResponse createOrder(String username, CreateOrderRequest request);
    void verifyPayment(String username, PaymentVerifyRequest request);
}
