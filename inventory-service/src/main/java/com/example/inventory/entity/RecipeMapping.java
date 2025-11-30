package com.example.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "RECIPE_MAPPING", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"menu_id", "raw_material_id"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecipeMapping {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "menu_id", nullable = false)
    private Long menuId;  // 메뉴 ID
    
    @Column(name = "raw_material_id", nullable = false)
    private Long rawMaterialId;  // 원재료 ID
    
    @Column(name = "required_quantity", nullable = false)
    private Double requiredQuantity;  // 필요 수량 (단위: unit)
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "raw_material_id", insertable = false, updatable = false)
    private RawMaterial rawMaterial;  // 원재료 정보 (조회용)
}

