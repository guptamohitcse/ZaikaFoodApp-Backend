package com.foodapp.auth.repository;

import com.foodapp.auth.entity.OtpPurpose;
import com.foodapp.auth.entity.OtpToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.Optional;

public interface OtpTokenRepository extends JpaRepository<OtpToken, Long> {
    Optional<OtpToken> findTopByUserIdAndPurposeAndConsumedAtIsNullOrderByCreatedAtDesc(Long userId, OtpPurpose purpose);

    long countByUserIdAndPurposeAndCreatedAtAfter(Long userId, OtpPurpose purpose, LocalDateTime since);

    @Modifying
    @Query("UPDATE OtpToken o SET o.consumedAt = :now WHERE o.userId = :userId AND o.purpose = :purpose AND o.consumedAt IS NULL")
    void invalidateActiveOtps(Long userId, OtpPurpose purpose, LocalDateTime now);

    @Modifying
    @Query("DELETE FROM OtpToken o WHERE o.expiresAt < :cutoff")
    int deleteExpiredBefore(LocalDateTime cutoff);
}
