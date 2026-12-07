package com.foodapp.catalog.repository;

import com.foodapp.catalog.entity.CatalogProduct;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface CatalogProductRepository extends JpaRepository<CatalogProduct, Long> {

    @EntityGraph(attributePaths = {"category", "images"})
    @Query("""
        SELECT p FROM CatalogProduct p
        WHERE (:categorySlug IS NULL OR p.category.slug = :categorySlug)
          AND (:veg IS NULL OR p.veg = :veg)
          AND (:spice IS NULL OR p.spiceLevel = :spice)
          AND (:minPrice IS NULL OR p.price >= :minPrice)
          AND (:maxPrice IS NULL OR p.price <= :maxPrice)
          AND (:minRating IS NULL OR p.ratingAvg >= :minRating)
          AND (:q IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(p.shortDescriptor) LIKE LOWER(CONCAT('%', :q, '%')))
    """)
    Page<CatalogProduct> searchProducts(
            @Param("categorySlug") String categorySlug,
            @Param("veg") Boolean veg,
            @Param("spice") String spice,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("minRating") BigDecimal minRating,
            @Param("q") String q,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"category", "images"})
    Optional<CatalogProduct> findBySlug(String slug);

    @EntityGraph(attributePaths = {"category", "images"})
    List<CatalogProduct> findTop4ByCategoryIdAndIdNotOrderByRatingAvgDesc(Long categoryId, Long excludeId);

    @EntityGraph(attributePaths = {"category", "images"})
    List<CatalogProduct> findTop4ByCategoryIdNotOrderByRatingCountDesc(Long excludeCategoryId);
}
