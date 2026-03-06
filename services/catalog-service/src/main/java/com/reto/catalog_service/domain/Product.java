package com.reto.catalog_service.domain;

import java.time.Instant;

public class Product {
    private String id;
    private String name;
    private String sku; // opcional
    private Integer price; // opcional (puedes usar int si quieres)
    private int stock;
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;

    public Product() {}

    public Product(String id, String name, String sku, Integer price, int stock, boolean active) {
        this.id = id;
        this.name = name;
        this.sku = sku;
        this.price = price;
        this.stock = stock;
        this.active = active;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public void touchUpdatedAt() {
        this.updatedAt = Instant.now();
    }

    // GETTERS
    public String getId() { return id; }
    public String getName() { return name; }
    public String getSku() { return sku; }
    public Integer getPrice() { return price; }
    public int getStock() { return stock; }
    public boolean isActive() { return active; }
    public java.time.Instant getCreatedAt() { return createdAt; }
    public java.time.Instant getUpdatedAt() { return updatedAt; }

// SETTERS
    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setSku(String sku) { this.sku = sku; }
    public void setPrice(Integer price) { this.price = price; }
    public void setStock(int stock) { this.stock = stock; }
    public void setActive(boolean active) { this.active = active; }
    public void setCreatedAt(java.time.Instant createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(java.time.Instant updatedAt) { this.updatedAt = updatedAt; }
    
}