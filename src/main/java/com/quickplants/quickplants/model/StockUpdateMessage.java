package com.quickplants.quickplants.model;

// import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockUpdateMessage {
    private String type;
    private Long plantId;
    private String name;
    private Integer newStock;
    private String message;
    // private LocalDateTime timestamp;
}