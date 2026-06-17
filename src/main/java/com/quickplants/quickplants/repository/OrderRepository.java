package com.quickplants.quickplants.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.quickplants.quickplants.model.Order;
import com.quickplants.quickplants.model.User;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long>{
    List<Order> findByUser(User user);
    
    Optional<Order> findByOrderId(String orderId);
    
    // List<Order> findByEmailOrderByOrderDateDesc(String email);
    
    List<Order> findByStatusOrderByOrderDateDesc(String status);
    
    List<Order> findByOrderDateBetweenOrderByOrderDateDesc(LocalDateTime startDate, LocalDateTime endDate);
    
    // @Query("SELECT o FROM Order o WHERE o.phone = :phone ORDER BY o.orderDate DESC")
    // List<Order> findByPhone(@Param("phone") String phone);
    
    // @Query("SELECT COUNT(o) FROM Order o WHERE o.status = :status")
    // Long countByStatus(@Param("status") String status);
    
    // @Query("SELECT SUM(o.total) FROM Order o WHERE o.orderDate BETWEEN :startDate AND :endDate")
    // Long getTotalSalesBetweenDates(@Param("startDate") LocalDateTime startDate, 
    //                                @Param("endDate") LocalDateTime endDate);

    List<Order> findByUserOrderByOrderDateDesc(User user);

    long countByUser(User user);

    // @Query("SELECT SUM(o.totalPrice) FROM Order o WHERE o.user = :user")
    // Double getTotalSpentByUser(@Param("user") User user);

}