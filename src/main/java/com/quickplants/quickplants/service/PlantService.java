package com.quickplants.quickplants.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.quickplants.quickplants.component.StockUpdateWebSocketHandler;
import com.quickplants.quickplants.model.CartItem;
import com.quickplants.quickplants.model.OrderItem;
import com.quickplants.quickplants.model.Plant;
import com.quickplants.quickplants.repository.PlantRepository;


@Service
public class PlantService {
    @Autowired
    private PlantRepository plantRepository;
    
    @Autowired
    private StockUpdateWebSocketHandler webSocketHandler;
    
    // Method called when someone purchases a plant
    @Transactional
    public boolean purchasePlant(Long plantId, int quantity) {
        Optional<Plant> plantOpt = plantRepository.findById(plantId);
        
        if (plantOpt.isPresent()) {
            Plant plant = plantOpt.get();
            
            if (plant.getStock() >= quantity) {
                // Update stock
                int newStock = plant.getStock() - quantity;
                plant.setStock(newStock);
                plantRepository.save(plant);
                
                // Broadcast stock update to all connected clients
                String updateType = newStock == 0 ? "OUT_OF_STOCK" : "STOCK_DECREASED";
                webSocketHandler.broadcastStockUpdate(
                    plant.getId(), 
                    plant.getName(), 
                    newStock, 
                    updateType
                );
                
                return true;
            }
        }
        return false;
    }

    public boolean checkoutPurchasePlants(List<CartItem> cartItems) {
        boolean allSuccessful = true;

        for (CartItem item : cartItems) {
            Optional<Plant> plantOpt = plantRepository.findById(item.getPlantId());

            if (plantOpt.isPresent()) {
                Plant plant = plantOpt.get();

                if (plant.getStock() >= item.getQuantity()) {
                    int newStock = plant.getStock() - item.getQuantity();
                    plant.setStock(newStock);
                    plantRepository.save(plant);

                    String updateType = newStock == 0 ? "OUT_OF_STOCK" : "STOCK_DECREASED";
                    webSocketHandler.broadcastStockUpdate(
                        plant.getId(),
                        plant.getName(),
                        newStock,
                        updateType
                    );
                } else {
                    allSuccessful = false;
                }
            } else {
                allSuccessful = false;
            }
        }

        return allSuccessful;
    }
    
    // Method called when restocking plants
    @Transactional
    public void restockPlant(Long plantId, int additionalStock) {
        Optional<Plant> plantOpt = plantRepository.findById(plantId);
        
        if (plantOpt.isPresent()) {
            Plant plant = plantOpt.get();
            boolean wasOutOfStock = plant.getStock() == 0;
            
            plant.setStock(plant.getStock() + additionalStock);
            plantRepository.save(plant);
            
            // Broadcast restock update
            String updateType = wasOutOfStock ? "BACK_IN_STOCK" : "STOCK_INCREASED";
            webSocketHandler.broadcastStockUpdate(
                plant.getId(), 
                plant.getName(), 
                plant.getStock(), 
                updateType
            );
        }
    }

    //Method called when adding new Plants from the admin
    @Transactional
    public void AddNewPlant(Plant plant) {
        plantRepository.save(plant);
        // Broadcast Plant addition update
        String updateType = "NEWPLANT_ADDED";
        // webSocketHandler.broadcastStockUpdate(
        //     plant.getId(), 
        //     plant.getName(), 
        //     plant.getStock(), 
        //     updateType
        // );
        webSocketHandler.broadcastProductUpdate(plant, updateType);
    }

    public boolean existsById(Long id) {
        return plantRepository.existsById(id);
    }

    @Transactional
    public void deleteById(Long id) {
        Optional<Plant> plantOpt = plantRepository.findById(id);
        if(!plantOpt.isEmpty() ) {
            Plant plant = plantOpt.get();
            // Broadcast Plant delete update
            String updateType = "PRODUCT_DELETED";
            webSocketHandler.broadcastProductUpdate(plant, updateType);
        }
        plantRepository.deleteById(id);
    }

    @Transactional
    public void editProduct(Plant plant) {
        plantRepository.save(plant);

        // Broadcast Plant edit update
        String updateType = "PRODUCT_EDITED";
        webSocketHandler.broadcastProductUpdate(plant, updateType);
    }
    
    
    // Method to manually trigger stock updates (useful for testing)
    public void triggerStockUpdate(Long plantId) {
        Optional<Plant> plantOpt = plantRepository.findById(plantId);
        if (plantOpt.isPresent()) {
            Plant plant = plantOpt.get();
            webSocketHandler.broadcastStockUpdate(
                plant.getId(), 
                plant.getName(), 
                plant.getStock(), 
                "MANUAL_UPDATE"
            );
        }
    }
    
    // Get current connection count (useful for monitoring)
    public int getActiveConnections() {
        return webSocketHandler.getConnectionCount();
    }

    public List<Plant> getAllPlants() {
        return plantRepository.findAll();
    }

    public Optional<Plant> getPlantById(Long id) {
        return plantRepository.findById(id);
    }

    public boolean savePlant(Plant plant) {
        if(plant != null) {
            plantRepository.save(plant);
            return true;
        } else {
            return false;
        }
    }

    public long getPlantNumber() {
        return plantRepository.count();
    }


    public void processOrder(List<OrderItem> orderItems) {
        for (OrderItem item : orderItems) {
            Long plantId = item.getPlantId();
            int quantity = item.getQuantity();

            plantRepository.findById(plantId).ifPresent(plant -> {
                if (plant.getStock() >= quantity) {
                    int newStock = plant.getStock() - quantity;
                    plant.setStock(newStock);
                    plantRepository.save(plant);

                    // Broadcast stock update
                    String updateType = newStock == 0 ? "OUT_OF_STOCK" : "STOCK_DECREASED";
                    webSocketHandler.broadcastStockUpdate(
                        plant.getId(),
                        plant.getName(),
                        newStock,
                        updateType
                    );
                }
            });
        }
    }
}
