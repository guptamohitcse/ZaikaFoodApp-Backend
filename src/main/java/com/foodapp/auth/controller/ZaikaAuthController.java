package com.foodapp.auth.controller;

import com.foodapp.auth.dto.AuthDtos.*;
import com.foodapp.auth.dto.LoginRequest;
import com.foodapp.auth.entity.User;
import com.foodapp.auth.repository.UserRepository;
import com.foodapp.auth.service.ZaikaAuthService;
import com.foodapp.common.ApiResponse;
import com.foodapp.common.exception.UnauthorizedException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Zaika Auth V2", description = "OTP registration, password reset, Google OAuth, 2FA, and rotating refresh sessions.")
public class ZaikaAuthController {

    private final ZaikaAuthService zaikaAuthService;
    private final UserRepository userRepository;

    public ZaikaAuthController(ZaikaAuthService zaikaAuthService, UserRepository userRepository) {
        this.zaikaAuthService = zaikaAuthService;
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new account and dispatch 6-digit verification OTP")
    public ResponseEntity<ApiResponse<Map<String, Object>>> register(
            @Valid @RequestBody RegisterV2Request request,
            HttpServletRequest httpReq
    ) {
        Map<String, Object> result = zaikaAuthService.registerWithOtp(request, httpReq.getRemoteAddr());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(HttpStatus.CREATED.value(), "Verification code sent to your email.", result));
    }

    @PostMapping("/verify-otp")
    @Operation(summary = "Verify registration OTP, activate account, and issue session tokens")
    public ResponseEntity<ApiResponse<AuthTokenResponse>> verifyOtp(
            @Valid @RequestBody VerifyOtpRequest request,
            HttpServletRequest httpReq,
            HttpServletResponse httpRes
    ) {
        AuthTokenResponse res = zaikaAuthService.verifyRegistrationOtp(request, httpReq, httpRes);
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(), "Email verified successfully.", res));
    }

    @PostMapping("/resend-otp")
    @Operation(summary = "Resend verification or reset OTP (max 3 per hour)")
    public ResponseEntity<ApiResponse<Void>> resendOtp(
            @Valid @RequestBody ResendOtpRequest request,
            HttpServletRequest httpReq
    ) {
        zaikaAuthService.resendOtp(request, httpReq.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(), "If an account exists, a new code was sent.", null));
    }

    @PostMapping("/v2/login")
    @Operation(summary = "Sign in with email/username & password (supports 2FA & rotating refresh cookie)")
    public ResponseEntity<ApiResponse<AuthTokenResponse>> loginV2(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpReq,
            HttpServletResponse httpRes
    ) {
        AuthTokenResponse res = zaikaAuthService.loginV2(request, httpReq, httpRes);
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(),
                res.mfaRequired() ? "Two-factor verification required." : "Login successful.", res));
    }

    @PostMapping("/google")
    @Operation(summary = "Verify Google ID token and sign in or link account")
    public ResponseEntity<ApiResponse<AuthTokenResponse>> googleLogin(
            @Valid @RequestBody GoogleAuthRequest request,
            HttpServletRequest httpReq,
            HttpServletResponse httpRes
    ) {
        AuthTokenResponse res = zaikaAuthService.googleLogin(request, httpReq, httpRes);
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(),
                res.mfaRequired() ? "Two-factor verification required." : "Signed in with Google.", res));
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Request password reset OTP (generic non-enumerating response)")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request,
            HttpServletRequest httpReq
    ) {
        zaikaAuthService.forgotPassword(request, httpReq.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(), "If an account exists, we have sent a code.", null));
    }

    @PostMapping("/verify-reset-otp")
    @Operation(summary = "Verify reset OTP and receive a 10-minute single-use reset token")
    public ResponseEntity<ApiResponse<Map<String, String>>> verifyResetOtp(@Valid @RequestBody VerifyResetOtpRequest request) {
        Map<String, String> data = zaikaAuthService.verifyResetOtp(request);
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(), "Code verified.", data));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Set new password using single-use reset token")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@Valid @RequestBody ResetPasswordV2Request request) {
        zaikaAuthService.resetPassword(request);
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(), "Password updated successfully.", null));
    }

    @PostMapping("/2fa/verify")
    @Operation(summary = "Complete 2FA login using TOTP, backup code, or email OTP")
    public ResponseEntity<ApiResponse<AuthTokenResponse>> verify2fa(
            @Valid @RequestBody Verify2faRequest request,
            HttpServletRequest httpReq,
            HttpServletResponse httpRes
    ) {
        AuthTokenResponse res = zaikaAuthService.verify2faLogin(request, httpReq, httpRes);
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(), "Two-factor authentication verified.", res));
    }

    @PostMapping("/2fa/email-otp")
    @Operation(summary = "Send fallback 2FA OTP to email during login")
    public ResponseEntity<ApiResponse<Void>> sendEmail2faOtp(
            @Valid @RequestBody Email2faRequest request,
            HttpServletRequest httpReq
    ) {
        zaikaAuthService.sendEmail2faOtp(request, httpReq.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(), "Verification code sent to your email.", null));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rotate refresh cookie and issue a fresh 15-min access token")
    public ResponseEntity<ApiResponse<AuthTokenResponse>> refresh(
            HttpServletRequest httpReq,
            HttpServletResponse httpRes
    ) {
        AuthTokenResponse res = zaikaAuthService.refreshAccessToken(httpReq, httpRes);
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(), "Token refreshed.", res));
    }

    @GetMapping("/sessions")
    @Operation(summary = "List active refresh sessions for current user")
    public ResponseEntity<ApiResponse<List<SessionDto>>> listSessions(Authentication authentication) {
        User user = requireUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(200, "Active sessions retrieved.", zaikaAuthService.listActiveSessions(user.getId())));
    }

    @DeleteMapping("/sessions/{id}")
    @Operation(summary = "Revoke a single device session")
    public ResponseEntity<ApiResponse<Void>> revokeSession(@PathVariable Long id, Authentication authentication) {
        User user = requireUser(authentication);
        zaikaAuthService.revokeSession(user.getId(), id);
        return ResponseEntity.ok(ApiResponse.success(200, "Session revoked.", null));
    }

    @PostMapping("/logout-everywhere")
    @Operation(summary = "Revoke all refresh tokens and trusted devices")
    public ResponseEntity<ApiResponse<Void>> logoutEverywhere(Authentication authentication, HttpServletResponse httpRes) {
        User user = requireUser(authentication);
        zaikaAuthService.logoutEverywhere(user.getId(), httpRes);
        return ResponseEntity.ok(ApiResponse.success(200, "Signed out from all devices.", null));
    }

    @GetMapping("/connected-accounts")
    @Operation(summary = "List linked OAuth providers")
    public ResponseEntity<ApiResponse<List<ConnectedAccountDto>>> connectedAccounts(Authentication authentication) {
        User user = requireUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(200, "Connected accounts retrieved.", zaikaAuthService.listConnectedAccounts(user.getId())));
    }

    @DeleteMapping("/connected-accounts/google")
    @Operation(summary = "Unlink Google account (requires password set)")
    public ResponseEntity<ApiResponse<Void>> unlinkGoogle(Authentication authentication) {
        User user = requireUser(authentication);
        zaikaAuthService.unlinkGoogleAccount(user);
        return ResponseEntity.ok(ApiResponse.success(200, "Google account unlinked.", null));
    }

    private User requireUser(Authentication auth) {
        if (auth == null || auth.getName() == null) throw new UnauthorizedException("Authentication required.");
        return userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new UnauthorizedException("User not found."));
    }
}
