package com.foodapp.auth.controller;

import com.foodapp.auth.dto.AuthDtos.*;
import com.foodapp.auth.entity.User;
import com.foodapp.auth.repository.UserRepository;
import com.foodapp.auth.service.ZaikaAuthService;
import com.foodapp.common.ApiResponse;
import com.foodapp.common.exception.UnauthorizedException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/2fa")
@Tag(name = "Two-Factor Authentication", description = "Setup, confirm, disable, and regenerate backup codes for TOTP 2FA.")
public class TwoFactorController {

    private final ZaikaAuthService zaikaAuthService;
    private final UserRepository userRepository;

    public TwoFactorController(ZaikaAuthService zaikaAuthService, UserRepository userRepository) {
        this.zaikaAuthService = zaikaAuthService;
        this.userRepository = userRepository;
    }

    @PostMapping("/setup")
    @Operation(summary = "Generate encrypted TOTP secret and otpauth URI")
    public ResponseEntity<ApiResponse<TotpSetupResponse>> setup(
            @Valid @RequestBody TotpSetupRequest request,
            Authentication authentication
    ) {
        User user = requireUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(200, "2FA setup initialized.", zaikaAuthService.setupTotp(user, request)));
    }

    @PostMapping("/confirm")
    @Operation(summary = "Confirm TOTP code, enable 2FA, and return 10 single-use backup codes")
    public ResponseEntity<ApiResponse<BackupCodesResponse>> confirm(
            @Valid @RequestBody TotpConfirmRequest request,
            Authentication authentication
    ) {
        User user = requireUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(200, "Two-factor authentication enabled.", zaikaAuthService.confirmTotp(user, request)));
    }

    @PostMapping("/disable")
    @Operation(summary = "Disable 2FA and revoke trusted devices")
    public ResponseEntity<ApiResponse<Void>> disable(
            @Valid @RequestBody TotpDisableRequest request,
            Authentication authentication
    ) {
        User user = requireUser(authentication);
        zaikaAuthService.disableTotp(user, request);
        return ResponseEntity.ok(ApiResponse.success(200, "Two-factor authentication disabled.", null));
    }

    @PostMapping("/backup-codes/regenerate")
    @Operation(summary = "Regenerate 10 single-use backup codes (invalidates previous)")
    public ResponseEntity<ApiResponse<BackupCodesResponse>> regenerateBackupCodes(
            @Valid @RequestBody TotpConfirmRequest request,
            Authentication authentication
    ) {
        User user = requireUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(200, "Backup codes regenerated.", zaikaAuthService.regenerateBackupCodes(user, request)));
    }

    private User requireUser(Authentication auth) {
        if (auth == null || auth.getName() == null) throw new UnauthorizedException("Authentication required.");
        return userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new UnauthorizedException("User not found."));
    }
}
