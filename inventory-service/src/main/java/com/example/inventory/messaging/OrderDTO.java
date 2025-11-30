package com.example.inventory.messaging;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderDTO {
    private Long id;
    private Long userId;
    private String customerName;
    private String customerEmail;
    private LocalDateTime orderDate;
    private String status;
    private Integer totalPrice;
    private List<OrderItemDTO> orderItems;
}

