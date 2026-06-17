package com.quickplants.quickplants.model;

import java.math.BigDecimal;
import java.util.List;

// import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
// import jakarta.persistence.Lob;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Plant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private int stock;

    public Plant (String name, int stock) {
       this.name = name;
       this.stock = stock; 
    }

    // @Lob //Large Objects - Byte as String
    // @Column(columnDefinition = "mediumblob")
    private String image;

    private String description;

    private BigDecimal price;

    // A collection of OrderItems
    // @OneToMany(mappedBy = "plant")
    // private List<OrderItem> orderItems;

    private String category;

}