package com.foodapp.cart.service;

import com.foodapp.cart.dto.CartResponse;

public interface CartService {
    void addToCart(String username, Long productId);
    CartResponse getCart(String username);
    void updateQuantity(String username, Long productId, Integer quantity);
    void removeFromCart(String username, Long productId);
    Integer getCartCount(String username);
}
