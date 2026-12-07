package com.foodapp.catalog.repository;

import com.foodapp.catalog.entity.CatalogCoupon;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CatalogCouponRepository extends JpaRepository<CatalogCoupon, Long> {
    Optional<CatalogCoupon> findByCodeIgnoreCaseAndActiveTrue(String code);
}
