package com.foodapp.auth.dto;

import com.foodapp.auth.entity.Role;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;
import java.util.List;

public final class AuthDtos {
    private AuthDtos() {}

    public record RegisterV2Request(
            @NotBlank @Size(min = 2, max = 100) String fullName,
            @NotBlank @Email String email,
            @Pattern(regexp = "^(\\+91)?[0-9\\s\\-]{7,15}$", message = "Invalid phone number") String phone,
            @NotBlank @Size(min = 8, max = 100)
            @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$", message = "Password must contain uppercase, lowercase, and a number")
            String password,
            @AssertTrue(message = "You must accept the terms") boolean acceptTerms
    ) {}

    public record VerifyOtpRequest(
            @NotBlank @Email String email,
            @NotBlank @Pattern(regexp = "^\\d{6}$", message = "Enter a 6-digit code") String code
    ) {}

    public record ResendOtpRequest(
            @NotBlank @Email String email,
            String purpose
    ) {}

    public record ForgotPasswordRequest(
            @NotBlank @Email String email
    ) {}

    public record VerifyResetOtpRequest(
            @NotBlank @Email String email,
            @NotBlank @Pattern(regexp = "^\\d{6}$") String code
    ) {}

    public record ResetPasswordV2Request(
            @NotBlank String resetToken,
            @NotBlank @Size(min = 8, max = 100)
            @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$", message = "Password must contain uppercase, lowercase, and a number")
            String newPassword
    ) {}

    public record GoogleAuthRequest(
            @NotBlank String credential
    ) {}

    public record Verify2faRequest(
            @NotBlank String mfaToken,
            @NotBlank String code,
            boolean trustDevice
    ) {}

    public record Email2faRequest(
            @NotBlank String mfaToken
    ) {}

    public record TotpSetupRequest(
            String currentPassword,
            String googleCredential
    ) {}

    public record TotpConfirmRequest(
            @NotBlank @Pattern(regexp = "^\\d{6}$") String code
    ) {}

    public record TotpDisableRequest(
            String currentPassword,
            String googleCredential,
            @NotBlank String code
    ) {}

    public record AuthTokenResponse(
            String accessToken,
            boolean mfaRequired,
            String mfaToken,
            UserSummary user
    ) {}

    public record UserSummary(
            Long id,
            String username,
            String fullName,
            String email,
            String phone,
            Role role,
            boolean emailVerified,
            boolean twoFactorEnabled,
            boolean hasPassword,
            String avatarUrl
    ) {}

    public record TotpSetupResponse(
            String otpauthUri,
            String manualSecret
    ) {}

    public record BackupCodesResponse(
            List<String> backupCodes
    ) {}

    public record SessionDto(
            Long id,
            String userAgent,
            String ip,
            LocalDateTime createdAt,
            LocalDateTime expiresAt
    ) {}

    public record ConnectedAccountDto(
            String provider,
            String email,
            LocalDateTime linkedAt
    ) {}
}
