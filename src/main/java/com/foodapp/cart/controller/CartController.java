package com.foodapp.cart.controller;

import com.foodapp.cart.dto.CartResponse;
import com.foodapp.cart.service.CartService;
import com.foodapp.common.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/legacy/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<Void>> addToCart(
            @RequestBody Map<String, Long> payload,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long productId = payload.get("productId");
        cartService.addToCart(userDetails.getUsername(), productId);
        return ResponseEntity.ok(ApiResponse.success("Item added to cart", null));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<CartResponse>> getCart(
            @AuthenticationPrincipal UserDetails userDetails) {
        CartResponse cart = cartService.getCart(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Cart retrieved", cart));
    }

    @PutMapping("/update")
    public ResponseEntity<ApiResponse<Void>> updateQuantity(
            @RequestBody Map<String, Object> payload,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long productId = Long.valueOf(payload.get("productId").toString());
        Integer quantity = Integer.valueOf(payload.get("quantity").toString());
        cartService.updateQuantity(userDetails.getUsername(), productId, quantity);
        return ResponseEntity.ok(ApiResponse.success("Cart updated", null));
    }

    @DeleteMapping("/remove")
    public ResponseEntity<ApiResponse<Void>> removeFromCart(
            @RequestParam Long productId,
            @AuthenticationPrincipal UserDetails userDetails) {
        cartService.removeFromCart(userDetails.getUsername(), productId);
        return ResponseEntity.ok(ApiResponse.success("Item removed from cart", null));
    }

    @GetMapping("/count")
    public ResponseEntity<ApiResponse<Integer>> getCartCount(
            @AuthenticationPrincipal UserDetails userDetails) {
        Integer count = cartService.getCartCount(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Cart count retrieved", count));
    }
}
