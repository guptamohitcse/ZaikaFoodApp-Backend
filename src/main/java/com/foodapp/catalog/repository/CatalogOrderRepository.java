package com.foodapp.catalog.repository;

import com.foodapp.catalog.entity.CatalogOrder;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface CatalogOrderRepository extends JpaRepository<CatalogOrder, Long> {
    @EntityGraph(attributePaths = {"items"})
    List<CatalogOrder> findByUserIdOrderByCreatedAtDesc(Long userId);

    @EntityGraph(attributePaths = {"items"})
    Optional<CatalogOrder> findByOrderNumberAndUserId(String orderNumber, Long userId);

    Optional<CatalogOrder> findByRazorpayOrderId(String razorpayOrderId);

    @Query("""
        SELECT COUNT(oi) > 0 FROM CatalogOrderItem oi
        WHERE oi.order.userId = :userId AND oi.productId = :productId
    """)
    boolean hasUserPurchasedProduct(@Param("userId") Long userId, @Param("productId") Long productId);
}
