package com.example.order.messaging;

import lombok.Data;

@Data
public class OrderItemDTO {
    private Long id;
    private Long menuId;
    private String menuName;
    private String menuCode;
    private Integer quantity;
    private Integer price;
    private Integer preparationTime;
    private String options;
}

