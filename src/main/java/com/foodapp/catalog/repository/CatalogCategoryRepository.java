package com.foodapp.catalog.repository;

import com.foodapp.catalog.entity.CatalogCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CatalogCategoryRepository extends JpaRepository<CatalogCategory, Long> {
    List<CatalogCategory> findAllByOrderByDisplayOrderAsc();
}
