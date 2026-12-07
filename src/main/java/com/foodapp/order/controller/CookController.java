package com.foodapp.order.controller;

import com.foodapp.common.ApiResponse;
import com.foodapp.common.exception.BadRequestException;
import com.foodapp.common.exception.ResourceNotFoundException;
import com.foodapp.common.service.EmailService;
import com.foodapp.order.entity.Order;
import com.foodapp.order.entity.OrderStatus;
import com.foodapp.order.repository.OrderRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/cook")
public class CookController {

    private static final Set<String> VALID_STAGES = Set.of("COOKING", "READY", "OUT_FOR_DELIVERY", "DELIVERED");

    private final OrderRepository orderRepository;
    private final EmailService emailService;

    public CookController(OrderRepository orderRepository, EmailService emailService) {
        this.orderRepository = orderRepository;
        this.emailService = emailService;
    }

    @GetMapping("/orders")
    @Transactional
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getKitchenOrders() {
        List<Order> orders = orderRepository.findByStatusOrderByCreatedAtDesc(OrderStatus.SUCCESS);
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (Order o : orders) {
            LocalDateTime eta = o.getEstimatedDeliveryAt() != null
                    ? o.getEstimatedDeliveryAt() : o.getCreatedAt().plusMinutes(30);
            if (!now.isBefore(eta) && !"DELIVERED".equalsIgnoreCase(o.getKitchenStatus())) {
                o.setKitchenStatus("DELIVERED");
                o.setStatusUpdatedAt(now);
                orderRepository.save(o);
            }
            List<Map<String, Object>> items = o.getItems().stream()
                    .map(oi -> Map.<String, Object>of(
                            "name", oi.getName(),
                            "quantity", oi.getQuantity(),
                            "unitPrice", oi.getUnitPrice()
                    ))
                    .toList();

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("orderId", o.getId());
            row.put("customerName", o.getUser() != null ? o.getUser().getFullName() : "Customer");
            row.put("customerUsername", o.getUser() != null ? o.getUser().getUsername() : "");
            row.put("date", o.getCreatedAt());
            row.put("total", o.getTotal());
            row.put("paymentMethod", o.getPaymentMethod() != null ? o.getPaymentMethod() : "RAZORPAY");
            row.put("kitchenStatus", o.getKitchenStatus() != null ? o.getKitchenStatus() : "COOKING");
            row.put("statusUpdatedAt", o.getStatusUpdatedAt());
            row.put("houseNumber", o.getHouseNumber());
            row.put("city", o.getCity());
            row.put("state", o.getState());
            row.put("pincode", o.getPincode());
            row.put("items", items);
            result.add(row);
        }
        return ResponseEntity.ok(ApiResponse.success("Kitchen orders retrieved", result));
    }

    @PutMapping("/orders/{orderId}/status")
    @Transactional
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateKitchenStatus(
            @PathVariable Long orderId,
            @RequestBody Map<String, String> body) {
        String newStatus = body.getOrDefault("kitchenStatus", "").trim().toUpperCase();
        if (!VALID_STAGES.contains(newStatus)) {
            throw new BadRequestException("Invalid kitchen status. Allowed: COOKING, READY, OUT_FOR_DELIVERY, DELIVERED");
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: #" + orderId));

        order.setKitchenStatus(newStatus);
        order.setStatusUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);

        if ("OUT_FOR_DELIVERY".equals(newStatus)) {
            emailService.sendOrderStatusUpdateEmail(
                    order.getUser(),
                    order,
                    newStatus,
                    "Your Order is Out for Delivery!",
                    "Great news! Your freshly cooked Zaika meal has left our kitchen and our delivery partner is on the way to your doorstep."
            );
        } else if ("DELIVERED".equals(newStatus)) {
            emailService.sendOrderStatusUpdateEmail(
                    order.getUser(),
                    order,
                    newStatus,
                    "Your Order Has Been Delivered!",
                    "Your Zaika order has been delivered! Enjoy your meal, and feel free to rate your dishes in Order History."
            );
        }

        return ResponseEntity.ok(ApiResponse.success(
                "Order #" + orderId + " updated to " + newStatus,
                Map.of("orderId", orderId, "kitchenStatus", newStatus)
        ));
    }
}
