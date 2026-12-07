package com.foodapp.auth.service;

import com.foodapp.auth.dto.AuthDtos.*;
import com.foodapp.auth.dto.LoginRequest;
import com.foodapp.auth.entity.*;
import com.foodapp.auth.repository.*;
import com.foodapp.common.exception.BadRequestException;
import com.foodapp.common.exception.ConflictException;
import com.foodapp.common.exception.UnauthorizedException;
import com.foodapp.common.service.ZaikaEmailService;
import com.foodapp.security.CryptoUtil;
import com.foodapp.security.JwtUtil;
import com.foodapp.security.RateLimitService;
import com.foodapp.security.TotpUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ZaikaAuthService {

    private static final Logger log = LoggerFactory.getLogger(ZaikaAuthService.class);
    private static final String REFRESH_COOKIE = "refreshToken";
    private static final String TRUSTED_DEVICE_COOKIE = "zaika_td";

    private final UserRepository userRepository;
    private final OtpTokenRepository otpTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final OAuthAccountRepository oauthAccountRepository;
    private final UserTotpRepository userTotpRepository;
    private final BackupCodeRepository backupCodeRepository;
    private final TrustedDeviceRepository trustedDeviceRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final ZaikaEmailService emailService;
    private final GoogleTokenVerifierService googleTokenVerifier;
    private final RateLimitService rateLimitService;

    private final String otpHmacSecret;
    private final String totpEncryptionKey;
    private final boolean cookieSecure;
    private final long refreshExpirationMs;

    private final Map<String, Integer> mfaAttemptMap = new ConcurrentHashMap<>();

    public ZaikaAuthService(
            UserRepository userRepository,
            OtpTokenRepository otpTokenRepository,
            PasswordResetTokenRepository passwordResetTokenRepository,
            RefreshTokenRepository refreshTokenRepository,
            OAuthAccountRepository oauthAccountRepository,
            UserTotpRepository userTotpRepository,
            BackupCodeRepository backupCodeRepository,
            TrustedDeviceRepository trustedDeviceRepository,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil,
            ZaikaEmailService emailService,
            GoogleTokenVerifierService googleTokenVerifier,
            RateLimitService rateLimitService,
            @Value("${app.auth.otp-hmac-secret}") String otpHmacSecret,
            @Value("${app.auth.totp-encryption-key}") String totpEncryptionKey,
            @Value("${app.cookie.secure:false}") boolean cookieSecure,
            @Value("${app.jwt.refresh-expiration-ms:604800000}") long refreshExpirationMs
    ) {
        this.userRepository = userRepository;
        this.otpTokenRepository = otpTokenRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.oauthAccountRepository = oauthAccountRepository;
        this.userTotpRepository = userTotpRepository;
        this.backupCodeRepository = backupCodeRepository;
        this.trustedDeviceRepository = trustedDeviceRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.emailService = emailService;
        this.googleTokenVerifier = googleTokenVerifier;
        this.rateLimitService = rateLimitService;
        this.otpHmacSecret = otpHmacSecret;
        this.totpEncryptionKey = totpEncryptionKey;
        this.cookieSecure = cookieSecure;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    @Transactional
    public Map<String, Object> registerWithOtp(RegisterV2Request req, String clientIp) {
        String email = req.email().trim().toLowerCase();
        rateLimitService.checkRateLimit("reg:ip:" + clientIp, 10, Duration.ofMinutes(15));

        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("An account with this email already exists.");
        }

        String baseUsername = email.split("@")[0].replaceAll("[^a-zA-Z0-9_]", "");
        if (baseUsername.length() < 3) baseUsername = "zaika_" + baseUsername;
        String username = baseUsername;
        int suffix = 1;
        while (userRepository.existsByUsername(username)) {
            username = baseUsername + suffix++;
        }

        User user = User.builder()
                .username(username)
                .fullName(req.fullName().trim())
                .email(email)
                .phone(req.phone() != null ? req.phone().trim() : null)
                .password(passwordEncoder.encode(req.password()))
                .role(Role.CUSTOMER)
                .status(UserStatus.PENDING_VERIFICATION)
                .emailVerified(false)
                .twoFactorEnabled(false)
                .build();
        user = userRepository.save(user);

        issueOtp(user, OtpPurpose.REGISTER, "Verify your Zaika account",
                "Enter this 6-digit code to activate your Zaika account.");

        return Map.of("email", email, "verificationRequired", true);
    }

    @Transactional
    public AuthTokenResponse verifyRegistrationOtp(VerifyOtpRequest req, HttpServletRequest httpReq, HttpServletResponse httpRes) {
        String email = req.email().trim().toLowerCase();
        rateLimitService.checkRateLimit("otp:verify:" + email, 10, Duration.ofMinutes(10));

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("Invalid or expired verification code."));

        verifyOtpInternal(user.getId(), OtpPurpose.REGISTER, req.code());

        user.setStatus(UserStatus.ACTIVE);
        user.setEmailVerified(true);
        userRepository.save(user);

        return issueSessionTokens(user, httpReq, httpRes);
    }

    @Transactional
    public void resendOtp(ResendOtpRequest req, String clientIp) {
        String email = req.email().trim().toLowerCase();
        rateLimitService.checkRateLimit("otp:resend:" + clientIp, 8, Duration.ofMinutes(15));

        Optional<User> optUser = userRepository.findByEmail(email);
        if (optUser.isEmpty()) {
            return; // Generic no-enumeration behavior
        }
        User user = optUser.get();
        OtpPurpose purpose = "RESET_PASSWORD".equalsIgnoreCase(req.purpose())
                ? OtpPurpose.RESET_PASSWORD
                : OtpPurpose.REGISTER;

        long recentCount = otpTokenRepository.countByUserIdAndPurposeAndCreatedAtAfter(
                user.getId(), purpose, LocalDateTime.now().minusHours(1));
        if (recentCount >= 3) {
            throw new BadRequestException("Maximum 3 OTP resends per hour reached. Please try again later.");
        }

        issueOtp(user, purpose,
                purpose == OtpPurpose.RESET_PASSWORD ? "Reset your Zaika password" : "Verify your Zaika account",
                "Use this new 6-digit verification code.");
    }

    @Transactional
    public AuthTokenResponse loginV2(LoginRequest req, HttpServletRequest httpReq, HttpServletResponse httpRes) {
        String ip = extractIp(httpReq);
        String identifier = req.getIdentifier().trim().toLowerCase();
        rateLimitService.checkRateLimit("login:ip:" + ip, 15, Duration.ofMinutes(5));
        rateLimitService.checkLockout("login:acct:" + identifier);

        Optional<User> optUser = userRepository.findByEmail(identifier)
                .or(() -> userRepository.findByUsername(req.getIdentifier().trim()));

        if (optUser.isEmpty() || optUser.get().getPassword() == null
                || !passwordEncoder.matches(req.getPassword(), optUser.get().getPassword())) {
            rateLimitService.recordFailure("login:acct:" + identifier);
            throw new UnauthorizedException("Incorrect email or password");
        }

        User user = optUser.get();
        if (user.getStatus() == UserStatus.BLOCKED) {
            throw new UnauthorizedException("Your account has been suspended. Contact support.");
        }
        if (user.getStatus() == UserStatus.PENDING_VERIFICATION) {
            throw new BadRequestException("EMAIL_NOT_VERIFIED: Please verify your email before signing in.");
        }

        rateLimitService.clearFailures("login:acct:" + identifier);

        if (user.isTwoFactorEnabled() && !hasValidTrustedDevice(user.getId(), httpReq)) {
            String mfaToken = jwtUtil.generateMfaToken(user.getUsername());
            return new AuthTokenResponse(null, true, mfaToken, null);
        }

        return issueSessionTokens(user, httpReq, httpRes);
    }

    @Transactional
    public AuthTokenResponse googleLogin(GoogleAuthRequest req, HttpServletRequest httpReq, HttpServletResponse httpRes) {
        rateLimitService.checkRateLimit("google:ip:" + extractIp(httpReq), 15, Duration.ofMinutes(5));
        GoogleTokenVerifierService.GoogleUserPayload payload = googleTokenVerifier.verify(req.credential());

        Optional<OAuthAccount> existingOAuth = oauthAccountRepository.findByProviderAndProviderUserId("GOOGLE", payload.sub());
        User user;
        if (existingOAuth.isPresent()) {
            user = userRepository.findById(existingOAuth.get().getUserId())
                    .orElseThrow(() -> new UnauthorizedException("Linked account not found."));
        } else {
            Optional<User> byEmail = userRepository.findByEmail(payload.email());
            if (byEmail.isPresent()) {
                user = byEmail.get();
                if (user.getStatus() == UserStatus.PENDING_VERIFICATION) {
                    user.setStatus(UserStatus.ACTIVE);
                    user.setEmailVerified(true);
                }
                if (user.getAvatarUrl() == null && payload.avatarUrl() != null) {
                    user.setAvatarUrl(payload.avatarUrl());
                }
                user = userRepository.save(user);
            } else {
                String baseUsername = payload.email().split("@")[0].replaceAll("[^a-zA-Z0-9_]", "");
                if (baseUsername.length() < 3) baseUsername = "zaika_" + baseUsername;
                String username = baseUsername;
                int idx = 1;
                while (userRepository.existsByUsername(username)) {
                    username = baseUsername + idx++;
                }
                user = User.builder()
                        .username(username)
                        .fullName(payload.fullName())
                        .email(payload.email())
                        .password(null) // Google-only account
                        .role(Role.CUSTOMER)
                        .status(UserStatus.ACTIVE)
                        .emailVerified(true)
                        .twoFactorEnabled(false)
                        .avatarUrl(payload.avatarUrl())
                        .build();
                user = userRepository.save(user);
            }
            OAuthAccount oa = new OAuthAccount();
            oa.setUserId(user.getId());
            oa.setProvider("GOOGLE");
            oa.setProviderUserId(payload.sub());
            oa.setEmail(payload.email());
            oauthAccountRepository.save(oa);
        }

        if (user.getStatus() == UserStatus.BLOCKED) {
            throw new UnauthorizedException("Your account has been suspended.");
        }

        if (user.isTwoFactorEnabled() && !hasValidTrustedDevice(user.getId(), httpReq)) {
            String mfaToken = jwtUtil.generateMfaToken(user.getUsername());
            return new AuthTokenResponse(null, true, mfaToken, null);
        }

        return issueSessionTokens(user, httpReq, httpRes);
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest req, String clientIp) {
        rateLimitService.checkRateLimit("fp:ip:" + clientIp, 8, Duration.ofMinutes(15));
        String email = req.email().trim().toLowerCase();
        userRepository.findByEmail(email).ifPresent(user -> {
            if (user.getStatus() != UserStatus.BLOCKED) {
                issueOtp(user, OtpPurpose.RESET_PASSWORD, "Reset your Zaika password",
                        "Enter this 6-digit code to reset your password.");
            }
        });
    }

    @Transactional
    public Map<String, String> verifyResetOtp(VerifyResetOtpRequest req) {
        String email = req.email().trim().toLowerCase();
        rateLimitService.checkRateLimit("fp:verify:" + email, 10, Duration.ofMinutes(10));

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("Invalid or expired reset code."));

        verifyOtpInternal(user.getId(), OtpPurpose.RESET_PASSWORD, req.code());

        String rawToken = CryptoUtil.generateRandomToken(32);
        PasswordResetToken prt = new PasswordResetToken();
        prt.setUserId(user.getId());
        prt.setTokenHash(CryptoUtil.sha256(rawToken));
        prt.setExpiresAt(LocalDateTime.now().plusMinutes(10));
        passwordResetTokenRepository.save(prt);

        return Map.of("resetToken", rawToken);
    }

    @Transactional
    public void resetPassword(ResetPasswordV2Request req) {
        String tokenHash = CryptoUtil.sha256(req.resetToken().trim());
        PasswordResetToken prt = passwordResetTokenRepository.findByTokenHashAndUsedAtIsNull(tokenHash)
                .orElseThrow(() -> new BadRequestException("Invalid or expired password reset token."));

        if (prt.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Password reset token has expired.");
        }

        User user = userRepository.findById(prt.getUserId())
                .orElseThrow(() -> new BadRequestException("Account not found."));

        user.setPassword(passwordEncoder.encode(req.newPassword()));
        if (user.getStatus() == UserStatus.PENDING_VERIFICATION) {
            user.setStatus(UserStatus.ACTIVE);
            user.setEmailVerified(true);
        }
        userRepository.save(user);

        prt.setUsedAt(LocalDateTime.now());
        passwordResetTokenRepository.save(prt);

        // Revoke all refresh tokens & trusted devices; 2FA remains intact
        refreshTokenRepository.revokeAllForUser(user.getId(), LocalDateTime.now());
        trustedDeviceRepository.deleteAllByUserId(user.getId());

        emailService.sendSecurityAlert(user.getEmail(), "Password Changed",
                "Your Zaika account password was recently changed. All active sessions were signed out.");
    }

    @Transactional
    public AuthTokenResponse verify2faLogin(Verify2faRequest req, HttpServletRequest httpReq, HttpServletResponse httpRes) {
        rateLimitService.checkRateLimit("2fa:ip:" + extractIp(httpReq), 15, Duration.ofMinutes(5));
        if (!jwtUtil.validateToken(req.mfaToken()) || !"MFA_ONLY".equals(jwtUtil.extractScope(req.mfaToken()))) {
            throw new UnauthorizedException("Invalid or expired 2FA session. Please sign in again.");
        }
        String jti = jwtUtil.extractJti(req.mfaToken());
        int attempts = mfaAttemptMap.getOrDefault(jti, 0);
        if (attempts >= 5) {
            throw new UnauthorizedException("Too many failed 2FA attempts. Please sign in again.");
        }

        String username = jwtUtil.extractUsername(req.mfaToken());
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UnauthorizedException("Account not found."));

        String code = req.code().trim();
        boolean verified = false;

        // 1) Try TOTP
        if (code.matches("\\d{6}")) {
            Optional<UserTotp> totpOpt = userTotpRepository.findByUserId(user.getId());
            if (totpOpt.isPresent() && totpOpt.get().getConfirmedAt() != null) {
                UserTotp totp = totpOpt.get();
                String secret = CryptoUtil.decryptAesGcm(totp.getSecretEncrypted(), totpEncryptionKey);
                OptionalLong matchedStep = TotpUtil.verifyCode(secret, code, Instant.now().getEpochSecond(), totp.getLastUsedStep());
                if (matchedStep.isPresent()) {
                    totp.setLastUsedStep(matchedStep.getAsLong());
                    userTotpRepository.save(totp);
                    verified = true;
                }
            }
            // 2) Fallback: Email 2FA OTP
            if (!verified) {
                try {
                    verifyOtpInternal(user.getId(), OtpPurpose.LOGIN_2FA_EMAIL, code);
                    verified = true;
                } catch (BadRequestException ignored) {}
            }
        } else {
            // 3) Backup code (10 chars)
            String hashedInput = CryptoUtil.sha256(code.toUpperCase());
            List<BackupCode> codes = backupCodeRepository.findByUserIdAndUsedAtIsNull(user.getId());
            for (BackupCode bc : codes) {
                if (CryptoUtil.constantTimeEquals(bc.getCodeHash(), hashedInput)) {
                    bc.setUsedAt(LocalDateTime.now());
                    backupCodeRepository.save(bc);
                    verified = true;
                    break;
                }
            }
        }

        if (!verified) {
            mfaAttemptMap.put(jti, attempts + 1);
            throw new UnauthorizedException("Invalid authentication code.");
        }
        mfaAttemptMap.remove(jti);

        if (req.trustDevice()) {
            String rawDeviceToken = CryptoUtil.generateRandomToken(32);
            TrustedDevice td = new TrustedDevice();
            td.setUserId(user.getId());
            td.setDeviceTokenHash(CryptoUtil.sha256(rawDeviceToken));
            td.setExpiresAt(LocalDateTime.now().plusDays(30));
            td.setUserAgent(truncate(httpReq.getHeader("User-Agent"), 255));
            trustedDeviceRepository.save(td);

            ResponseCookie tdCookie = ResponseCookie.from(TRUSTED_DEVICE_COOKIE, rawDeviceToken)
                    .httpOnly(true)
                    .secure(cookieSecure)
                    .sameSite(cookieSecure ? "None" : "Lax")
                    .path("/api/auth")
                    .maxAge(Duration.ofDays(30))
                    .build();
            httpRes.addHeader(HttpHeaders.SET_COOKIE, tdCookie.toString());
        }

        return issueSessionTokens(user, httpReq, httpRes);
    }

    @Transactional
    public void sendEmail2faOtp(Email2faRequest req, String clientIp) {
        rateLimitService.checkRateLimit("2fa:email:" + clientIp, 5, Duration.ofMinutes(10));
        if (!jwtUtil.validateToken(req.mfaToken()) || !"MFA_ONLY".equals(jwtUtil.extractScope(req.mfaToken()))) {
            throw new UnauthorizedException("Invalid or expired 2FA session.");
        }
        User user = userRepository.findByUsername(jwtUtil.extractUsername(req.mfaToken()))
                .orElseThrow(() -> new UnauthorizedException("Account not found."));
        issueOtp(user, OtpPurpose.LOGIN_2FA_EMAIL, "Your Zaika 2FA sign-in code",
                "Use this 6-digit code to finish signing in.");
    }

    @Transactional
    public AuthTokenResponse refreshAccessToken(HttpServletRequest httpReq, HttpServletResponse httpRes) {
        String rawRefresh = extractCookie(httpReq, REFRESH_COOKIE);
        if (rawRefresh == null || rawRefresh.isBlank()) {
            throw new UnauthorizedException("Session expired. Please sign in again.");
        }
        String hash = CryptoUtil.sha256(rawRefresh);
        RefreshToken existing = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh session."));

        if (existing.getRevokedAt() != null) {
            // Reuse of a revoked refresh token: revoke entire family!
            refreshTokenRepository.revokeFamily(existing.getFamilyId(), LocalDateTime.now());
            clearRefreshCookie(httpRes);
            throw new UnauthorizedException("Session compromised. All devices signed out.");
        }
        if (existing.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new UnauthorizedException("Session expired. Please sign in again.");
        }

        User user = userRepository.findById(existing.getUserId())
                .orElseThrow(() -> new UnauthorizedException("User not found."));

        existing.setRevokedAt(LocalDateTime.now());
        refreshTokenRepository.save(existing);

        return issueSessionTokensWithFamily(user, existing.getFamilyId(), httpReq, httpRes);
    }

    // --- 2FA Setup & Security Settings ---

    @Transactional
    public TotpSetupResponse setupTotp(User user, TotpSetupRequest req) {
        confirmUserIdentity(user, req.currentPassword(), req.googleCredential());

        String base32Secret = TotpUtil.generateBase32Secret();
        String encrypted = CryptoUtil.encryptAesGcm(base32Secret, totpEncryptionKey);

        UserTotp totp = userTotpRepository.findByUserId(user.getId()).orElseGet(UserTotp::new);
        totp.setUserId(user.getId());
        totp.setSecretEncrypted(encrypted);
        totp.setConfirmedAt(null);
        totp.setLastUsedStep(null);
        userTotpRepository.save(totp);

        String uri = TotpUtil.buildOtpAuthUri("Zaika", user.getEmail(), base32Secret);
        return new TotpSetupResponse(uri, base32Secret);
    }

    @Transactional
    public BackupCodesResponse confirmTotp(User user, TotpConfirmRequest req) {
        UserTotp totp = userTotpRepository.findByUserId(user.getId())
                .orElseThrow(() -> new BadRequestException("2FA setup has not been started."));

        String secret = CryptoUtil.decryptAesGcm(totp.getSecretEncrypted(), totpEncryptionKey);
        OptionalLong step = TotpUtil.verifyCode(secret, req.code(), Instant.now().getEpochSecond(), null);
        if (step.isEmpty()) {
            throw new BadRequestException("Invalid authenticator code. Please try again.");
        }

        totp.setConfirmedAt(LocalDateTime.now());
        totp.setLastUsedStep(step.getAsLong());
        userTotpRepository.save(totp);

        user.setTwoFactorEnabled(true);
        userRepository.save(user);

        List<String> plainCodes = generateAndStoreBackupCodes(user.getId());
        emailService.sendSecurityAlert(user.getEmail(), "Two-Factor Authentication Enabled",
                "Two-factor authentication has been enabled on your Zaika account.");
        return new BackupCodesResponse(plainCodes);
    }

    @Transactional
    public void disableTotp(User user, TotpDisableRequest req) {
        confirmUserIdentity(user, req.currentPassword(), req.googleCredential());

        UserTotp totp = userTotpRepository.findByUserId(user.getId())
                .orElseThrow(() -> new BadRequestException("2FA is not enabled."));
        String secret = CryptoUtil.decryptAesGcm(totp.getSecretEncrypted(), totpEncryptionKey);
        if (TotpUtil.verifyCode(secret, req.code(), Instant.now().getEpochSecond(), totp.getLastUsedStep()).isEmpty()) {
            throw new BadRequestException("Invalid 2FA code.");
        }

        user.setTwoFactorEnabled(false);
        userRepository.save(user);
        userTotpRepository.deleteByUserId(user.getId());
        backupCodeRepository.deleteAllByUserId(user.getId());
        trustedDeviceRepository.deleteAllByUserId(user.getId());

        emailService.sendSecurityAlert(user.getEmail(), "Two-Factor Authentication Disabled",
                "Two-factor authentication has been disabled and trusted devices were cleared.");
    }

    @Transactional
    public BackupCodesResponse regenerateBackupCodes(User user, TotpConfirmRequest req) {
        UserTotp totp = userTotpRepository.findByUserId(user.getId())
                .orElseThrow(() -> new BadRequestException("2FA is not enabled."));
        String secret = CryptoUtil.decryptAesGcm(totp.getSecretEncrypted(), totpEncryptionKey);
        if (TotpUtil.verifyCode(secret, req.code(), Instant.now().getEpochSecond(), totp.getLastUsedStep()).isEmpty()) {
            throw new BadRequestException("Invalid authenticator code.");
        }
        List<String> plainCodes = generateAndStoreBackupCodes(user.getId());
        emailService.sendSecurityAlert(user.getEmail(), "Backup Codes Regenerated",
                "Your Zaika 2FA backup codes were regenerated. Previous codes are no longer valid.");
        return new BackupCodesResponse(plainCodes);
    }

    public List<SessionDto> listActiveSessions(Long userId) {
        return refreshTokenRepository.findByUserIdAndRevokedAtIsNullAndExpiresAtAfter(userId, LocalDateTime.now())
                .stream()
                .map(rt -> new SessionDto(rt.getId(), rt.getUserAgent(), rt.getIp(), rt.getCreatedAt(), rt.getExpiresAt()))
                .toList();
    }

    @Transactional
    public void revokeSession(Long userId, Long sessionId) {
        refreshTokenRepository.findById(sessionId).ifPresent(rt -> {
            if (rt.getUserId().equals(userId)) {
                rt.setRevokedAt(LocalDateTime.now());
                refreshTokenRepository.save(rt);
            }
        });
    }

    @Transactional
    public void logoutEverywhere(Long userId, HttpServletResponse httpRes) {
        refreshTokenRepository.revokeAllForUser(userId, LocalDateTime.now());
        trustedDeviceRepository.deleteAllByUserId(userId);
        clearRefreshCookie(httpRes);
    }

    public List<ConnectedAccountDto> listConnectedAccounts(Long userId) {
        return oauthAccountRepository.findByUserId(userId).stream()
                .map(oa -> new ConnectedAccountDto(oa.getProvider(), oa.getEmail(), oa.getCreatedAt()))
                .toList();
    }

    @Transactional
    public void unlinkGoogleAccount(User user) {
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new BadRequestException("Set a password before unlinking Google so you don't lose access.");
        }
        oauthAccountRepository.deleteByUserIdAndProvider(user.getId(), "GOOGLE");
    }

    // --- Internal Helpers ---

    private void issueOtp(User user, OtpPurpose purpose, String heading, String msg) {
        otpTokenRepository.invalidateActiveOtps(user.getId(), purpose, LocalDateTime.now());
        String code = CryptoUtil.generateSixDigitOtp();
        OtpToken token = new OtpToken();
        token.setUserId(user.getId());
        token.setPurpose(purpose);
        token.setCodeHash(CryptoUtil.hmacSha256(code, otpHmacSecret));
        token.setExpiresAt(LocalDateTime.now().plusMinutes(10));
        token.setAttempts(0);
        otpTokenRepository.save(token);

        emailService.sendOtpEmail(user.getEmail(), heading, msg, code);
    }

    private void verifyOtpInternal(Long userId, OtpPurpose purpose, String rawCode) {
        OtpToken otp = otpTokenRepository
                .findTopByUserIdAndPurposeAndConsumedAtIsNullOrderByCreatedAtDesc(userId, purpose)
                .orElseThrow(() -> new BadRequestException("Invalid or expired verification code."));

        if (otp.getExpiresAt().isBefore(LocalDateTime.now())) {
            otp.setConsumedAt(LocalDateTime.now());
            otpTokenRepository.save(otp);
            throw new BadRequestException("Verification code has expired. Request a new one.");
        }

        String candidateHash = CryptoUtil.hmacSha256(rawCode.trim(), otpHmacSecret);
        if (!CryptoUtil.constantTimeEquals(otp.getCodeHash(), candidateHash)) {
            int nextAttempts = otp.getAttempts() + 1;
            otp.setAttempts(nextAttempts);
            if (nextAttempts >= 5) {
                otp.setConsumedAt(LocalDateTime.now());
            }
            otpTokenRepository.save(otp);
            throw new BadRequestException(nextAttempts >= 5
                    ? "Too many incorrect attempts. Please request a new code."
                    : "Incorrect verification code.");
        }

        otp.setConsumedAt(LocalDateTime.now());
        otpTokenRepository.save(otp);
    }

    private AuthTokenResponse issueSessionTokens(User user, HttpServletRequest httpReq, HttpServletResponse httpRes) {
        return issueSessionTokensWithFamily(user, UUID.randomUUID().toString(), httpReq, httpRes);
    }

    private AuthTokenResponse issueSessionTokensWithFamily(User user, String familyId, HttpServletRequest httpReq, HttpServletResponse httpRes) {
        String accessToken = jwtUtil.generateAccessToken(user.getUsername(), user.getRole(), user.isTwoFactorEnabled());
        String rawRefresh = CryptoUtil.generateRandomToken(40);

        RefreshToken rt = new RefreshToken();
        rt.setUserId(user.getId());
        rt.setTokenHash(CryptoUtil.sha256(rawRefresh));
        rt.setFamilyId(familyId);
        rt.setExpiresAt(LocalDateTime.now().plus(Duration.ofMillis(refreshExpirationMs)));
        rt.setUserAgent(truncate(httpReq.getHeader("User-Agent"), 255));
        rt.setIp(extractIp(httpReq));
        refreshTokenRepository.save(rt);

        ResponseCookie refreshCookie = ResponseCookie.from(REFRESH_COOKIE, rawRefresh)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite(cookieSecure ? "None" : "Lax")
                .path("/api/auth")
                .maxAge(Duration.ofMillis(refreshExpirationMs))
                .build();
        httpRes.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());

        UserSummary summary = new UserSummary(
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                user.isEmailVerified(),
                user.isTwoFactorEnabled(),
                user.getPassword() != null && !user.getPassword().isBlank(),
                user.getAvatarUrl()
        );
        return new AuthTokenResponse(accessToken, false, null, summary);
    }

    private boolean hasValidTrustedDevice(Long userId, HttpServletRequest req) {
        String raw = extractCookie(req, TRUSTED_DEVICE_COOKIE);
        if (raw == null || raw.isBlank()) return false;
        return trustedDeviceRepository
                .findByUserIdAndDeviceTokenHashAndExpiresAtAfter(userId, CryptoUtil.sha256(raw), LocalDateTime.now())
                .isPresent();
    }

    private List<String> generateAndStoreBackupCodes(Long userId) {
        backupCodeRepository.deleteAllByUserId(userId);
        List<String> plainCodes = new ArrayList<>(10);
        for (int i = 0; i < 10; i++) {
            String code = CryptoUtil.generateBackupCode();
            plainCodes.add(code);
            BackupCode bc = new BackupCode();
            bc.setUserId(userId);
            bc.setCodeHash(CryptoUtil.sha256(code));
            backupCodeRepository.save(bc);
        }
        return plainCodes;
    }

    private void confirmUserIdentity(User user, String currentPassword, String googleCredential) {
        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            if (currentPassword == null || !passwordEncoder.matches(currentPassword, user.getPassword())) {
                throw new UnauthorizedException("Current password is incorrect.");
            }
            return;
        }
        if (googleCredential != null && !googleCredential.isBlank()) {
            GoogleTokenVerifierService.GoogleUserPayload payload = googleTokenVerifier.verify(googleCredential);
            if (!payload.email().equalsIgnoreCase(user.getEmail())) {
                throw new UnauthorizedException("Google account does not match your signed-in account.");
            }
            return;
        }
        throw new UnauthorizedException("Please re-authenticate to perform this security action.");
    }

    private void clearRefreshCookie(HttpServletResponse httpRes) {
        ResponseCookie cleared = ResponseCookie.from(REFRESH_COOKIE, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite(cookieSecure ? "None" : "Lax")
                .path("/api/auth")
                .maxAge(0)
                .build();
        httpRes.addHeader(HttpHeaders.SET_COOKIE, cleared.toString());
    }

    private String extractCookie(HttpServletRequest req, String name) {
        if (req.getCookies() == null) return null;
        for (Cookie c : req.getCookies()) {
            if (name.equals(c.getName())) return c.getValue();
        }
        return null;
    }

    private String extractIp(HttpServletRequest req) {
        String fwd = req.getHeader("X-Forwarded-For");
        if (fwd != null && !fwd.isBlank()) return fwd.split(",")[0].trim();
        return req.getRemoteAddr();
    }

    private String truncate(String val, int max) {
        if (val == null) return null;
        return val.length() <= max ? val : val.substring(0, max);
    }
}
