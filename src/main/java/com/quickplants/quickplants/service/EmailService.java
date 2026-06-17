package com.quickplants.quickplants.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.quickplants.quickplants.model.Order;
import com.quickplants.quickplants.model.OrderItem;

@Service
public class EmailService {
    @Autowired(required = false)
    private JavaMailSender mailSender;
    
    public void sendOrderConfirmation(Order order) {
        if (mailSender == null) {
            System.out.println("Email service not configured. Order confirmation for: " + order.getOrderId());
            return;
        }
        
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(order.getEmail());
            message.setSubject("Order Confirmation - " + order.getOrderId());
            message.setText(buildOrderConfirmationMessage(order));
            message.setFrom("noreply@plantstore.com");
            
            mailSender.send(message);
            System.out.println("Order confirmation email sent to: " + order.getEmail());
            
        } catch (Exception e) {
            System.err.println("Failed to send email: " + e.getMessage());
            throw e;
        }
    }
    
    private String buildOrderConfirmationMessage(Order order) {
        StringBuilder message = new StringBuilder();
        
        message.append("Dear ").append(order.getFullName()).append(",\n\n");
        message.append("Thank you for your order! Your order has been received and is being processed.\n\n");
        message.append("Order Details:\n");
        message.append("Order ID: ").append(order.getOrderId()).append("\n");
        message.append("Order Date: ").append(order.getOrderDate().toString()).append("\n");
        message.append("Status: ").append(order.getStatus()).append("\n\n");
        
        message.append("Items Ordered:\n");
        message.append("----------------------------------------\n");
        for (OrderItem item : order.getOrderItems()) {
            message.append(item.getPlantName())
                   .append(" x ").append(item.getQuantity())
                   .append(" - Rs ").append(item.getSubtotal()).append("\n");
        }
        message.append("----------------------------------------\n");
        
        message.append("Subtotal: Rs ").append(order.getSubtotal()).append("\n");
        message.append("Shipping: Rs ").append(order.getShipping()).append("\n");
        message.append("Tax: Rs ").append(order.getTax()).append("\n");
        message.append("Total: Rs ").append(order.getTotal()).append("\n\n");
        
        message.append("Shipping Address:\n");
        message.append(order.getFullAddress()).append("\n\n");
        
        message.append("Payment Method: ").append(order.getPaymentMethod()).append("\n\n");
        
        if (order.getNotes() != null && !order.getNotes().trim().isEmpty()) {
            message.append("Special Instructions: ").append(order.getNotes()).append("\n\n");
        }
        
        message.append("We will send you another email when your order ships.\n\n");
        message.append("Thank you for shopping with Plant Store!\n\n");
        message.append("Best regards,\n");
        message.append("Plant Store Team");
        
        return message.toString();
    }
}
