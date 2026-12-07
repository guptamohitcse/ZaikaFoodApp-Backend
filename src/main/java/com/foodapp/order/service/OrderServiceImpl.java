package com.foodapp.order.service;

import com.foodapp.auth.entity.User;
import com.foodapp.auth.repository.UserRepository;
import com.foodapp.common.exception.ResourceNotFoundException;
import com.foodapp.order.dto.OrderItemResponse;
import com.foodapp.order.dto.OrderResponse;
import com.foodapp.order.entity.Order;
import com.foodapp.order.entity.OrderItem;
import com.foodapp.order.entity.OrderStatus;
import com.foodapp.order.repository.OrderRepository;
import com.foodapp.product.entity.Product;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public OrderServiceImpl(OrderRepository orderRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<OrderResponse> getUserOrders(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        List<Order> orders = orderRepository.findByUserIdAndStatusOrderByCreatedAtDesc(user.getId(), OrderStatus.SUCCESS);
        List<OrderResponse> responses = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (Order o : orders) {
            List<OrderItemResponse> itemDtos = new ArrayList<>();
            for (OrderItem oi : o.getItems()) {
                Product p = oi.getProduct();
                BigDecimal lineTotal = oi.getUnitPrice().multiply(BigDecimal.valueOf(oi.getQuantity()))
                        .setScale(2, RoundingMode.HALF_UP);
                String img = (p != null && p.getImages() != null && !p.getImages().isEmpty())
                        ? p.getImages().get(0).getImageUrl()
                        : "/images/food-placeholder.svg";
                itemDtos.add(new OrderItemResponse(
                        p != null ? p.getId() : null, oi.getName(), img, oi.getUnitPrice(), oi.getQuantity(), lineTotal
                ));
            }

            LocalDateTime eta = o.getEstimatedDeliveryAt() != null
                    ? o.getEstimatedDeliveryAt() : o.getCreatedAt().plusMinutes(30);
            long elapsedMinutes = Duration.between(o.getCreatedAt(), now).toMinutes();

            String stage;
            if (!now.isBefore(eta) || elapsedMinutes >= 30) {
                stage = "DELIVERED";
                if (!"DELIVERED".equalsIgnoreCase(o.getKitchenStatus())) {
                    o.setKitchenStatus("DELIVERED");
                    o.setStatusUpdatedAt(now);
                    orderRepository.save(o);
                }
            } else {
                stage = (o.getKitchenStatus() != null && !o.getKitchenStatus().isBlank())
                        ? o.getKitchenStatus()
                        : (elapsedMinutes >= 20 ? "OUT_FOR_DELIVERY" : "COOKING");
            }

            responses.add(new OrderResponse(
                    o.getId(), o.getCreatedAt(), o.getTotal(), o.getStatus().name(),
                    o.getPaymentMethod() != null ? o.getPaymentMethod() : "RAZORPAY",
                    o.getHouseNumber(), o.getCity(), o.getState(), o.getPincode(),
                    eta, stage, itemDtos
            ));
        }

        return responses;
    }
}
