package com.foodapp.catalog.repository;

import com.foodapp.catalog.entity.CatalogWishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CatalogWishlistRepository extends JpaRepository<CatalogWishlist, Long> {
    List<CatalogWishlist> findByUserId(Long userId);
    Optional<CatalogWishlist> findByUserIdAndProductId(Long userId, Long productId);
    void deleteByUserIdAndProductId(Long userId, Long productId);
}
