package com.foodapp.catalog.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "catalog_addons")
public class CatalogAddon {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private CatalogProduct product;

    @Column(nullable = false, length = 80)
    private String name;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    @Column(name = "is_veg", nullable = false)
    private boolean veg;

    public Long getId() { return id; }
    public CatalogProduct getProduct() { return product; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public boolean isVeg() { return veg; }
}
