package com.foodapp.auth.service;

import com.foodapp.auth.repository.OtpTokenRepository;
import com.foodapp.auth.repository.PasswordResetTokenRepository;
import com.foodapp.auth.repository.RefreshTokenRepository;
import com.foodapp.auth.repository.TrustedDeviceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class AuthCleanupJob {

    private static final Logger log = LoggerFactory.getLogger(AuthCleanupJob.class);

    private final OtpTokenRepository otpTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final TrustedDeviceRepository trustedDeviceRepository;

    public AuthCleanupJob(
            OtpTokenRepository otpTokenRepository,
            PasswordResetTokenRepository passwordResetTokenRepository,
            RefreshTokenRepository refreshTokenRepository,
            TrustedDeviceRepository trustedDeviceRepository
    ) {
        this.otpTokenRepository = otpTokenRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.trustedDeviceRepository = trustedDeviceRepository;
    }

    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void purgeExpiredAuthRecords() {
        LocalDateTime now = LocalDateTime.now();
        int otps = otpTokenRepository.deleteExpiredBefore(now);
        int resets = passwordResetTokenRepository.deleteExpiredBefore(now);
        int refreshes = refreshTokenRepository.deleteExpiredBefore(now);
        int devices = trustedDeviceRepository.deleteExpiredBefore(now);
        log.info("Daily auth cleanup completed: otps={}, resets={}, refreshes={}, devices={}", otps, resets, refreshes, devices);
    }
}
