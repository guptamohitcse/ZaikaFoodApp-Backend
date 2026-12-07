package com.foodapp.admin.controller;

import com.foodapp.admin.dto.CreateAdminRequest;
import com.foodapp.admin.dto.ProductCreateRequest;
import com.foodapp.admin.dto.ReportResponse;
import com.foodapp.admin.dto.UserUpdateRequest;
import com.foodapp.admin.service.AdminService;
import com.foodapp.auth.dto.UserResponse;
import com.foodapp.common.ApiResponse;
import com.foodapp.product.dto.ProductResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminOperationsController {

    private final AdminService adminService;

    public AdminOperationsController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/products")
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @Valid @RequestBody ProductCreateRequest request) {
        ProductResponse res = adminService.createProduct(request);
        return ResponseEntity.ok(ApiResponse.success("Product created successfully", res));
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        adminService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.success("Product marked inactive", null));
    }

    @GetMapping("/products")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getAllProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category) {
        List<ProductResponse> list = adminService.getAllProducts(search, category);
        return ResponseEntity.ok(ApiResponse.success("Products retrieved", list));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserDetails(@PathVariable Long id) {
        UserResponse res = adminService.getUserDetails(id);
        return ResponseEntity.ok(ApiResponse.success("User details retrieved", res));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request) {
        UserResponse res = adminService.updateUser(id, request);
        return ResponseEntity.ok(ApiResponse.success("User updated successfully", res));
    }

    @GetMapping("/reports/{type}")
    public ResponseEntity<ApiResponse<ReportResponse>> getReport(@PathVariable String type) {
        ReportResponse res = adminService.getReport(type);
        return ResponseEntity.ok(ApiResponse.success("Report generated", res));
    }

    @PostMapping("/users/create-admin")
    public ResponseEntity<ApiResponse<UserResponse>> createAdmin(@Valid @RequestBody CreateAdminRequest request) {
        UserResponse res = adminService.createAdmin(request);
        return ResponseEntity.ok(ApiResponse.success("New admin created successfully", res));
    }
}
