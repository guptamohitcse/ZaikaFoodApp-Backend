package com.foodapp.auth.repository;

import com.foodapp.auth.entity.UserTotp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserTotpRepository extends JpaRepository<UserTotp, Long> {
    Optional<UserTotp> findByUserId(Long userId);
    void deleteByUserId(Long userId);
}
