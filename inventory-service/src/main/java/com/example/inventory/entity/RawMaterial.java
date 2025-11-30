package com.example.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "RAW_MATERIAL")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterial {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "raw_material_id")
    private Long rawMaterialId;
    
    @Column(nullable = false, length = 100)
    private String name;  // 원재료명 (예: 원두, 우유, 시럽 등)
    
    @Column(name = "current_stock", nullable = false)
    private Integer currentStock = 0;  // 현재 재고
    
    @Column(nullable = false, length = 20)
    private String unit;  // 단위 (예: g, ml, 개)
    
    @Column(name = "failure_count", nullable = false)
    private Integer failureCount = 0;  // 재고 차감 실패 횟수 (5회 시 품절 처리)
    
    @Column(name = "low_threshold", nullable = false)
    private Integer lowThreshold = 100;  // 재고 부족 알림 임계값
}

