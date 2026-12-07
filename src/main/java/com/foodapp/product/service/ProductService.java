package com.foodapp.product.service;

import com.foodapp.product.dto.ProductListResponse;
import java.util.List;

public interface ProductService {
    List<String> getAllCategoryNames();
    ProductListResponse getProducts(String categoryName, String username);
}
