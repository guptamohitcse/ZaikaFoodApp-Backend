package com.foodapp.catalog.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "catalog_cart_items")
public class CatalogCartItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private CatalogCart cart;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private CatalogProduct product;

    @Column(name = "variant_id")
    private Long variantId;
    @Column(name = "addon_ids_csv", length = 255)
    private String addonIdsCsv;
    @Column(nullable = false)
    private int quantity = 1;
    @Column(length = 255)
    private String notes;
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public CatalogCart getCart() { return cart; }
    public void setCart(CatalogCart cart) { this.cart = cart; }
    public CatalogProduct getProduct() { return product; }
    public void setProduct(CatalogProduct product) { this.product = product; }
    public Long getVariantId() { return variantId; }
    public void setVariantId(Long variantId) { this.variantId = variantId; }
    public String getAddonIdsCsv() { return addonIdsCsv; }
    public void setAddonIdsCsv(String addonIdsCsv) { this.addonIdsCsv = addonIdsCsv; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
