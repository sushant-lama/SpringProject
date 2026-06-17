package com.quickplants.quickplants.controller;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.quickplants.quickplants.model.CartItem;
import com.quickplants.quickplants.model.Order;
import com.quickplants.quickplants.model.OrderItem;
import com.quickplants.quickplants.model.User;
import com.quickplants.quickplants.service.CartService;
import com.quickplants.quickplants.service.EmailService;
import com.quickplants.quickplants.service.OrderService;
import com.quickplants.quickplants.service.PlantService;
import com.quickplants.quickplants.service.UserService;

import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {
    @Autowired
    private CartService cartService;

    @Autowired
    private OrderService orderService;
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private UserService userService;

    @Autowired
    private PlantService plantService;

    @GetMapping
    public String showCheckoutPage(HttpSession session, Model model, Principal principal) {
        // Check if user is authenticated
        if (principal == null) {
            return "redirect:/login?returnUrl=/checkout";
        }
        
        // Get current user
        Optional<User> currentUserOpt = userService.findByUsername(principal.getName());
        User currentUser = currentUserOpt.get();
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        // Get cart items from session
        List<CartItem> cartItems = cartService.getCart(session);
        
        if (cartItems.isEmpty()) {
            return "redirect:/cart";
        }
        
        // Calculate totals using BigDecimal
        BigDecimal cartTotal = cartItems.stream()
            .map(CartItem::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("cartTotal", cartTotal);
        model.addAttribute("cartItemCount", cartItems.size());
        System.out.println(currentUser);
        model.addAttribute("currentUser", currentUser);
        
        return "customer/checkoutpage";
    }

    @PostMapping("/place-order")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> placeOrder(@RequestBody Map<String, Object> orderData, HttpSession session, Principal principal) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Check if user is authenticated
            if (principal == null) {
                response.put("success", false);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
                // return ResponseEntity.unauthorized().body(response);
            }
            
            // Get current user
            Optional<User> currentUserOpt = userService.findByUsername(principal.getName());
            User currentUser = currentUserOpt.get();

            if (currentUser == null) {
                response.put("success", false);
                response.put("message", "User not found");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Get cart items
            List<CartItem> cartItems = cartService.getCart(session);
            
            if (cartItems.isEmpty()) {
                response.put("success", false);
                response.put("message", "Cart is empty");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Create order
            Order order = new Order();
            order.setOrderId(generateOrderId());
            order.setOrderDate(LocalDateTime.now());
            order.setStatus("PENDING");
            order.setUser(currentUser); // Set the current user
            
            // Shipping address
            order.setAddress((String) orderData.get("address"));
            order.setCity((String) orderData.get("city"));
            order.setState((String) orderData.get("state"));
            order.setPostalCode((String) orderData.get("postalCode"));
            
            // Payment and totals
            order.setPaymentMethod((String) orderData.get("paymentMethod"));
            order.setSubtotal(((Number) orderData.get("subtotal")).intValue());
            order.setTax(((Number) orderData.get("tax")).intValue());
            order.setShipping(((Number) orderData.get("shipping")).intValue());
            order.setTotal(((Number) orderData.get("total")).intValue());
            order.setNotes((String) orderData.get("notes"));
            
            // Convert cart items to order items
            List<OrderItem> orderItems = new ArrayList<>();
            for (CartItem cartItem : cartItems) {
                OrderItem orderItem = new OrderItem();
                orderItem.setPlantId(cartItem.getPlantId());
                orderItem.setPlantName(cartItem.getPlantName());
                orderItem.setPrice(cartItem.getPrice());
                orderItem.setQuantity(cartItem.getQuantity());
                orderItem.setSubtotal(cartItem.getSubtotal());
                orderItem.setOrder(order);
                orderItems.add(orderItem);
            }
            order.setOrderItems(orderItems);
            
            // Save order
            Order savedOrder = orderService.saveOrder(order);

            // Reduce stock and broadcast
           plantService.processOrder(savedOrder.getOrderItems());
            
            // Clear cart after successful order
            cartService.clearCart(session);
            
            // Send confirmation email (optional)
            try {
                emailService.sendOrderConfirmation(savedOrder);
            } catch (Exception e) {
                // Log email error but don't fail the order
                System.err.println("Failed to send confirmation email: " + e.getMessage());
            }
            
            response.put("success", true);
            response.put("message", "Order placed successfully");
            response.put("orderId", savedOrder.getOrderId());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Failed to place order: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    @GetMapping("/order-confirmation/{orderId}")
    public String showOrderConfirmation(@PathVariable String orderId, Model model, Principal principal) {
        try {
            if (principal == null) {
                return "redirect:/login";
            }
            
            Optional<Order> orderOpt = orderService.findByOrderId(orderId);
            Order order = orderOpt.get();

            if (order == null) {
                System.out.println("order not found");
                return "redirect:/";
            }
            
            // Verify the order belongs to the current user
            Optional<User> currentUserOpt = userService.findByUsername(principal.getName());
            User currentUser = currentUserOpt.get();

            if (!order.getUser().getId().equals(currentUser.getId())) {
                return "redirect:/access-denied";
            }

            // order.getOrderItems().size(); // force initialization
            model.addAttribute("order", order);
            // System.out.println("rendering order confirmation");

            return "customer/order-confirmation";
            
        } catch (Exception e) {
            return "redirect:/";
        }
    }
    
    private String generateOrderId() {
        return "ORD" + System.currentTimeMillis() + 
               (int)(Math.random() * 1000);
    }
 
}