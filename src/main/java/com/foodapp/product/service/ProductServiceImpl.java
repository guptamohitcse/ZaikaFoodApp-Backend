package com.foodapp.product.service;

import com.foodapp.order.repository.OrderRepository;
import com.foodapp.product.dto.ProductListResponse;
import com.foodapp.product.dto.ProductResponse;
import com.foodapp.product.entity.Category;
import com.foodapp.product.entity.FoodRating;
import com.foodapp.product.entity.Product;
import com.foodapp.product.entity.ProductImage;
import com.foodapp.product.repository.CategoryRepository;
import com.foodapp.product.repository.FoodRatingRepository;
import com.foodapp.product.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private static final Set<String> SIGNATURE_HOT_NAMES = Set.of(
            "Classic Cheese Burger", "Double Patty Beast", "Margherita", "Pepperoni Feast",
            "Chicken Biryani", "Hyderabadi Dum Biryani", "Paneer Tikka", "Butter Chicken",
            "Paneer Butter Masala", "Veg Hakka Noodles", "Chocolate Brownie", "Cold Coffee"
    );

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final FoodRatingRepository foodRatingRepository;
    private final OrderRepository orderRepository;

    public ProductServiceImpl(CategoryRepository categoryRepository,
                              ProductRepository productRepository,
                              FoodRatingRepository foodRatingRepository,
                              OrderRepository orderRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.foodRatingRepository = foodRatingRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    public List<String> getAllCategoryNames() {
        return categoryRepository.findAll()
                .stream()
                .map(Category::getName)
                .collect(Collectors.toList());
    }

    @Override
    public ProductListResponse getProducts(String categoryName, String username) {
        List<Product> products;
        if (categoryName != null && !categoryName.trim().isEmpty()) {
            products = productRepository.findByActiveTrueAndCategoryName(categoryName.trim());
        } else {
            products = productRepository.findByActiveTrue();
        }

        // Aggregate ratings
        Map<Long, List<Integer>> ratingMap = new HashMap<>();
        for (FoodRating r : foodRatingRepository.findAll()) {
            if (r.getProduct() != null) {
                ratingMap.computeIfAbsent(r.getProduct().getId(), k -> new ArrayList<>()).add(r.getStars());
            }
        }

        // Aggregate order counts for Hot / Most Ordered tags
        Map<Long, Long> orderCountMap = new HashMap<>();
        for (Object[] row : orderRepository.findProductOrderCounts()) {
            if (row[0] != null && row[1] != null) {
                orderCountMap.put(((Number) row[0]).longValue(), ((Number) row[1]).longValue());
            }
        }

        // Top 12 most ordered product IDs
        Set<Long> topOrderedIds = orderCountMap.entrySet().stream()
                .filter(e -> e.getValue() > 0)
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(12)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());

        List<ProductResponse> dtos = products.stream()
                .map(p -> mapToDto(p, ratingMap, orderCountMap, topOrderedIds))
                .collect(Collectors.toList());

        return new ProductListResponse(username, dtos);
    }

    private ProductResponse mapToDto(Product p,
                                     Map<Long, List<Integer>> ratingMap,
                                     Map<Long, Long> orderCountMap,
                                     Set<Long> topOrderedIds) {
        List<String> images = p.getImages()
                .stream()
                .map(ProductImage::getImageUrl)
                .collect(Collectors.toList());

        ProductResponse dto = new ProductResponse(
                p.getId(),
                p.getName(),
                p.getDescription(),
                p.getPrice(),
                p.getStock(),
                p.getVeg(),
                p.getCategory() != null ? p.getCategory().getName() : "",
                images
        );

        List<Integer> stars = ratingMap.get(p.getId());
        if (stars != null && !stars.isEmpty()) {
            double avg = stars.stream().mapToInt(Integer::intValue).average().orElse(0.0);
            dto.setAverageRating(Math.round(avg * 10.0) / 10.0);
            dto.setRatingCount(stars.size());
        } else {
            dto.setAverageRating(0.0);
            dto.setRatingCount(0);
        }

        long orders = orderCountMap.getOrDefault(p.getId(), 0L);
        dto.setOrderCount(orders);
        boolean isHot = topOrderedIds.contains(p.getId()) ||
                (topOrderedIds.isEmpty() && SIGNATURE_HOT_NAMES.contains(p.getName()));
        dto.setHotItem(isHot);

        return dto;
    }
}
