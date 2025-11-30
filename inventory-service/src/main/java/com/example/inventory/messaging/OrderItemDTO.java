package com.example.inventory.messaging;

import lombok.Data;

@Data
public class OrderItemDTO {
    private Long id;
    private Long menuId;  // OrderItem의 menuId 사용
    private String menuName;
    private String menuCode;
    private Integer quantity;
    private Integer price;
    private Integer preparationTime;
    private String options;  // 추가 옵션 (샷 추가, 시럽 추가 등) - JSON String 또는 쉼표 구분 문자열
}

