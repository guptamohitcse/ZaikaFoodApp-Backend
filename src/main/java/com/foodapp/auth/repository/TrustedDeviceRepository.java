package com.foodapp.auth.repository;

import com.foodapp.auth.entity.TrustedDevice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.Optional;

public interface TrustedDeviceRepository extends JpaRepository<TrustedDevice, Long> {
    Optional<TrustedDevice> findByUserIdAndDeviceTokenHashAndExpiresAtAfter(Long userId, String deviceTokenHash, LocalDateTime now);

    @Modifying
    @Query("DELETE FROM TrustedDevice t WHERE t.userId = :userId")
    void deleteAllByUserId(Long userId);

    @Modifying
    @Query("DELETE FROM TrustedDevice t WHERE t.expiresAt < :cutoff")
    int deleteExpiredBefore(LocalDateTime cutoff);
}
