package com.example.order.messaging;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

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

    // Order 엔티티를 OrderDTO로 변환
    public static OrderDTO from(com.example.order.model.Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setUserId(order.getUserId());
        dto.setCustomerName(order.getCustomerName());
        dto.setCustomerEmail(order.getCustomerEmail());
        dto.setOrderDate(order.getOrderDate());
        dto.setStatus(order.getStatus() != null ? order.getStatus().name() : null);
        dto.setTotalPrice(order.getTotalPrice());
        
        // OrderItem을 OrderItemDTO로 변환
        if (order.getOrderItems() != null) {
            dto.setOrderItems(order.getOrderItems().stream()
                .map(item -> {
                    OrderItemDTO itemDto = new OrderItemDTO();
                    itemDto.setId(item.getId());
                    itemDto.setMenuId(item.getMenuId());
                    itemDto.setMenuName(item.getMenuName());
                    itemDto.setMenuCode(item.getMenuCode());
                    itemDto.setQuantity(item.getQuantity());
                    itemDto.setPrice(item.getPrice());
                    itemDto.setPreparationTime(item.getPreparationTime());
                    itemDto.setOptions(item.getOptions());
                    return itemDto;
                })
                .collect(Collectors.toList()));
        }
        
        return dto;
    }
}

