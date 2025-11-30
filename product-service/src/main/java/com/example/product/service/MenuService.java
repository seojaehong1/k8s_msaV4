package com.example.product.service;

import com.example.product.model.Menu;
import com.example.product.model.MenuCategory;
import com.example.product.repository.MenuRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MenuService {

    private final MenuRepository menuRepository;

    // 전체 메뉴 조회
    public List<Menu> getAllMenus() {
        return menuRepository.findAll();
    }

    // 판매 가능한 메뉴만 조회
    public List<Menu> getAvailableMenus() {
        return menuRepository.findByAvailableTrue();
    }

    // ID로 메뉴 조회
    public Menu getMenuById(Long id) {
        log.debug("메뉴 조회: ID={}", id);
        return menuRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("메뉴를 찾을 수 없음: ID={}", id);
                    return new RuntimeException("메뉴를 찾을 수 없습니다. ID: " + id);
                });
    }

    // 메뉴 코드로 조회
    public Menu getMenuByCode(String menuCode) {
        log.debug("메뉴 코드로 조회: menuCode={}", menuCode);
        return menuRepository.findByMenuCode(menuCode)
                .orElseThrow(() -> {
                    log.warn("메뉴를 찾을 수 없음: menuCode={}", menuCode);
                    return new RuntimeException("메뉴를 찾을 수 없습니다. 코드: " + menuCode);
                });
    }

    // 카테고리별 메뉴 조회
    public List<Menu> getMenusByCategory(MenuCategory category) {
        return menuRepository.findByCategoryAndAvailableTrue(category);
    }

    // 메뉴명으로 검색
    public List<Menu> searchMenusByName(String name) {
        return menuRepository.findByNameContaining(name);
    }

    // 가격 범위로 검색
    public List<Menu> getMenusByPriceRange(Integer minPrice, Integer maxPrice) {
        return menuRepository.findByPriceBetween(minPrice, maxPrice);
    }

    // 메뉴 생성
    @Transactional
    public Menu createMenu(Menu menu) {
        log.debug("메뉴 생성: name={}, menuCode={}", 
            menu != null ? menu.getName() : null, 
            menu != null ? menu.getMenuCode() : null);
        
        // 메뉴 코드 중복 체크
        if (menuRepository.findByMenuCode(menu.getMenuCode()).isPresent()) {
            log.warn("메뉴 생성 실패: 이미 존재하는 메뉴 코드 - menuCode={}", menu.getMenuCode());
            throw new RuntimeException("이미 존재하는 메뉴 코드입니다: " + menu.getMenuCode());
        }
        
        Menu saved = menuRepository.save(menu);
        log.info("메뉴 생성 완료: ID={}, name={}, menuCode={}", saved.getId(), saved.getName(), saved.getMenuCode());
        return saved;
    }

    // 메뉴 수정
    @Transactional
    public Menu updateMenu(Long id, Menu menuDetails) {
        log.debug("메뉴 수정: ID={}, name={}", id, menuDetails != null ? menuDetails.getName() : null);
        Menu menu = getMenuById(id);

        menu.setName(menuDetails.getName());
        menu.setCategory(menuDetails.getCategory());
        menu.setPrice(menuDetails.getPrice());
        menu.setCapacity(menuDetails.getCapacity());
        menu.setAllergyInfo(menuDetails.getAllergyInfo());
        menu.setDescription(menuDetails.getDescription());
        menu.setStock(menuDetails.getStock());
        menu.setTemperature(menuDetails.getTemperature());
        menu.setAvailable(menuDetails.getAvailable());
        menu.setPreparationTime(menuDetails.getPreparationTime());

        Menu saved = menuRepository.save(menu);
        log.info("메뉴 수정 완료: ID={}", id);
        return saved;
    }

    // 메뉴 재고 감소
    @Transactional
    public void decreaseStock(Long menuId, Integer quantity) {
        log.debug("메뉴 재고 감소: menuId={}, quantity={}", menuId, quantity);
        Menu menu = getMenuById(menuId);

        if (menu.getStock() < quantity) {
            log.warn("재고 부족: menuId={}, name={}, 현재 재고={}, 요청 수량={}", 
                menuId, menu.getName(), menu.getStock(), quantity);
            throw new RuntimeException("재고가 부족합니다. 메뉴: " + menu.getName() + ", 현재 재고: " + menu.getStock());
        }

        menu.setStock(menu.getStock() - quantity);

        // 재고가 0이면 판매 중지
        if (menu.getStock() == 0) {
            log.info("재고 소진으로 판매 중지: menuId={}, name={}", menuId, menu.getName());
            menu.setAvailable(false);
        }

        menuRepository.save(menu);
        log.info("메뉴 재고 감소 완료: menuId={}, name={}, 남은 재고={}", menuId, menu.getName(), menu.getStock());
    }

    // 메뉴 재고 증가
    @Transactional
    public void increaseStock(Long menuId, Integer quantity) {
        log.debug("메뉴 재고 증가: menuId={}, quantity={}", menuId, quantity);
        Menu menu = getMenuById(menuId);
        menu.setStock(menu.getStock() + quantity);

        // 재고가 생기면 판매 가능으로 변경
        if (menu.getStock() > 0 && !menu.getAvailable()) {
            log.info("재고 확보로 판매 재개: menuId={}, name={}, 재고={}", menuId, menu.getName(), menu.getStock());
            menu.setAvailable(true);
        }

        menuRepository.save(menu);
        log.info("메뉴 재고 증가 완료: menuId={}, name={}, 현재 재고={}", menuId, menu.getName(), menu.getStock());
    }

    // 메뉴 판매 상태 변경
    @Transactional
    public Menu updateAvailability(Long id, Boolean available) {
        log.debug("메뉴 판매 상태 변경: ID={}, available={}", id, available);
        Menu menu = getMenuById(id);
        menu.setAvailable(available);
        Menu saved = menuRepository.save(menu);
        log.info("메뉴 판매 상태 변경 완료: ID={}, name={}, available={}", id, saved.getName(), available);
        return saved;
    }

    // 메뉴 삭제
    @Transactional
    public void deleteMenu(Long id) {
        log.debug("메뉴 삭제: ID={}", id);
        Menu menu = getMenuById(id);
        menuRepository.delete(menu);
        log.info("메뉴 삭제 완료: ID={}, name={}", id, menu.getName());
    }
}