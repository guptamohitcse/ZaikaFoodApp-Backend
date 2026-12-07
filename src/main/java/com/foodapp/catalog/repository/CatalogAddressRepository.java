package com.foodapp.catalog.repository;

import com.foodapp.catalog.entity.CatalogAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CatalogAddressRepository extends JpaRepository<CatalogAddress, Long> {
    List<CatalogAddress> findByUserIdOrderByIsDefaultDescCreatedAtDesc(Long userId);
}
