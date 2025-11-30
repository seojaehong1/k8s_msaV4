package com.example.notification.messaging;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class InventoryLowEvent {
    private Long rawMaterialId;  // 원재료 ID
    private String rawMaterialName;  // 원재료명
    private Integer currentStock;  // 현재 재고
    private LocalDateTime timestamp;
}

