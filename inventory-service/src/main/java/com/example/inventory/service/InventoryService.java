package com.example.inventory.service;

import com.example.inventory.entity.OptionMapping;
import com.example.inventory.entity.RawMaterial;
import com.example.inventory.entity.RecipeMapping;
import com.example.inventory.repository.OptionMappingRepository;
import com.example.inventory.repository.RawMaterialRepository;
import com.example.inventory.repository.RecipeMappingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryService {

    private final RawMaterialRepository rawMaterialRepository;
    private final RecipeMappingRepository recipeMappingRepository;
    private final OptionMappingRepository optionMappingRepository;

    /**
     * 재고 확인 (동기 사전 검증용)
     * 메뉴의 레시피와 옵션을 조회하여 필요한 모든 원재료의 가용성을 확인
     * 
     * @param menuId 메뉴 ID
     * @param quantity 수량
     * @param options 옵션 (JSON String 또는 쉼표 구분 문자열)
     * @return 재고 확인 결과 Map
     */
    public Map<String, Object> checkStock(Long menuId, Integer quantity, String options) {
        Map<String, Object> response = new HashMap<>();
        
        // 메뉴의 레시피 조회
        List<RecipeMapping> recipeMappings = recipeMappingRepository.findByMenuId(menuId);
        
        if (recipeMappings.isEmpty()) {
            log.warn("레시피 정보를 찾을 수 없음: 메뉴 ID={}", menuId);
            response.put("available", false);
            response.put("message", "레시피 정보를 찾을 수 없습니다.");
            return response;
        }
        
        // 필요한 원재료와 수량 계산 (기본 레시피)
        Map<Long, Double> requiredMaterials = new HashMap<>();
        for (RecipeMapping mapping : recipeMappings) {
            Long rawMaterialId = mapping.getRawMaterialId();
            Double requiredQty = mapping.getRequiredQuantity() * quantity;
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
                
                log.debug("옵션 재료 추가: {} -> 원재료 ID {}, 추가 수량: {}", 
                    optionMapping.getOptionName(), rawMaterialId, additionalQty);
            }
        }
        
        // 원재료 가용성 검증
        Map<String, Object> materialStatus = new HashMap<>();
        boolean allAvailable = true;
        StringBuilder messageBuilder = new StringBuilder();
        
        for (Map.Entry<Long, Double> entry : requiredMaterials.entrySet()) {
            Long rawMaterialId = entry.getKey();
            Double requiredQty = entry.getValue();
            
            RawMaterial rawMaterial = rawMaterialRepository.findById(rawMaterialId)
                    .orElse(null);
            
            if (rawMaterial == null) {
                log.error("원재료를 찾을 수 없음: ID {}", rawMaterialId);
                allAvailable = false;
                messageBuilder.append("원재료 ID ").append(rawMaterialId).append("를 찾을 수 없습니다. ");
                continue;
            }
            
            int currentStock = rawMaterial.getCurrentStock();
            int requiredStock = requiredQty.intValue();
            boolean materialAvailable = currentStock >= requiredStock;
            
            Map<String, Object> materialInfo = new HashMap<>();
            materialInfo.put("name", rawMaterial.getName());
            materialInfo.put("required", requiredStock);
            materialInfo.put("current", currentStock);
            materialInfo.put("unit", rawMaterial.getUnit());
            materialInfo.put("available", materialAvailable);
            
            materialStatus.put(rawMaterial.getName(), materialInfo);
            
            if (!materialAvailable) {
                log.warn("원재료 부족: {} (필요: {}{}, 현재: {}{})", 
                    rawMaterial.getName(), requiredStock, rawMaterial.getUnit(), 
                    currentStock, rawMaterial.getUnit());
                allAvailable = false;
                messageBuilder.append(rawMaterial.getName())
                        .append(" 부족 (필요: ").append(requiredStock)
                        .append(rawMaterial.getUnit()).append(", 현재: ")
                        .append(currentStock).append(rawMaterial.getUnit()).append("). ");
            }
        }
        
        response.put("available", allAvailable);
        response.put("menuId", menuId);
        response.put("quantity", quantity);
        response.put("options", options);
        response.put("materials", materialStatus);
        
        if (allAvailable) {
            response.put("message", "모든 원재료가 충분합니다.");
            log.info("재고 확인 성공: 메뉴 ID={}, 수량={}", menuId, quantity);
        } else {
            response.put("message", messageBuilder.toString().trim());
            log.warn("재고 부족: 메뉴 ID={}, 수량={}, 메시지={}", menuId, quantity, messageBuilder.toString());
        }
        
        return response;
    }
    
    /**
     * 옵션 문자열 파싱
     * JSON 배열 또는 쉼표 구분 문자열을 리스트로 변환
     * 
     * @param options 옵션 문자열
     * @return 옵션 이름 리스트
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
                log.warn("JSON 파싱 실패, 쉼표 구분으로 처리: {}", options);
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

    /**
     * 원재료 조회
     * 
     * @param id 원재료 ID
     * @return 원재료
     */
    public RawMaterial getRawMaterial(Long id) {
        return rawMaterialRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("원재료를 찾을 수 없습니다. ID: " + id));
    }

    /**
     * 전체 원재료 조회
     * 
     * @return 원재료 리스트
     */
    public List<RawMaterial> getAllRawMaterials() {
        return rawMaterialRepository.findAll();
    }

    /**
     * 레시피 조회
     * 
     * @param menuId 메뉴 ID
     * @return 레시피 매핑 리스트
     */
    public List<RecipeMapping> getRecipe(Long menuId) {
        return recipeMappingRepository.findByMenuId(menuId);
    }
}

