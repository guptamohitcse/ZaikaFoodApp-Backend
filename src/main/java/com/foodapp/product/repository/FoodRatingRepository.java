package com.foodapp.product.repository;

import com.foodapp.product.entity.FoodRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FoodRatingRepository extends JpaRepository<FoodRating, Long> {
    Optional<FoodRating> findByUserIdAndProductId(Long userId, Long productId);
    List<FoodRating> findByProductId(Long productId);
}
