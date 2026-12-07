package com.foodapp.product.dto;

import java.util.List;

public class ProductListResponse {
    private String username;
    private List<ProductResponse> products;

    public ProductListResponse() {}

    public ProductListResponse(String username, List<ProductResponse> products) {
        this.username = username;
        this.products = products;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public List<ProductResponse> getProducts() { return products; }
    public void setProducts(List<ProductResponse> products) { this.products = products; }
}
