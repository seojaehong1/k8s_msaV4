package com.example.product.controller;

import com.example.product.model.Menu;
import com.example.product.model.MenuCategory;
import com.example.product.service.MenuService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/menus")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    /**
     * 전체 메뉴 조회
     * GET /api/menus
     */
    @GetMapping
    public ResponseEntity<List<Menu>> getAllMenus() {
        log.info("전체 메뉴 조회 요청");
        return ResponseEntity.ok(menuService.getAllMenus());
    }

    /**
     * 판매 가능한 메뉴만 조회
     * GET /api/menus/available
     */
    @GetMapping("/available")
    public ResponseEntity<List<Menu>> getAvailableMenus() {
        log.info("판매 가능한 메뉴 조회 요청");
        return ResponseEntity.ok(menuService.getAvailableMenus());
    }

    /**
     * ID로 메뉴 조회
     * GET /api/menus/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Menu> getMenuById(@PathVariable Long id) {
        try {
            log.info("메뉴 조회 요청: ID={}", id);
            return ResponseEntity.ok(menuService.getMenuById(id));
        } catch (RuntimeException e) {
            log.warn("메뉴 조회 실패: ID={}, 오류={}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 메뉴 코드로 조회
     * GET /api/menus/code/{menuCode}
     */
    @GetMapping("/code/{menuCode}")
    public ResponseEntity<Menu> getMenuByCode(@PathVariable String menuCode) {
        try {
            log.info("메뉴 코드로 조회 요청: menuCode={}", menuCode);
            return ResponseEntity.ok(menuService.getMenuByCode(menuCode));
        } catch (RuntimeException e) {
            log.warn("메뉴 코드 조회 실패: menuCode={}, 오류={}", menuCode, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 카테고리별 메뉴 조회
     * GET /api/menus/category/{category}
     * 예: /api/menus/category/COFFEE
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<List<Menu>> getMenusByCategory(@PathVariable MenuCategory category) {
        log.info("카테고리별 메뉴 조회 요청: category={}", category);
        return ResponseEntity.ok(menuService.getMenusByCategory(category));
    }

    /**
     * 메뉴명으로 검색
     * GET /api/menus/search?name=아메리카노
     */
    @GetMapping("/search")
    public ResponseEntity<List<Menu>> searchMenus(@RequestParam String name) {
        log.info("메뉴 검색 요청: name={}", name);
        return ResponseEntity.ok(menuService.searchMenusByName(name));
    }

    /**
     * 가격 범위로 검색
     * GET /api/menus/price?min=2000&max=4000
     */
    @GetMapping("/price")
    public ResponseEntity<List<Menu>> getMenusByPriceRange(
            @RequestParam Integer min,
            @RequestParam Integer max) {
        log.info("가격 범위별 메뉴 조회 요청: min={}, max={}", min, max);
        return ResponseEntity.ok(menuService.getMenusByPriceRange(min, max));
    }

    /**
     * 메뉴 생성 (관리자용)
     * POST /api/menus
     */
    @PostMapping
    public ResponseEntity<Menu> createMenu(@RequestBody Menu menu) {
        try {
            log.info("메뉴 생성 요청: name={}", menu != null ? menu.getName() : null);
            Menu created = menuService.createMenu(menu);
            log.info("메뉴 생성 성공: ID={}, name={}", created.getId(), created.getName());
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            log.warn("메뉴 생성 실패: 오류={}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 메뉴 수정 (관리자용)
     * PUT /api/menus/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Menu> updateMenu(
            @PathVariable Long id,
            @RequestBody Menu menu) {
        try {
            log.info("메뉴 수정 요청: ID={}, name={}", id, menu != null ? menu.getName() : null);
            Menu updated = menuService.updateMenu(id, menu);
            log.info("메뉴 수정 성공: ID={}", id);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            log.warn("메뉴 수정 실패: ID={}, 오류={}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 메뉴 판매 상태 변경 (관리자용)
     * PATCH /api/menus/{id}/availability?available=true
     */
    @PatchMapping("/{id}/availability")
    public ResponseEntity<Menu> updateAvailability(
            @PathVariable Long id,
            @RequestParam Boolean available) {
        try {
            log.info("메뉴 판매 상태 변경 요청: ID={}, available={}", id, available);
            Menu updated = menuService.updateAvailability(id, available);
            log.info("메뉴 판매 상태 변경 성공: ID={}, available={}", id, available);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            log.warn("메뉴 판매 상태 변경 실패: ID={}, 오류={}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 메뉴 재고 조정 (관리자용)
     * PATCH /api/menus/{id}/stock?quantity=10&type=increase
     */
    @PatchMapping("/{id}/stock")
    public ResponseEntity<Void> updateStock(
            @PathVariable Long id,
            @RequestParam Integer quantity,
            @RequestParam String type) {
        try {
            log.info("메뉴 재고 조정 요청: ID={}, quantity={}, type={}", id, quantity, type);
            if ("increase".equals(type)) {
                menuService.increaseStock(id, quantity);
            } else if ("decrease".equals(type)) {
                menuService.decreaseStock(id, quantity);
            } else {
                log.warn("메뉴 재고 조정 실패: 잘못된 type={}", type);
                return ResponseEntity.badRequest().build();
            }
            log.info("메뉴 재고 조정 성공: ID={}, quantity={}, type={}", id, quantity, type);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            log.warn("메뉴 재고 조정 실패: ID={}, 오류={}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 메뉴 삭제 (관리자용)
     * DELETE /api/menus/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMenu(@PathVariable Long id) {
        try {
            log.info("메뉴 삭제 요청: ID={}", id);
            menuService.deleteMenu(id);
            log.info("메뉴 삭제 성공: ID={}", id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.warn("메뉴 삭제 실패: ID={}, 오류={}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
}