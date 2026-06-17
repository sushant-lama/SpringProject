package com.quickplants.quickplants.service;

import java.lang.StackWalker.Option;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.quickplants.quickplants.model.Order;
import com.quickplants.quickplants.model.User;
import com.quickplants.quickplants.repository.OrderRepository;

@Service
public class OrderService {
    @Autowired
    private OrderRepository orderRepository;

    // public List<Order> getOrdersByUser(User user) {
    //     return orderRepository.findByUser(user);
    // }

    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    public Optional<Order> findByOrderId(String orderId) {
        return orderRepository.findByOrderId(orderId);
    }

    public List<Order> findAllOrders() {
        return orderRepository.findAll();
    }

    public Order saveOrder(Order order) {
        return orderRepository.save(order);
    }

    public List<Order> findOrdersByUser(User user) {
        return orderRepository.findByUserOrderByOrderDateDesc(user);
    }
    
    // public List<Order> findOrdersByUserId(Long userId) {
    //     return orderRepository.findByUserIdOrderByOrderDateDesc(userId);
    // }
    
    public Order updateOrderStatus(String orderId, String status) {
        Optional<Order> orderOpt = findByOrderId(orderId);
        Order order = orderOpt.get();
        if (order != null) {
            order.setStatus(status);
            return orderRepository.save(order);
        }
        return null;
    }
    
    public List<Order> findOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return orderRepository.findByOrderDateBetweenOrderByOrderDateDesc(startDate, endDate);
    }
    
    public List<Order> findOrdersByStatus(String status) {
        return orderRepository.findByStatusOrderByOrderDateDesc(status);
    }
    
    public Long getTotalOrdersByUser(User user) {
        return orderRepository.countByUser(user);
    }
    
    // public Double getTotalSpentByUser(User user) {
    //     Double total = orderRepository.getTotalSpentByUser(user);
    //     return total != null ? total : 0.0;
    // }
}