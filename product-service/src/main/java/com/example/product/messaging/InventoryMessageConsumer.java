package com.example.product.messaging;

import com.example.product.repository.MenuRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class InventoryMessageConsumer {

    @Autowired
    private MenuRepository menuRepository;

    @RabbitListener(queues = "menu.stock.exhausted")
    public void handleMenuStockExhausted(MenuStockExhaustedEvent event) {
        System.out.println("품절 이벤트 수신: 메뉴 ID " + event.getMenuId());

        menuRepository.findById(event.getMenuId())
                .ifPresentOrElse(
                        menu -> {
                            menu.setAvailable(false);
                            menuRepository.save(menu);
                            System.out.println("메뉴 품절 처리 완료: " + menu.getName() + " (ID: " + event.getMenuId() + ")");
                        },
                        () -> System.err.println("메뉴를 찾을 수 없음: ID " + event.getMenuId())
                );
    }
}

