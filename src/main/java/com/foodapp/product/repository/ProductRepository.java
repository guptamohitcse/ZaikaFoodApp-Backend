package com.foodapp.product.repository;

import com.foodapp.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByActiveTrue();

    @Query("SELECT p FROM Product p WHERE p.active = true AND LOWER(p.category.name) = LOWER(:categoryName)")
    List<Product> findByActiveTrueAndCategoryName(@Param("categoryName") String categoryName);

    List<Product> findByCategoryId(Long categoryId);
}
