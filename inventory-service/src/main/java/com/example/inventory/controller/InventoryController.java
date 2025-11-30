package com.example.inventory.controller;

import com.example.inventory.entity.RecipeMapping;
import com.example.inventory.entity.RawMaterial;
import com.example.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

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
        try {
            log.info("재고 확인 요청: 메뉴 ID={}, 수량={}, 옵션={}", menuId, quantity, options);
            Map<String, Object> response = inventoryService.checkStock(menuId, quantity, options);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("재고 확인 중 오류 발생: 메뉴 ID={}", menuId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 원재료 조회 API
     * GET /api/inventory/raw-material/{id}
     */
    @GetMapping("/raw-material/{id}")
    public ResponseEntity<RawMaterial> getRawMaterial(@PathVariable Long id) {
        try {
            RawMaterial rawMaterial = inventoryService.getRawMaterial(id);
            return ResponseEntity.ok(rawMaterial);
        } catch (RuntimeException e) {
            log.warn("원재료 조회 실패: ID={}, 오류={}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 전체 원재료 조회
     * GET /api/inventory/raw-materials
     */
    @GetMapping("/raw-materials")
    public ResponseEntity<List<RawMaterial>> getAllRawMaterials() {
        return ResponseEntity.ok(inventoryService.getAllRawMaterials());
    }

    /**
     * 레시피 조회 API
     * GET /api/inventory/recipe/{menuId}
     */
    @GetMapping("/recipe/{menuId}")
    public ResponseEntity<List<RecipeMapping>> getRecipe(@PathVariable Long menuId) {
        return ResponseEntity.ok(inventoryService.getRecipe(menuId));
    }
}
