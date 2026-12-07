package com.foodapp.order.service;

import com.foodapp.order.dto.OrderResponse;
import java.util.List;

public interface OrderService {
    List<OrderResponse> getUserOrders(String username);
}
