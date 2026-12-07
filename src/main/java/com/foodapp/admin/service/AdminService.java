package com.foodapp.admin.service;

import com.foodapp.admin.dto.CreateAdminRequest;
import com.foodapp.admin.dto.ProductCreateRequest;
import com.foodapp.admin.dto.ReportResponse;
import com.foodapp.admin.dto.UserUpdateRequest;
import com.foodapp.auth.dto.UserResponse;
import com.foodapp.product.dto.ProductResponse;

import java.util.List;

public interface AdminService {
    ProductResponse createProduct(ProductCreateRequest request);
    void deleteProduct(Long id);
    List<ProductResponse> getAllProducts(String search, String category);

    UserResponse getUserDetails(Long id);
    UserResponse updateUser(Long id, UserUpdateRequest request);
    UserResponse createAdmin(CreateAdminRequest request);

    ReportResponse getReport(String type);
}
