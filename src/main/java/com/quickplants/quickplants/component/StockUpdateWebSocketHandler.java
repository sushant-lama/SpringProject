package com.quickplants.quickplants.component;

// import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quickplants.quickplants.model.Plant;
import com.quickplants.quickplants.model.ProductUpdateMessage;
import com.quickplants.quickplants.model.StockUpdateMessage;

@Component
public class StockUpdateWebSocketHandler extends TextWebSocketHandler{
    
    // Store all connected sessions
    private final Set<WebSocketSession> sessions = Collections.synchronizedSet(new HashSet<>());
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.add(session);
        System.out.println("New WebSocket connection established. Total connections: " + sessions.size());
        
        // Send welcome message
        StockUpdateMessage welcomeMessage = new StockUpdateMessage();
        welcomeMessage.setType("CONNECTION_ESTABLISHED");
        welcomeMessage.setMessage("Connected to live stock updates");
        // welcomeMessage.setTimestamp(LocalDateTime.now());
        
        sendMessageToSession(session, welcomeMessage);
    }
    
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session);
        System.out.println("WebSocket connection closed. Total connections: " + sessions.size());
    }
    
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        sessions.remove(session);
        System.out.println("WebSocket transport error: " + exception.getMessage());
    }
    
    // Send stock update to all connected clients
    public void broadcastStockUpdate(Long plantId, String plantName, int newStock, String updateType) {
        StockUpdateMessage message = new StockUpdateMessage();
        message.setType(updateType); // "STOCK_DECREASED", "STOCK_INCREASED", "OUT_OF_STOCK"
        message.setPlantId(plantId);
        message.setName(plantName);
        message.setNewStock(newStock);
        // message.setTimestamp(LocalDateTime.now());
        
        if (newStock == 0) {
            message.setMessage(plantName + " is now out of stock!");
        } else if ("STOCK_DECREASED".equals(updateType)) {
            message.setMessage(plantName + " stock updated. Only " + newStock + " left!");
        } else if("NEWPLANT_ADDED".equals(updateType)) {
            message.setMessage(plantName + " added.");
        }
        else {
            message.setMessage(plantName + " stock replenished. " + newStock + " available!");
        }
        
        broadcastToAllSessions(message);
    }

    // Send product update to all connected clients
    public void broadcastProductUpdate(Plant plant, String updateType) {
        ProductUpdateMessage message = new ProductUpdateMessage();
        message.setType(updateType); // "STOCK_DECREASED", "STOCK_INCREASED", "OUT_OF_STOCK"
        message.setId(plant.getId());
        message.setName(plant.getName());
        message.setStock(plant.getStock());
        message.setDescription(plant.getDescription());
        message.setPrice(plant.getPrice());
        message.setImage(plant.getImage());
        
        
        if("NEWPLANT_ADDED".equals(updateType)) {
            message.setMessage(plant.getName() + " added.");
        } else if ("PRODUCT_EDITED".equals(updateType)) {
            message.setMessage(plant.getName() + " details updated.");
        } else if("PRODUCT_DELETED".equals(updateType)) {
            message.setMessage(plant.getName() + " has been deleted.");
        } else {
            message.setMessage(plant.getName() + " product update.");
        }

        broadcastProductToAllSessions(message);
    }
    
    // Send message to all connected sessions
    private void broadcastToAllSessions(StockUpdateMessage message) {
        List<WebSocketSession> closedSessions = new ArrayList<>();
        
        for (WebSocketSession session : sessions) {
            try {
                if (session.isOpen()) {
                    sendMessageToSession(session, message);
                } else {
                    closedSessions.add(session);
                }
            } catch (Exception e) {
                System.out.println("Error sending message to session: " + e.getMessage());
                closedSessions.add(session);
            }
        }
        
        // Remove closed sessions
        sessions.removeAll(closedSessions);
    }

    // Send message to all connected sessions
    private void broadcastProductToAllSessions(ProductUpdateMessage message) {
        List<WebSocketSession> closedSessions = new ArrayList<>();
        
        for (WebSocketSession session : sessions) {
            try {
                if (session.isOpen()) {
                    sendProductMessageToSession(session, message);
                } else {
                    closedSessions.add(session);
                }
            } catch (Exception e) {
                System.out.println("Error sending message to session: " + e.getMessage());
                closedSessions.add(session);
            }
        }
        
        // Remove closed sessions
        sessions.removeAll(closedSessions);
    }
    
    private void sendMessageToSession(WebSocketSession session, StockUpdateMessage message) {
        try {
            String jsonMessage = objectMapper.writeValueAsString(message);
            session.sendMessage(new TextMessage(jsonMessage));
        } catch (Exception e) {
            System.out.println("Error converting message to JSON: " + e.getMessage());
        }
    }

    private void sendProductMessageToSession(WebSocketSession session, ProductUpdateMessage message) {
        try {
            String jsonMessage = objectMapper.writeValueAsString(message);
            session.sendMessage(new TextMessage(jsonMessage));
        } catch (Exception e) {
            System.out.println("Error converting message to JSON: " + e.getMessage());
        }
    }
    
    public int getConnectionCount() {
        return sessions.size();
    }
}