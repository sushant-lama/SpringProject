package com.quickplants.quickplants.restapi;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.quickplants.quickplants.dto.PurchaseRequest;
import com.quickplants.quickplants.model.CartItem;
import com.quickplants.quickplants.service.PlantService;

@RestController
@RequestMapping("/api/plants")
public class PlantController {
    @Autowired
    private PlantService plantService;
    
    // Purchase endpoint that triggers WebSocket updates
    @PostMapping("/purchase")
    public ResponseEntity<Map<String, Object>> purchasePlant(@RequestBody PurchaseRequest request) {
        boolean success = plantService.purchasePlant(request.getPlantId(), request.getQuantity());
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", success);
        response.put("message", success ? "Purchase successful" : "Insufficient stock");
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/simulatepurchase")
    public ResponseEntity<Map<String, Object>> purchasePlants(@RequestBody List<CartItem> cartItems) {
        boolean success = plantService.checkoutPurchasePlants(cartItems);

        Map<String, Object> response = new HashMap<>();
        response.put("success", success);
        response.put("message", success ? "Purchase successful" : "Insufficient stock for one or more items");

        return ResponseEntity.ok(response);
    }
    
    // Admin endpoint to restock plants
    @PostMapping("/{plantId}/restock")
    public ResponseEntity<Map<String, String>> restockPlant(@PathVariable Long plantId, @RequestParam int quantity) {
        
        plantService.restockPlant(plantId, quantity);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Plant restocked successfully");
        
        return ResponseEntity.ok(response);
    }
    
    // Test endpoint to trigger manual stock updates
    @PostMapping("/{plantId}/trigger-update")
    public ResponseEntity<Map<String, String>> triggerStockUpdate(@PathVariable Long plantId) {
        plantService.triggerStockUpdate(plantId);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Stock update triggered");
        
        return ResponseEntity.ok(response);
    }
    
    // Get current WebSocket connection count
    @GetMapping("/connections")
    public ResponseEntity<Map<String, Integer>> getConnectionCount() {
        Map<String, Integer> response = new HashMap<>();
        response.put("activeConnections", plantService.getActiveConnections());
        
        return ResponseEntity.ok(response);
    }
}