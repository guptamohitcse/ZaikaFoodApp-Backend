package com.foodapp.catalog.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "catalog_products")
public class CatalogProduct {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private CatalogCategory category;

    @Column(nullable = false, length = 140)
    private String name;
    @Column(nullable = false, unique = true, length = 160)
    private String slug;
    @Column(name = "short_descriptor", nullable = false, length = 180)
    private String shortDescriptor;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;
    @Column(nullable = false, length = 500)
    private String ingredients;
    @Column(nullable = false, length = 255)
    private String allergens;
    @Column(nullable = false)
    private int calories;
    @Column(name = "protein_g", nullable = false)
    private int proteinG;
    @Column(name = "carbs_g", nullable = false)
    private int carbsG;
    @Column(name = "fat_g", nullable = false)
    private int fatG;
    @Column(name = "prep_time_min", nullable = false)
    private int prepTimeMin;
    @Column(name = "spice_level", nullable = false, length = 20)
    private String spiceLevel;
    @Column(name = "is_veg", nullable = false)
    private boolean veg;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    @Column(name = "compare_at_price", precision = 10, scale = 2)
    private BigDecimal compareAtPrice;
    @Column(name = "stock_qty", nullable = false)
    private int stockQty;
    @Column(name = "is_available", nullable = false)
    private boolean available;
    @Column(name = "rating_avg", nullable = false, precision = 3, scale = 2)
    private BigDecimal ratingAvg;
    @Column(name = "rating_count", nullable = false)
    private int ratingCount;
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    @OrderBy("sortOrder ASC")
    private List<CatalogProductImage> images = new ArrayList<>();

    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    private List<CatalogVariant> variants = new ArrayList<>();

    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    private List<CatalogAddon> addons = new ArrayList<>();

    public Long getId() { return id; }
    public CatalogCategory getCategory() { return category; }
    public String getName() { return name; }
    public String getSlug() { return slug; }
    public String getShortDescriptor() { return shortDescriptor; }
    public String getDescription() { return description; }
    public String getIngredients() { return ingredients; }
    public String getAllergens() { return allergens; }
    public int getCalories() { return calories; }
    public int getProteinG() { return proteinG; }
    public int getCarbsG() { return carbsG; }
    public int getFatG() { return fatG; }
    public int getPrepTimeMin() { return prepTimeMin; }
    public String getSpiceLevel() { return spiceLevel; }
    public boolean isVeg() { return veg; }
    public BigDecimal getPrice() { return price; }
    public BigDecimal getCompareAtPrice() { return compareAtPrice; }
    public int getStockQty() { return stockQty; }
    public void setStockQty(int stockQty) { this.stockQty = stockQty; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public BigDecimal getRatingAvg() { return ratingAvg; }
    public void setRatingAvg(BigDecimal ratingAvg) { this.ratingAvg = ratingAvg; }
    public int getRatingCount() { return ratingCount; }
    public void setRatingCount(int ratingCount) { this.ratingCount = ratingCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<CatalogProductImage> getImages() { return images; }
    public List<CatalogVariant> getVariants() { return variants; }
    public List<CatalogAddon> getAddons() { return addons; }
}
