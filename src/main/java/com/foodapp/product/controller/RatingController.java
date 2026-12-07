package com.foodapp.product.controller;

import com.foodapp.auth.entity.User;
import com.foodapp.auth.repository.UserRepository;
import com.foodapp.common.ApiResponse;
import com.foodapp.common.exception.BadRequestException;
import com.foodapp.common.exception.ResourceNotFoundException;
import com.foodapp.order.entity.OrderStatus;
import com.foodapp.order.repository.OrderRepository;
import com.foodapp.product.entity.FoodRating;
import com.foodapp.product.entity.Product;
import com.foodapp.product.repository.FoodRatingRepository;
import com.foodapp.product.repository.ProductRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {

    private final FoodRatingRepository ratingRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public RatingController(FoodRatingRepository ratingRepository, ProductRepository productRepository,
                            UserRepository userRepository, OrderRepository orderRepository) {
        this.ratingRepository = ratingRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<ApiResponse<Map<String, Object>>> submitRating(
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long productId = Long.valueOf(String.valueOf(body.get("productId")));
        int stars = Integer.parseInt(String.valueOf(body.get("stars")));
        String comment = body.get("comment") != null ? String.valueOf(body.get("comment")).trim() : "";

        if (stars < 1 || stars > 5) throw new BadRequestException("Rating must be between 1 and 5 stars");

        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        boolean hasOrdered = orderRepository.findByUserIdAndStatusOrderByCreatedAtDesc(user.getId(), OrderStatus.SUCCESS)
                .stream()
                .flatMap(o -> o.getItems().stream())
                .anyMatch(i -> i.getProduct() != null && i.getProduct().getId().equals(productId));

        if (!hasOrdered) {
            throw new BadRequestException("You can only rate dishes you have ordered");
        }

        FoodRating rating = ratingRepository.findByUserIdAndProductId(user.getId(), productId)
                .orElseGet(() -> new FoodRating(user, product, stars, comment));
        rating.setStars(stars);
        rating.setComment(comment);
        ratingRepository.save(rating);

        return ResponseEntity.ok(ApiResponse.success("Thank you for rating " + product.getName(), Map.of("stars", stars)));
    }

    @GetMapping("/summary")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<Map<Long, Map<String, Object>>>> getSummary() {
        List<FoodRating> all = ratingRepository.findAll();
        Map<Long, List<Integer>> grouped = new HashMap<>();
        for (FoodRating r : all) {
            grouped.computeIfAbsent(r.getProduct().getId(), k -> new ArrayList<>()).add(r.getStars());
        }
        Map<Long, Map<String, Object>> result = new HashMap<>();
        for (var e : grouped.entrySet()) {
            double avg = e.getValue().stream().mapToInt(Integer::intValue).average().orElse(0.0);
            result.put(e.getKey(), Map.of(
                    "avg", Math.round(avg * 10.0) / 10.0,
                    "count", e.getValue().size()
            ));
        }
        return ResponseEntity.ok(ApiResponse.success("Rating summary", result));
    }

    @GetMapping("/product/{productId}")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getProductRatings(@PathVariable Long productId) {
        List<Map<String, Object>> list = ratingRepository.findByProductId(productId)
                .stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .map(r -> Map.<String, Object>of(
                        "id", r.getId(),
                        "username", r.getUser() != null ? r.getUser().getUsername() : "Customer",
                        "stars", r.getStars(),
                        "comment", r.getComment() != null ? r.getComment() : "",
                        "createdAt", r.getCreatedAt().toString()
                ))
                .toList();
        return ResponseEntity.ok(ApiResponse.success("Product ratings", list));
    }

    @GetMapping("/all")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllRatings() {
        List<Map<String, Object>> list = ratingRepository.findAll()
                .stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .limit(50)
                .map(r -> Map.<String, Object>of(
                        "id", r.getId(),
                        "productId", r.getProduct().getId(),
                        "productName", r.getProduct().getName(),
                        "username", r.getUser() != null ? r.getUser().getUsername() : "Customer",
                        "stars", r.getStars(),
                        "comment", r.getComment() != null ? r.getComment() : "",
                        "createdAt", r.getCreatedAt().toString()
                ))
                .toList();
        return ResponseEntity.ok(ApiResponse.success("All ratings", list));
    }
}
