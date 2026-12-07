package com.foodapp.catalog.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "catalog_product_images")
public class CatalogProductImage {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private CatalogProduct product;

    @Column(name = "image_url", nullable = false, length = 512)
    private String imageUrl;
    @Column(name = "alt_text", nullable = false, length = 200)
    private String altText;
    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    public Long getId() { return id; }
    public String getImageUrl() { return imageUrl; }
    public String getAltText() { return altText; }
    public int getSortOrder() { return sortOrder; }
}
