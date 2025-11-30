package com.example.inventory.messaging;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MenuStockExhaustedEvent {
    private Long menuId;
    private LocalDateTime timestamp;
}

