package com.foodapp.admin.service;

import com.foodapp.admin.dto.CreateAdminRequest;
import com.foodapp.admin.dto.ProductCreateRequest;
import com.foodapp.admin.dto.ReportResponse;
import com.foodapp.admin.dto.UserUpdateRequest;
import com.foodapp.auth.dto.UserResponse;
import com.foodapp.auth.entity.Role;
import com.foodapp.auth.entity.User;
import com.foodapp.auth.repository.UserRepository;
import com.foodapp.common.exception.ConflictException;
import com.foodapp.common.exception.ResourceNotFoundException;
import com.foodapp.order.entity.Order;
import com.foodapp.order.entity.OrderItem;
import com.foodapp.order.entity.OrderStatus;
import com.foodapp.order.repository.OrderRepository;
import com.foodapp.product.dto.ProductResponse;
import com.foodapp.product.entity.Category;
import com.foodapp.product.entity.FoodRating;
import com.foodapp.product.entity.Product;
import com.foodapp.product.entity.ProductImage;
import com.foodapp.product.repository.CategoryRepository;
import com.foodapp.product.repository.FoodRatingRepository;
import com.foodapp.product.repository.ProductRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class AdminServiceImpl implements AdminService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final FoodRatingRepository foodRatingRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminServiceImpl(ProductRepository productRepository,
                            CategoryRepository categoryRepository,
                            UserRepository userRepository,
                            OrderRepository orderRepository,
                            FoodRatingRepository foodRatingRepository,
                            PasswordEncoder passwordEncoder) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.foodRatingRepository = foodRatingRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public ProductResponse createProduct(ProductCreateRequest request) {
        Category category = categoryRepository.findByNameIgnoreCase(request.getCategoryName())
                .orElseGet(() -> categoryRepository.save(new Category(request.getCategoryName())));

        Product p = new Product();
        p.setName(request.getName());
        p.setDescription(request.getDescription());
        p.setPrice(request.getPrice());
        p.setStock(request.getStock());
        p.setVeg(request.getVeg());
        p.setActive(true);
        p.setCategory(category);
        p.addImage(new ProductImage(request.getImageUrl()));

        Product saved = productRepository.save(p);
        return mapToProductDto(saved);
    }

    @Override
    public void deleteProduct(Long id) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        p.setActive(false);
        productRepository.save(p);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts(String search, String category) {
        List<Product> products = productRepository.findAll();

        java.util.Map<Long, List<Integer>> ratingMap = new java.util.HashMap<>();
        for (FoodRating r : foodRatingRepository.findAll()) {
            if (r.getProduct() != null) {
                ratingMap.computeIfAbsent(r.getProduct().getId(), k -> new java.util.ArrayList<>()).add(r.getStars());
            }
        }

        java.util.Map<Long, Long> orderCountMap = new java.util.HashMap<>();
        for (Object[] row : orderRepository.findProductOrderCounts()) {
            if (row[0] != null && row[1] != null) {
                orderCountMap.put(((Number) row[0]).longValue(), ((Number) row[1]).longValue());
            }
        }

        java.util.Set<Long> topOrderedIds = orderCountMap.entrySet().stream()
                .filter(e -> e.getValue() > 0)
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(12)
                .map(java.util.Map.Entry::getKey)
                .collect(Collectors.toSet());

        return products.stream()
                .filter(p -> category == null || category.trim().isEmpty() ||
                        (p.getCategory() != null && p.getCategory().getName().equalsIgnoreCase(category.trim())))
                .filter(p -> search == null || search.trim().isEmpty() ||
                        p.getName().toLowerCase().contains(search.trim().toLowerCase()))
                .map(p -> {
                    ProductResponse dto = mapToProductDto(p);
                    List<Integer> stars = ratingMap.get(p.getId());
                    if (stars != null && !stars.isEmpty()) {
                        double avg = stars.stream().mapToInt(Integer::intValue).average().orElse(0.0);
                        dto.setAverageRating(Math.round(avg * 10.0) / 10.0);
                        dto.setRatingCount(stars.size());
                    }
                    long orders = orderCountMap.getOrDefault(p.getId(), 0L);
                    dto.setOrderCount(orders);
                    dto.setHotItem(topOrderedIds.contains(p.getId()));
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserDetails(Long id) {
        User u = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        return UserResponse.builder()
                .id(u.getId())
                .username(u.getUsername())
                .email(u.getEmail())
                .fullName(u.getFullName())
                .role(u.getRole())
                .build();
    }

    @Override
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        User u = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));

        userRepository.findByUsername(request.getUsername())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> { throw new ConflictException("Username is already taken"); });

        userRepository.findByEmail(request.getEmail())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> { throw new ConflictException("Email is already taken"); });

        u.setUsername(request.getUsername());
        u.setEmail(request.getEmail());
        u.setRole(Role.valueOf(request.getRole().toUpperCase()));

        User saved = userRepository.save(u);
        return UserResponse.builder()
                .id(saved.getId())
                .username(saved.getUsername())
                .email(saved.getEmail())
                .fullName(saved.getFullName())
                .role(saved.getRole())
                .build();
    }

    @Override
    public UserResponse createAdmin(CreateAdminRequest request) {
        String uname = request.getUsername().trim();
        String mail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByUsername(uname)) throw new ConflictException("Username already taken");
        if (userRepository.existsByEmail(mail)) throw new ConflictException("Email already registered");

        User admin = User.builder()
                .username(uname)
                .fullName(request.getFullName().trim())
                .email(mail)
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.ADMIN)
                .build();
        User saved = userRepository.save(admin);
        return UserResponse.builder()
                .id(saved.getId()).username(saved.getUsername())
                .email(saved.getEmail()).fullName(saved.getFullName()).role(saved.getRole()).build();
    }

    @Override
    @Transactional(readOnly = true)
    public ReportResponse getReport(String type) {
        List<Order> successOrders = orderRepository.findByStatusOrderByCreatedAtDesc(OrderStatus.SUCCESS);

        BigDecimal revenue = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal todayRevenue = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        long todayOrders = 0;
        long totalItems = 0;
        Map<String, Long> paymentBreakdown = new LinkedHashMap<>(Map.of("RAZORPAY", 0L, "UPI", 0L, "COD", 0L));
        Map<String, Long> deliveryBreakdown = new LinkedHashMap<>(Map.of("COOKING", 0L, "OUT_FOR_DELIVERY", 0L, "DELIVERED", 0L));
        Map<String, BigDecimal> categoryRevenue = new LinkedHashMap<>();
        Map<String, long[]> productQtyMap = new LinkedHashMap<>();
        Map<String, BigDecimal> productRevMap = new LinkedHashMap<>();
        LocalDateTime now = LocalDateTime.now();

        for (Order o : successOrders) {
            revenue = revenue.add(o.getTotal());
            if (o.getCreatedAt() != null && o.getCreatedAt().toLocalDate().equals(now.toLocalDate())) {
                todayRevenue = todayRevenue.add(o.getTotal());
                todayOrders++;
            }
            String pm = o.getPaymentMethod() != null ? o.getPaymentMethod().toUpperCase() : "RAZORPAY";
            paymentBreakdown.merge(pm, 1L, Long::sum);

            long elapsed = Duration.between(o.getCreatedAt(), now).toMinutes();
            String stage = elapsed >= 30 ? "DELIVERED" : (elapsed >= 20 ? "OUT_FOR_DELIVERY" : "COOKING");
            deliveryBreakdown.merge(stage, 1L, Long::sum);

            for (OrderItem oi : o.getItems()) {
                totalItems += oi.getQuantity();
                String catName = (oi.getProduct() != null && oi.getProduct().getCategory() != null)
                        ? oi.getProduct().getCategory().getName() : "Other";
                BigDecimal line = oi.getUnitPrice().multiply(BigDecimal.valueOf(oi.getQuantity()));
                categoryRevenue.merge(catName, line, BigDecimal::add);

                String prodName = oi.getProduct() != null ? oi.getProduct().getName() : "Item";
                productQtyMap.computeIfAbsent(prodName, k -> new long[1])[0] += oi.getQuantity();
                productRevMap.merge(prodName, line, BigDecimal::add);
            }
        }

        List<Map<String, Object>> topSellingProducts = productQtyMap.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue()[0], a.getValue()[0]))
                .limit(6)
                .map(e -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("name", e.getKey());
                    m.put("quantity", e.getValue()[0]);
                    m.put("revenue", productRevMap.getOrDefault(e.getKey(), BigDecimal.ZERO));
                    return m;
                })
                .collect(Collectors.toList());

        Map<String, Object> details = new HashMap<>();
        details.put("reportType", type != null ? type : "overall");
        details.put("todayRevenue", todayRevenue);
        details.put("todayOrders", todayOrders);
        details.put("topSellingProducts", topSellingProducts);
        details.put("totalCustomers", userRepository.count());
        details.put("totalActiveProducts", productRepository.findByActiveTrue().size());
        details.put("paymentBreakdown", paymentBreakdown);
        details.put("deliveryBreakdown", deliveryBreakdown);
        details.put("categoryRevenue", categoryRevenue);

        List<FoodRating> allRatings = foodRatingRepository.findAll();
        Map<String, Long> ratingDist = new LinkedHashMap<>(Map.of("5", 0L, "4", 0L, "3", 0L, "2", 0L, "1", 0L));
        double sumStars = 0;
        List<Map<String, Object>> recentRatings = new ArrayList<>();
        for (int i = allRatings.size() - 1; i >= 0; i--) {
            FoodRating r = allRatings.get(i);
            ratingDist.merge(String.valueOf(r.getStars()), 1L, Long::sum);
            sumStars += r.getStars();
            if (recentRatings.size() < 6) {
                recentRatings.add(Map.of(
                        "productName", r.getProduct().getName(),
                        "username", r.getUser().getUsername(),
                        "stars", r.getStars(),
                        "comment", r.getComment() != null ? r.getComment() : ""
                ));
            }
        }
        details.put("ratingDistribution", ratingDist);
        details.put("totalRatings", allRatings.size());
        details.put("averageRating", allRatings.isEmpty() ? 0.0 : Math.round((sumStars / allRatings.size()) * 10.0) / 10.0);
        details.put("recentRatings", recentRatings);

        return new ReportResponse(revenue, (long) successOrders.size(), totalItems, details);
    }

    private ProductResponse mapToProductDto(Product p) {
        List<String> images = p.getImages() != null ? p.getImages().stream().map(ProductImage::getImageUrl).collect(Collectors.toList()) : List.of();
        return new ProductResponse(
                p.getId(),
                p.getName(),
                p.getDescription(),
                p.getPrice(),
                p.getStock(),
                p.getVeg(),
                p.getCategory() != null ? p.getCategory().getName() : "",
                images
        );
    }
}
