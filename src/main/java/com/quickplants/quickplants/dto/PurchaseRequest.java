package com.quickplants.quickplants.dto;

public class PurchaseRequest {
    private Long plantId;
    private int quantity;
    
    // Getters and setters
    public Long getPlantId() { return plantId; }
    public void setPlantId(Long plantId) { this.plantId = plantId; }
    
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
