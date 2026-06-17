package com.quickplants.quickplants.controller;

import java.lang.StackWalker.Option;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.quickplants.quickplants.model.CartItem;
import com.quickplants.quickplants.model.Order;
import com.quickplants.quickplants.model.Plant;
import com.quickplants.quickplants.service.CartService;
import com.quickplants.quickplants.service.OrderService;
import com.quickplants.quickplants.service.PlantService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/cart")
public class CartController {
    @Autowired
    private CartService cartService;

    @Autowired
    private PlantService plantService;

    @Autowired
    private OrderService orderService;

    @GetMapping
    public String viewCart(Model model, HttpSession session) {
        model.addAttribute("cartItems", cartService.getCart(session));
        model.addAttribute("cartTotal", cartService.getCartTotal(session));
        model.addAttribute("cartItemCount", cartService.getCartItemCount(session));
        return "customer/cartpage";
    }

    @PostMapping("/add")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> addToCart(@RequestParam("plantId") Long plantId, @RequestParam(value = "quantity", defaultValue = "1") Integer quantity, HttpSession session) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<Plant> plantOpt = plantService.getPlantById(plantId);
            Plant plant = plantOpt.get();
            if (plant == null) {
                response.put("success", false);
                response.put("message", "Plant not found");
                return ResponseEntity.badRequest().body(response);
            }

            boolean success = cartService.addToCart(session, plant, quantity);
            // List<CartItem> cartItems = cartService.getCart(session);

            
            if (success) {
                response.put("success", true);
                response.put("message", "Added to cart successfully!");
                response.put("cartItemCount", cartService.getCartItemCount(session));
                // response.put("cartItemCount", cartItems.size());
                response.put("cartTotal", cartService.getCartTotal(session));
            } else {
                response.put("success", false);
                response.put("message", "Not enough stock available");
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error adding to cart");
            return ResponseEntity.internalServerError().body(response);
        }
    } 

    @PostMapping("/remove/{plantId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> removeFromCart(@PathVariable Long plantId, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            cartService.removeFromCart(session, plantId);
            response.put("success", true);
            response.put("message", "Item removed from cart");
            response.put("cartItemCount", cartService.getCartItemCount(session));
            response.put("cartTotal", cartService.getCartTotal(session));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error removing item");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/update")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateQuantity(@RequestParam("plantId") Long plantId, @RequestParam("quantity") Integer quantity, HttpSession session) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            if (quantity <= 0) {
                cartService.removeFromCart(session, plantId);
            } else {
                cartService.updateQuantity(session, plantId, quantity);
            }
            
            response.put("success", true);
            response.put("cartItemCount", cartService.getCartItemCount(session));
            response.put("cartTotal", cartService.getCartTotal(session));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error updating quantity");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/clear")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> clearCart(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            cartService.clearCart(session);
            response.put("success", true);
            response.put("message", "Cart cleared");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error clearing cart");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/count")
    @ResponseBody
    public int count (HttpSession session) {
        return cartService.getCartItemCount(session);
    }

    // Additional endpoint in CartController for checkout summary
    @GetMapping("/summary")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getCartSummary(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<CartItem> cartItems = cartService.getCart(session);
            // int cartTotal = cartItems.stream().mapToInt(CartItem::getSubtotal).sum();
            java.math.BigDecimal cartTotal = cartItems.stream()
                .map(CartItem::getSubtotal)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
            
            response.put("success", true);
            response.put("cartItems", cartItems);
            response.put("cartTotal", cartTotal);
            response.put("cartItemCount", cartItems.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error loading cart");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    // @GetMapping("/api/order/{orderId}/status")
    // @ResponseBody
    // public ResponseEntity<Map<String, Object>> getOrderStatus(@PathVariable String orderId) {
    //     Map<String, Object> response = new HashMap<>();
        
    //     try {
    //         Optional<Order> orderOpt = orderService.getOrderById(orderId);
    //         if (order == null) {
    //             response.put("success", false);
    //             response.put("message", "Order not found");
    //             return ResponseEntity.notFound().build();
    //         }
            
    //         response.put("success", true);
    //         response.put("orderId", order.getOrderId());
    //         response.put("status", order.getStatus().toString());
    //         response.put("orderDate", order.getOrderDate().toString());
            
    //         return ResponseEntity.ok(response);
            
    //     } catch (Exception e) {
    //         response.put("success", false);
    //         response.put("message", "Error fetching order status");
    //         return ResponseEntity.internalServerError().body(response);
    //     }
    // }

}