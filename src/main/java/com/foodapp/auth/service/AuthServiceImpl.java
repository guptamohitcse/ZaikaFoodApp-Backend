package com.foodapp.auth.service;

import com.foodapp.auth.dto.LoginRequest;
import com.foodapp.auth.dto.RegisterRequest;
import com.foodapp.auth.dto.UserResponse;
import com.foodapp.auth.entity.Role;
import com.foodapp.auth.entity.Token;
import com.foodapp.auth.entity.User;
import com.foodapp.auth.repository.TokenRepository;
import com.foodapp.auth.repository.UserRepository;
import com.foodapp.common.exception.ConflictException;
import com.foodapp.common.exception.ResourceNotFoundException;
import com.foodapp.common.exception.UnauthorizedException;
import com.foodapp.common.service.EmailService;
import com.foodapp.security.JwtUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;

    @Value("${app.cookie.secure:false}")
    private boolean cookieSecure;

    public AuthServiceImpl(UserRepository userRepository, TokenRepository tokenRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil, EmailService emailService) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.emailService = emailService;
    }

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        String trimmedUsername = request.getUsername().trim();
        String trimmedEmail = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByUsername(trimmedUsername)) {
            throw new ConflictException("Username already taken");
        }

        if (userRepository.existsByEmail(trimmedEmail)) {
            throw new ConflictException("Email already registered");
        }

        User user = User.builder()
                .username(trimmedUsername)
                .fullName(request.getFullName().trim())
                .email(trimmedEmail)
                .phone(request.getPhone() != null && !request.getPhone().isBlank() ? request.getPhone().trim() : null)
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.CUSTOMER)
                .build();

        User savedUser = userRepository.save(user);
        log.info("Registered new user with id: {} and role: CUSTOMER", savedUser.getId());
        emailService.sendRegistrationEmails(savedUser);
        return mapToUserResponse(savedUser);
    }

    @Override
    @Transactional
    public UserResponse login(LoginRequest request, HttpServletResponse response) {
        String identifier = request.getIdentifier().trim();
        User user = userRepository.findByUsernameOrEmail(identifier, identifier.toLowerCase())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
        long maxAgeSeconds = jwtUtil.getExpirationMs() / 1000;

        Token tokenEntity = Token.builder()
                .token(token)
                .userId(user.getId())
                .expiresAt(LocalDateTime.now().plusSeconds(maxAgeSeconds))
                .build();
        tokenRepository.save(tokenEntity);

        ResponseCookie cookie = ResponseCookie.from("authToken", token)
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(maxAgeSeconds)
                .sameSite(cookieSecure ? "None" : "Lax")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        log.info("User logged in successfully: {}", user.getUsername());
        return mapToUserResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));
        return mapToUserResponse(user);
    }

    @Override
    @Transactional
    public void logout(String token, HttpServletResponse response) {
        if (token != null && !token.isBlank()) {
            tokenRepository.findByToken(token).ifPresent(tokenRepository::delete);
        }

        ResponseCookie cookie = ResponseCookie.from("authToken", "")
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(0)
                .sameSite(cookieSecure ? "None" : "Lax")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        SecurityContextHolder.clearContext();
        log.info("User logged out successfully and session invalidated.");
    }

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .houseNumber(user.getHouseNumber())
                .city(user.getCity())
                .state(user.getState())
                .pincode(user.getPincode())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
