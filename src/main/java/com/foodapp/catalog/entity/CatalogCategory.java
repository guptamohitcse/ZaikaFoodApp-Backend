package com.foodapp.catalog.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "catalog_categories")
public class CatalogCategory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 80)
    private String name;
    @Column(nullable = false, unique = true, length = 80)
    private String slug;
    @Column(length = 255)
    private String description;
    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getSlug() { return slug; }
    public String getDescription() { return description; }
    public int getDisplayOrder() { return displayOrder; }
}
