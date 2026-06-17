package com.quickplants.quickplants.model;

import java.math.BigDecimal;

public class CartItem {
    private Long plantId;
    private String plantName;
    private BigDecimal price;
    private String image;
    private Integer quantity;
    private BigDecimal subtotal;

    // Constructors
    public CartItem() {}

    public CartItem(Long plantId, String plantName, BigDecimal price, String image, Integer quantity) {
        this.plantId = plantId;
        this.plantName = plantName;
        this.price = price;
        this.image = image;
        this.quantity = quantity;
        this.subtotal = price.multiply(BigDecimal.valueOf(quantity));
    }

    // Getters and Setters
    public Long getPlantId() { return plantId; }
    public void setPlantId(Long plantId) { this.plantId = plantId; }

    public String getPlantName() { return plantName; }
    public void setPlantName(String plantName) { this.plantName = plantName; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { 
        this.price = price;
        updateSubtotal();
    }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { 
        this.quantity = quantity;
        updateSubtotal();
    }

    public BigDecimal getSubtotal() { return subtotal; }

    private void updateSubtotal() {
        if (price != null && quantity != null) {
            this.subtotal = price.multiply(BigDecimal.valueOf(quantity));
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        CartItem cartItem = (CartItem) obj;
        return plantId.equals(cartItem.plantId);
    }

}