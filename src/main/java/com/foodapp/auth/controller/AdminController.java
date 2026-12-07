package com.foodapp.auth.controller;

import com.foodapp.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@Tag(name = "Admin Operations", description = "Endpoints restricted exclusively to ADMIN users.")
public class AdminController {

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Retrieve administrative summary statistics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAdminDashboard(Authentication authentication) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("adminUser", authentication.getName());
        stats.put("status", "ACTIVE");
        stats.put("systemHealth", "OPTIMAL");
        stats.put("role", "ADMIN");
        return ResponseEntity.ok(ApiResponse.success(200, "Admin dashboard accessed successfully", stats));
    }
}
