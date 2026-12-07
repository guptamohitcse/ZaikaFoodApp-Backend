package com.foodapp.catalog.repository;

import com.foodapp.catalog.entity.CatalogReview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CatalogReviewRepository extends JpaRepository<CatalogReview, Long> {
    Page<CatalogReview> findByProductIdOrderByCreatedAtDesc(Long productId, Pageable pageable);
    List<CatalogReview> findByProductId(Long productId);
}
