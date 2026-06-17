package com.quickplants.quickplants.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

import com.quickplants.quickplants.model.CartItem;
import com.quickplants.quickplants.model.Plant;
// import com.quickplants.quickplants.repository.PlantRepository;

import jakarta.servlet.http.HttpSession;

@Service
@SessionScope

public class CartService {
    // @Autowired
    // private PlantRepository plantRepository;

    private static final String CART_SESSION_KEY = "cart";

    public List<CartItem> getCart(HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute(CART_SESSION_KEY);
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute(CART_SESSION_KEY, cart);
        }
        return cart;
    }

    public boolean addToCart(HttpSession session, Plant plant, Integer quantity) {
        if (plant.getStock() < quantity) {
            return false; // Not enough stock
        }

        List<CartItem> cart = getCart(session);
        
        // Check if item already exists in cart
        Optional<CartItem> existingItem = cart.stream()
            .filter(item -> item.getPlantId().equals(plant.getId()))
            .findFirst();

        if (existingItem.isPresent()) {
            // Update quantity of existing item
            CartItem item = existingItem.get();
            int newQuantity = item.getQuantity() + quantity;
            
            if (plant.getStock() < newQuantity) {
                return false; // Not enough stock for updated quantity
            }
            
            item.setQuantity(newQuantity);
        } else {
            // Add new item to cart
            CartItem newItem = new CartItem(plant.getId(), plant.getName(), plant.getPrice(), plant.getImage(), quantity);
            cart.add(newItem);
        }

        session.setAttribute(CART_SESSION_KEY, cart);
        return true;
    }

    public void removeFromCart(HttpSession session, Long plantId) {
        List<CartItem> cart = getCart(session);
        cart.removeIf(item -> item.getPlantId().equals(plantId));
        session.setAttribute(CART_SESSION_KEY, cart);
    }

    public void updateQuantity(HttpSession session, Long plantId, Integer quantity) {
        List<CartItem> cart = getCart(session);
        //bullshit This made everything crash
        // Optional<Plant> plantOpt = plantRepository.findById(plantId);
        // if (plantOpt.isEmpty()) {
        //     throw new IllegalArgumentException("Plant with ID " + plantId + " not found.");
        // }
        // Plant plant = plantOpt.get();

        // if (quantity > plant.getStock()) {
        //     throw new IllegalArgumentException("Requested quantity of " + quantity + " exceeds the available stock of " + plant.getStock() + ".");
        // }
        cart.stream()
            .filter(item -> item.getPlantId().equals(plantId))
            .findFirst()
            .ifPresent(item -> item.setQuantity(quantity));
        session.setAttribute(CART_SESSION_KEY, cart);
    }

    public void clearCart(HttpSession session) {
        session.removeAttribute(CART_SESSION_KEY);
    }

    public int getCartItemCount(HttpSession session) {
        List<CartItem> cart = getCart(session);
        return cart.size();
        // return cart.stream().mapToInt(CartItem::getQuantity).sum();
    }

    public BigDecimal getCartTotal(HttpSession session) {
        List<CartItem> cart = getCart(session);
        // return cart.stream().mapToDouble(CartItem::getSubtotal).sum();
        return cart.stream().map(CartItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}