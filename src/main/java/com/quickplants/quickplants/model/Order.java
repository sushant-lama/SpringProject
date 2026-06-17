package com.quickplants.quickplants.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
// import jakarta.persistence.JoinTable;
// import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "orders")
@Data
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(unique = true, nullable = false)
    private String orderId;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    // Customer Information
    // private String firstName;
    // private String lastName;
    // private String email;
    // private String phone;

    // Shipping Address
    private String address;
    private String city;
    private String state;
    private String postalCode;

    // Payment Information
    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    // Order Totals
    private int subtotal;
    private int tax;
    private int shipping;
    private int total;

    // Additional Information
    @Column(columnDefinition = "TEXT")
    private String notes;

    // @ManyToMany
    // @JoinTable(
    //     name = "order_plants",
    //     joinColumns = @JoinColumn(name = "order_id"),
    //     inverseJoinColumns = @JoinColumn(name = "plant_id")
    // )
    // private List<Plant> plants = new ArrayList<>();
    
    // A collection of OrderItems
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();

    // private Double totalAmount;

    // private String status; // e.g., PENDING, SHIPPED, DELIVERED

    private LocalDateTime orderDate;

    // constructors
    // public Order() {
    //     this.orderDate = LocalDateTime.now();
    // }
    public Order() {

    }

    // public Order(String orderId, LocalDateTime orderDate, OrderStatus status,
    //              String firstName, String lastName, String email, String phone) {
    //     this.orderId = orderId;
    //     this.orderDate = orderDate;
    //     this.status = status;
    //     this.firstName = firstName;
    //     this.lastName = lastName;
    //     this.email = email;
    //     this.phone = phone;
    // }
    public List<OrderItem> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<OrderItem> orderItems) {
        this.orderItems = orderItems;
    }

    public void setStatus(String status) { 
        this.status = OrderStatus.valueOf(status.toUpperCase()); 
    }

    public void setPaymentMethod(String paymentMethod) { 
        this.paymentMethod = PaymentMethod.valueOf(paymentMethod.toUpperCase()); 
    }

    // Utility methods
    public String getFullName() {
        return user != null ? user.getFirstName() + " " + user.getLastName() : "Unknown User";
    }
    
    public String getEmail() {
        return user != null ? user.getEmail() : null;
    }
    
    public String getPhone() {
        return user != null ? user.getPhone() : null;
    }
    
    public String getFullAddress() {
        return address + ", " + city + ", " + state + " " + postalCode;
    }
    
}