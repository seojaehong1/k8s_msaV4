package com.example.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "OPTION_MAPPING")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OptionMapping {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "option_name", nullable = false, length = 100)
    private String optionName;  // 옵션명 (예: "샷추가(+600)", "바닐라시럽추가(+500)")
    
    @Column(name = "raw_material_id", nullable = false)
    private Long rawMaterialId;  // 추가로 소모되는 원재료 ID
    
    @Column(name = "additional_quantity", nullable = false)
    private Double additionalQuantity;  // 추가로 소모되는 수량 (음수 가능: 차감/제거 옵션)
    
    @Column(name = "unit", length = 20)
    private String unit;  // 단위 (g, ml, ea 등)
}

