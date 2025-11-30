package com.example.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "MENU_FAILURE_COUNTER")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuFailureCounter {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "menu_id", nullable = false, unique = true)
    private Long menuId;  // 메뉴 ID
    
    @Column(name = "failure_count", nullable = false)
    private Integer failureCount = 0;  // 재고 차감 실패 횟수 (5회 시 품절 처리)
}

