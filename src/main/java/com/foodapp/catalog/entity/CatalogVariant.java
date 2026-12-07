package com.foodapp.catalog.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "catalog_variants")
public class CatalogVariant {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private CatalogProduct product;

    @Column(nullable = false, length = 80)
    private String name;
    @Column(name = "price_delta", nullable = false, precision = 10, scale = 2)
    private BigDecimal priceDelta;
    @Column(name = "is_default", nullable = false)
    private boolean isDefault;

    public Long getId() { return id; }
    public CatalogProduct getProduct() { return product; }
    public String getName() { return name; }
    public BigDecimal getPriceDelta() { return priceDelta; }
    public boolean isDefault() { return isDefault; }
}
