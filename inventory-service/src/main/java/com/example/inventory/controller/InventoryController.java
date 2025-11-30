package com.example.inventory.controller;

import com.example.inventory.entity.OptionMapping;
import com.example.inventory.entity.RawMaterial;
import com.example.inventory.entity.RecipeMapping;
import com.example.inventory.repository.OptionMappingRepository;
import com.example.inventory.repository.RawMaterialRepository;
import com.example.inventory.repository.RecipeMappingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    @Autowired
    private RawMaterialRepository rawMaterialRepository;

    @Autowired
    private RecipeMappingRepository recipeMappingRepository;
    
    @Autowired
    private OptionMappingRepository optionMappingRepository;

    /**
     * 재고 확인 API (동기 사전 검증용)
     * 메뉴의 레시피와 옵션을 조회하여 필요한 모든 원재료의 가용성을 확인
     * GET /api/inventory/check-stock?menuId={id}&quantity={qty}&options={options}
     * options: JSON String 또는 쉼표 구분 문자열 (예: "샷추가(+600),바닐라시럽추가(+500)")
     */
    @GetMapping("/check-stock")
    public ResponseEntity<Map<String, Object>> checkStock(
            @RequestParam Long menuId,
            @RequestParam Integer quantity,
            @RequestParam(required = false) String options) {
        
        Map<String, Object> response = new HashMap<>();
        
        // 메뉴의 레시피 조회
        List<RecipeMapping> recipeMappings = recipeMappingRepository.findByMenuId(menuId);
        
        if (recipeMappings.isEmpty()) {
            response.put("available", false);
            response.put("message", "레시피 정보를 찾을 수 없습니다.");
            return ResponseEntity.ok(response);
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
        } else {
            response.put("message", messageBuilder.toString().trim());
        }
        
        return ResponseEntity.ok(response);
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
                // 간단한 JSON 파싱 (Jackson 사용 가능하지만 여기서는 간단히 처리)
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

    /**
     * 원재료 조회 API
     * GET /api/inventory/raw-material/{id}
     */
    @GetMapping("/raw-material/{id}")
    public ResponseEntity<RawMaterial> getRawMaterial(@PathVariable Long id) {
        return rawMaterialRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 전체 원재료 조회
     * GET /api/inventory/raw-materials
     */
    @GetMapping("/raw-materials")
    public ResponseEntity<Iterable<RawMaterial>> getAllRawMaterials() {
        return ResponseEntity.ok(rawMaterialRepository.findAll());
    }

    /**
     * 레시피 조회 API
     * GET /api/inventory/recipe/{menuId}
     */
    @GetMapping("/recipe/{menuId}")
    public ResponseEntity<List<RecipeMapping>> getRecipe(@PathVariable Long menuId) {
        return ResponseEntity.ok(recipeMappingRepository.findByMenuId(menuId));
    }
}
