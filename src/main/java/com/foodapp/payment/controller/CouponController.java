package com.foodapp.payment.controller;

import com.foodapp.common.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/coupons")
public class CouponController {

    public static BigDecimal computeDiscount(String code, BigDecimal subtotal) {
        if (code == null || code.isBlank() || subtotal == null || subtotal.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        String c = code.trim().toUpperCase();
        if ("ZAIKA10".equals(c)) {
            return subtotal.multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);
        }
        if ("ZAIKA25".equals(c)) {
            return subtotal.multiply(new BigDecimal("0.25")).setScale(2, RoundingMode.HALF_UP);
        }
        if ("ZAIKA50".equals(c)) {
            return subtotal.multiply(new BigDecimal("0.50")).setScale(2, RoundingMode.HALF_UP);
        }
        if ("ZAIKA20".equals(c)) {
            BigDecimal twentyPct = subtotal.multiply(new BigDecimal("0.20")).setScale(2, RoundingMode.HALF_UP);
            return twentyPct.min(new BigDecimal("150.00"));
        }
        if ("WELCOME50".equals(c) && subtotal.compareTo(new BigDecimal("199.00")) >= 0) {
            return new BigDecimal("50.00");
        }
        if ("FEAST100".equals(c) && subtotal.compareTo(new BigDecimal("499.00")) >= 0) {
            return new BigDecimal("100.00");
        }
        return BigDecimal.ZERO;
    }

    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAvailableCoupons() {
        List<Map<String, Object>> coupons = List.of(
                Map.of("code", "ZAIKA10", "percent", 10, "label", "10% OFF", "description", "Flat 10% off on your order"),
                Map.of("code", "ZAIKA25", "percent", 25, "label", "25% OFF", "description", "Flat 25% off on your order"),
                Map.of("code", "ZAIKA50", "percent", 50, "label", "50% OFF", "description", "Flat 50% off on your order")
        );
        return ResponseEntity.ok(ApiResponse.success("Available coupons", coupons));
    }

    @PostMapping("/validate")
    public ResponseEntity<ApiResponse<Map<String, Object>>> validateCoupon(@RequestBody Map<String, Object> body) {
        String code = String.valueOf(body.getOrDefault("code", "")).trim().toUpperCase();
        BigDecimal subtotal = new BigDecimal(String.valueOf(body.getOrDefault("subtotal", "0")));
        BigDecimal discount = computeDiscount(code, subtotal);
        boolean valid = discount.compareTo(BigDecimal.ZERO) > 0;
        String msg = valid
                ? "Coupon " + code + " applied! You save ₹" + discount
                : "Invalid coupon or minimum order not met (Try ZAIKA10, ZAIKA25, ZAIKA50)";
        return ResponseEntity.ok(ApiResponse.success(msg, Map.of("valid", valid, "code", code, "discount", discount, "message", msg)));
    }
}
