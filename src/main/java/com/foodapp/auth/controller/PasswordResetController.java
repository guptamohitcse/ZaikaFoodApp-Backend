package com.foodapp.auth.controller;

import com.foodapp.auth.entity.PasswordResetOtp;
import com.foodapp.auth.entity.User;
import com.foodapp.auth.repository.PasswordResetOtpRepository;
import com.foodapp.auth.repository.UserRepository;
import com.foodapp.common.ApiResponse;
import com.foodapp.common.exception.BadRequestException;
import com.foodapp.common.exception.ResourceNotFoundException;
import com.foodapp.common.service.EmailService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/auth/legacy")
public class PasswordResetController {

    private final UserRepository userRepository;
    private final PasswordResetOtpRepository otpRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final SecureRandom random = new SecureRandom();

    public PasswordResetController(UserRepository userRepository, PasswordResetOtpRepository otpRepository,
                                   PasswordEncoder passwordEncoder, EmailService emailService) {
        this.userRepository = userRepository;
        this.otpRepository = otpRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    @PostMapping("/forgot-password")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> forgotPassword(@RequestBody Map<String, String> body) {
        String email = body.getOrDefault("email", "").trim().toLowerCase();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("No account found with email: " + email));

        String otp = String.valueOf(100000 + random.nextInt(900000));
        otpRepository.save(new PasswordResetOtp(email, otp, LocalDateTime.now().plusMinutes(10)));
        emailService.sendOtpEmail(email, user.getFullName(), otp);

        return ResponseEntity.ok(ApiResponse.success("6-digit OTP sent to " + email, null));
    }

    @PostMapping("/reset-password")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> resetPassword(@RequestBody Map<String, String> body) {
        String email = body.getOrDefault("email", "").trim().toLowerCase();
        String otp = body.getOrDefault("otp", "").trim();
        String newPassword = body.getOrDefault("newPassword", "");

        if (newPassword.length() < 6) {
            throw new BadRequestException("Password must be at least 6 characters");
        }

        PasswordResetOtp record = otpRepository.findTopByEmailAndUsedFalseOrderByIdDesc(email)
                .orElseThrow(() -> new BadRequestException("No active OTP found. Please request a new one."));

        if (record.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("OTP has expired. Please request a new one.");
        }
        if (!record.getOtpCode().equals(otp)) {
            throw new BadRequestException("Invalid OTP code");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        record.setUsed(true);
        otpRepository.save(record);

        return ResponseEntity.ok(ApiResponse.success("Password reset successfully! Please sign in.", null));
    }
}
