package com.foodapp.auth.service;

import com.foodapp.auth.dto.LoginRequest;
import com.foodapp.auth.dto.RegisterRequest;
import com.foodapp.auth.dto.UserResponse;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {

    UserResponse register(RegisterRequest request);

    UserResponse login(LoginRequest request, HttpServletResponse response);

    UserResponse getCurrentUser(String username);

    void logout(String token, HttpServletResponse response);
}
