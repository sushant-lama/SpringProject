package com.quickplants.quickplants.dto;

import java.math.BigDecimal;

import org.springframework.web.multipart.MultipartFile;

public class AddRequest {
    private String name;
    private BigDecimal price;
    private int stock;
    private String description;

    private MultipartFile image; // file upload

    // getters and setters
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public BigDecimal getPrice() {
        return price;
    }
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public MultipartFile getImage() {
        return image;
    }
    public void setImage(MultipartFile image) {
        this.image = image;
    }
}