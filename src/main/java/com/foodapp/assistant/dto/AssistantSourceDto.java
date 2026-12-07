package com.foodapp.assistant.dto;

import java.math.BigDecimal;

public class AssistantSourceDto {
    private Long id;
    private String type;
    private String title;
    private String category;
    private BigDecimal price;
    private Boolean veg;
    private Boolean inStock;
    private String snippet;
    private double score;

    public AssistantSourceDto() {}

    public AssistantSourceDto(Long id, String type, String title, String category, BigDecimal price,
                              Boolean veg, Boolean inStock, String snippet, double score) {
        this.id = id;
        this.type = type;
        this.title = title;
        this.category = category;
        this.price = price;
        this.veg = veg;
        this.inStock = inStock;
        this.snippet = snippet;
        this.score = score;
    }

    public Long getId() { return id; }
    public String getType() { return type; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public BigDecimal getPrice() { return price; }
    public Boolean getVeg() { return veg; }
    public Boolean getInStock() { return inStock; }
    public String getSnippet() { return snippet; }
    public double getScore() { return score; }
}
