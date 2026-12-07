package com.foodapp.payment.controller;

import com.foodapp.common.ApiResponse;
import com.foodapp.payment.dto.CreateOrderRequest;
import com.foodapp.payment.dto.CreateOrderResponse;
import com.foodapp.payment.dto.PaymentVerifyRequest;
import com.foodapp.payment.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/create-order")
    public ResponseEntity<ApiResponse<CreateOrderResponse>> createOrder(
            @RequestBody(required = false) CreateOrderRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        CreateOrderResponse res = paymentService.createOrder(userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Payment order created", res));
    }

    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<Void>> verifyPayment(
            @Valid @RequestBody PaymentVerifyRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        paymentService.verifyPayment(userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Payment verified successfully", null));
    }
}
