package com.foodapp.admin.controller;

import com.foodapp.admin.dto.CreateAdminRequest;
import com.foodapp.admin.entity.CookSalary;
import com.foodapp.admin.repository.CookSalaryRepository;
import com.foodapp.auth.dto.UserResponse;
import com.foodapp.auth.entity.Role;
import com.foodapp.auth.entity.User;
import com.foodapp.auth.repository.UserRepository;
import com.foodapp.common.ApiResponse;
import com.foodapp.common.exception.BadRequestException;
import com.foodapp.common.exception.ConflictException;
import com.foodapp.common.exception.ResourceNotFoundException;
import com.foodapp.order.entity.Order;
import com.foodapp.order.entity.OrderStatus;
import com.foodapp.order.repository.OrderRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin")
public class AdminSalaryAndOrdersController {

    private final UserRepository userRepository;
    private final CookSalaryRepository salaryRepository;
    private final OrderRepository orderRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminSalaryAndOrdersController(UserRepository userRepository,
                                          CookSalaryRepository salaryRepository,
                                          OrderRepository orderRepository,
                                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.salaryRepository = salaryRepository;
        this.orderRepository = orderRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/cooks")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getCooks() {
        List<Map<String, Object>> cooks = userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.COOK)
                .map(u -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", u.getId());
                    m.put("username", u.getUsername());
                    m.put("fullName", u.getFullName());
                    m.put("email", u.getEmail());
                    m.put("phone", u.getPhone() != null ? u.getPhone() : "");
                    return m;
                })
                .toList();
        return ResponseEntity.ok(ApiResponse.success("Cooks retrieved", cooks));
    }

    @PostMapping("/users/create-cook")
    @Transactional
    public ResponseEntity<ApiResponse<UserResponse>> createCook(@Valid @RequestBody CreateAdminRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ConflictException("Username already exists: " + request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email already exists: " + request.getEmail());
        }
        User cook = User.builder()
                .username(request.getUsername())
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.COOK)
                .build();
        User saved = userRepository.save(cook);
        UserResponse res = UserResponse.builder()
                .id(saved.getId())
                .username(saved.getUsername())
                .fullName(saved.getFullName())
                .email(saved.getEmail())
                .role(saved.getRole())
                .createdAt(saved.getCreatedAt())
                .build();
        return ResponseEntity.ok(ApiResponse.success("New cook account created successfully", res));
    }

    @GetMapping("/cook-salaries")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getCookSalaries() {
        List<Map<String, Object>> list = salaryRepository.findAllByOrderBySalaryMonthDescIdDesc()
                .stream()
                .map(this::mapSalary)
                .toList();
        return ResponseEntity.ok(ApiResponse.success("Cook salaries retrieved", list));
    }

    @PostMapping("/cook-salaries")
    @Transactional
    public ResponseEntity<ApiResponse<Map<String, Object>>> addCookSalary(@RequestBody Map<String, Object> body) {
        Long cookId = Long.valueOf(String.valueOf(body.get("cookId")));
        String salaryMonth = String.valueOf(body.getOrDefault("salaryMonth", "")).trim();
        BigDecimal baseSalary = new BigDecimal(String.valueOf(body.getOrDefault("baseSalary", "0")));
        BigDecimal bonus = new BigDecimal(String.valueOf(body.getOrDefault("bonus", "0")));
        String notes = body.get("notes") != null ? String.valueOf(body.get("notes")).trim() : "";

        if (salaryMonth.isEmpty()) throw new BadRequestException("Salary month is required (e.g. 2026-11)");
        if (baseSalary.compareTo(BigDecimal.ZERO) <= 0) throw new BadRequestException("Base salary must be greater than 0");

        User cook = userRepository.findById(cookId)
                .orElseThrow(() -> new ResourceNotFoundException("Cook not found"));

        CookSalary s = new CookSalary();
        s.setCook(cook);
        s.setSalaryMonth(salaryMonth);
        s.setBaseSalary(baseSalary);
        s.setBonus(bonus);
        s.setTotalSalary(baseSalary.add(bonus));
        s.setStatus("PENDING");
        s.setNotes(notes);
        CookSalary saved = salaryRepository.save(s);

        return ResponseEntity.ok(ApiResponse.success("Monthly salary record created", mapSalary(saved)));
    }

    @PutMapping("/cook-salaries/{id}/pay")
    @Transactional
    public ResponseEntity<ApiResponse<Map<String, Object>>> markSalaryPaid(@PathVariable Long id) {
        CookSalary s = salaryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Salary record not found"));
        s.setStatus("PAID");
        s.setPaidAt(LocalDateTime.now());
        CookSalary saved = salaryRepository.save(s);
        return ResponseEntity.ok(ApiResponse.success("Salary marked as PAID", mapSalary(saved)));
    }

    @DeleteMapping("/cook-salaries/{id}")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> deleteSalary(@PathVariable Long id) {
        salaryRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Salary record deleted", null));
    }

    @GetMapping("/invoices")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getRecentInvoices() {
        List<Order> orders = orderRepository.findByStatusOrderByCreatedAtDesc(OrderStatus.SUCCESS);
        List<Map<String, Object>> list = orders.stream()
                .limit(30)
                .map(o -> {
                    String desc = o.getItems().stream()
                            .map(i -> i.getQuantity() + "x " + i.getName())
                            .collect(Collectors.joining(", "));
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("orderId", o.getId());
                    m.put("customerName", o.getUser() != null ? o.getUser().getFullName() : "Guest");
                    m.put("description", desc.isEmpty() ? "Food Order" : desc);
                    m.put("amount", o.getTotal());
                    m.put("paymentMethod", o.getPaymentMethod() != null ? o.getPaymentMethod() : "RAZORPAY");
                    m.put("kitchenStatus", o.getKitchenStatus() != null ? o.getKitchenStatus() : "COOKING");
                    m.put("date", o.getCreatedAt());
                    return m;
                })
                .toList();
        return ResponseEntity.ok(ApiResponse.success("Invoices retrieved", list));
    }

    private Map<String, Object> mapSalary(CookSalary s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", s.getId());
        m.put("cookId", s.getCook().getId());
        m.put("cookName", s.getCook().getFullName());
        m.put("cookUsername", s.getCook().getUsername());
        m.put("salaryMonth", s.getSalaryMonth());
        m.put("baseSalary", s.getBaseSalary());
        m.put("bonus", s.getBonus());
        m.put("totalSalary", s.getTotalSalary());
        m.put("status", s.getStatus());
        m.put("paidAt", s.getPaidAt());
        m.put("notes", s.getNotes() != null ? s.getNotes() : "");
        return m;
    }
}
