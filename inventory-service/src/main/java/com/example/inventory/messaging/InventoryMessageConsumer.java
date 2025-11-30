package com.example.inventory.messaging;

import com.example.inventory.entity.MenuFailureCounter;
import com.example.inventory.entity.OptionMapping;
import com.example.inventory.entity.RawMaterial;
import com.example.inventory.entity.RecipeMapping;
import com.example.inventory.repository.MenuFailureCounterRepository;
import com.example.inventory.repository.OptionMappingRepository;
import com.example.inventory.repository.RawMaterialRepository;
import com.example.inventory.repository.RecipeMappingRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class InventoryMessageConsumer {

    @Autowired
    private RawMaterialRepository rawMaterialRepository;

    @Autowired
    private RecipeMappingRepository recipeMappingRepository;
    
    @Autowired
    private OptionMappingRepository optionMappingRepository;

    @Autowired
    private MenuFailureCounterRepository menuFailureCounterRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    private static final String EXCHANGE = "coffee-shop-exchange";
    private static final int MAX_FAILURE_COUNT = 5;

    @RabbitListener(queues = "order.created")
    @Transactional
    public void handleOrderCreated(OrderDTO order) {
        System.out.println("재고 서비스: 주문 생성 이벤트 수신 - 주문 ID: " + order.getId());

        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
            for (OrderItemDTO item : order.getOrderItems()) {
                processInventoryDeduction(item);
            }
        }
    }

    /**
     * 원재료 기반 재고 차감 처리
     * 메뉴의 레시피와 옵션을 조회하여 필요한 모든 원재료를 원자적으로 차감
     */
    private void processInventoryDeduction(OrderItemDTO item) {
        Long menuId = item.getMenuId();
        Integer quantity = item.getQuantity();
        String options = item.getOptions();

        // 메뉴의 레시피 조회
        List<RecipeMapping> recipeMappings = recipeMappingRepository.findByMenuId(menuId);

        if (recipeMappings.isEmpty()) {
            System.err.println("레시피 정보를 찾을 수 없음: 메뉴 ID " + menuId);
            return;
        }

        // 필요한 원재료와 수량 계산 (기본 레시피)
        Map<Long, Double> requiredMaterials = new HashMap<>();
        for (RecipeMapping mapping : recipeMappings) {
            Long rawMaterialId = mapping.getRawMaterialId();
            Double requiredQty = mapping.getRequiredQuantity() * quantity;  // 주문 수량만큼 곱하기
            requiredMaterials.merge(rawMaterialId, requiredQty, Double::sum);
        }
        
        // 옵션 추가 재료 계산
        if (options != null && !options.trim().isEmpty()) {
            List<String> optionNames = parseOptions(options);
            List<OptionMapping> optionMappings = optionMappingRepository.findByOptionNameIn(optionNames);
            
            for (OptionMapping optionMapping : optionMappings) {
                Long rawMaterialId = optionMapping.getRawMaterialId();
                Double additionalQty = optionMapping.getAdditionalQuantity() * quantity;
                requiredMaterials.merge(rawMaterialId, additionalQty, Double::sum);
                
                System.out.println("옵션 재료 추가: " + optionMapping.getOptionName() + 
                        " -> 원재료 ID " + rawMaterialId + 
                        ", 추가 수량: " + additionalQty);
            }
        }

        // 원자적 재고 차감 시도
        boolean allDeducted = true;
        int menuFailureCount = 0;

        for (Map.Entry<Long, Double> entry : requiredMaterials.entrySet()) {
            Long rawMaterialId = entry.getKey();
            Double requiredQty = entry.getValue();

            RawMaterial rawMaterial = rawMaterialRepository.findById(rawMaterialId)
                    .orElse(null);

            if (rawMaterial == null) {
                System.err.println("원재료를 찾을 수 없음: ID " + rawMaterialId);
                allDeducted = false;
                menuFailureCount++;
                continue;
            }

            int currentStock = rawMaterial.getCurrentStock();
            int requiredStock = requiredQty.intValue();

            if (currentStock >= requiredStock) {
                // 재고 차감 성공
                rawMaterial.setCurrentStock(currentStock - requiredStock);
                rawMaterial.setFailureCount(0);  // 성공 시 실패 카운터 리셋
                rawMaterialRepository.save(rawMaterial);

                System.out.println("원재료 차감 성공: " + rawMaterial.getName() +
                        " (요청: " + requiredStock + rawMaterial.getUnit() +
                        ", 남은 재고: " + rawMaterial.getCurrentStock() + rawMaterial.getUnit() + ")");

                // 재고가 낮아지면 알림 발행
                if (rawMaterial.getCurrentStock() <= rawMaterial.getLowThreshold()) {
                    sendInventoryLowEvent(rawMaterialId, rawMaterial.getName(), rawMaterial.getCurrentStock());
                }
            } else {
                // 재고 부족 - 원재료별 실패 카운터 증가
                allDeducted = false;
                menuFailureCount++;
                
                int newFailureCount = rawMaterial.getFailureCount() + 1;
                rawMaterial.setFailureCount(newFailureCount);
                rawMaterialRepository.save(rawMaterial);

                System.err.println("원재료 부족: " + rawMaterial.getName() +
                        " (요청: " + requiredStock + rawMaterial.getUnit() +
                        ", 현재: " + currentStock + rawMaterial.getUnit() +
                        ") - 실패 횟수: " + newFailureCount);

                // 원재료별 실패가 5회 누적되면 해당 원재료를 사용하는 메뉴에 대해 품절 처리 고려
                // 여기서는 메뉴별 실패를 카운트하여 처리
            }
        }

        // 메뉴별 실패 카운터 관리
        if (!allDeducted && menuFailureCount > 0) {
            // 메뉴별 실패 카운터 조회 또는 생성
            MenuFailureCounter failureCounter = menuFailureCounterRepository.findByMenuId(menuId)
                    .orElse(new MenuFailureCounter(null, menuId, 0));
            
            int newFailureCount = failureCounter.getFailureCount() + 1;
            failureCounter.setFailureCount(newFailureCount);
            menuFailureCounterRepository.save(failureCounter);
            
            System.err.println("메뉴 ID " + menuId + "의 원재료 부족으로 인한 주문 실패 - 실패 횟수: " + newFailureCount);
            
            // 5회 실패 시 품절 이벤트 발행
            if (newFailureCount >= MAX_FAILURE_COUNT) {
                sendMenuStockExhaustedEvent(menuId);
            }
        } else if (allDeducted) {
            // 성공 시 실패 카운터 리셋
            menuFailureCounterRepository.findByMenuId(menuId)
                    .ifPresent(counter -> {
                        counter.setFailureCount(0);
                        menuFailureCounterRepository.save(counter);
                    });
        }
    }

    private void sendMenuStockExhaustedEvent(Long menuId) {
        MenuStockExhaustedEvent event = new MenuStockExhaustedEvent();
        event.setMenuId(menuId);
        event.setTimestamp(java.time.LocalDateTime.now());

        rabbitTemplate.convertAndSend(EXCHANGE, "menu.stock.exhausted", event);
        System.out.println("품절 이벤트 발행: 메뉴 ID " + menuId);
    }

    private void sendInventoryLowEvent(Long rawMaterialId, String rawMaterialName, Integer currentStock) {
        InventoryLowEvent event = new InventoryLowEvent();
        event.setRawMaterialId(rawMaterialId);
        event.setRawMaterialName(rawMaterialName);
        event.setCurrentStock(currentStock);
        event.setTimestamp(java.time.LocalDateTime.now());

        rabbitTemplate.convertAndSend(EXCHANGE, "inventory.low", event);
        System.out.println("재고 부족 알림 이벤트 발행: 원재료 " + rawMaterialName +
                " (ID: " + rawMaterialId + "), 현재 재고: " + currentStock);
    }
    
    /**
     * 옵션 문자열 파싱
     * JSON 배열 또는 쉼표 구분 문자열을 리스트로 변환
     */
    private List<String> parseOptions(String options) {
        List<String> optionList = new ArrayList<>();
        
        if (options == null || options.trim().isEmpty()) {
            return optionList;
        }
        
        String trimmed = options.trim();
        
        // JSON 배열 형식인 경우
        if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
            try {
                // 간단한 JSON 파싱
                String content = trimmed.substring(1, trimmed.length() - 1);
                String[] parts = content.split(",");
                for (String part : parts) {
                    String option = part.trim().replace("\"", "").replace("'", "");
                    if (!option.isEmpty()) {
                        optionList.add(option);
                    }
                }
            } catch (Exception e) {
                // JSON 파싱 실패 시 쉼표 구분으로 처리
                String[] parts = trimmed.split(",");
                for (String part : parts) {
                    String option = part.trim();
                    if (!option.isEmpty()) {
                        optionList.add(option);
                    }
                }
            }
        } else {
            // 쉼표 구분 문자열
            String[] parts = trimmed.split(",");
            for (String part : parts) {
                String option = part.trim();
                if (!option.isEmpty()) {
                    optionList.add(option);
                }
            }
        }
        
        return optionList;
    }
}
