package com.foodapp.catalog.repository;

import com.foodapp.catalog.entity.CatalogCart;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CatalogCartRepository extends JpaRepository<CatalogCart, Long> {
    @EntityGraph(attributePaths = {"items", "items.product"})
    Optional<CatalogCart> findByUserId(Long userId);

    @EntityGraph(attributePaths = {"items", "items.product"})
    Optional<CatalogCart> findByGuestToken(String guestToken);
}
