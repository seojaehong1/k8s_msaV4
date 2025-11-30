package com.example.notification.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationMessageConsumer {

    @RabbitListener(queues = "inventory.low")
    public void handleInventoryLow(InventoryLowEvent event) {
        System.out.println("========================================");
        System.out.println("⚠️  재고 부족 알림");
        System.out.println("원재료 ID: " + event.getRawMaterialId());
        System.out.println("원재료명: " + event.getRawMaterialName());
        System.out.println("현재 재고: " + event.getCurrentStock());
        System.out.println("발생 시간: " + event.getTimestamp());
        System.out.println("========================================");
        
        // 실제 운영 환경에서는 여기서 이메일, SMS, 슬랙 알림 등을 발송
        // 예: emailService.sendLowStockAlert(event);
        // 예: slackService.sendNotification(event);
    }
}

