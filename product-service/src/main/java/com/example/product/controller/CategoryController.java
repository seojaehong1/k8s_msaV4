package com.example.product.controller;

import com.example.product.model.Category;
import com.example.product.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<List<Category>> getAllCategories() {
        log.info("전체 카테고리 조회 요청");
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategoryById(@PathVariable Long id) {
        try {
            log.info("카테고리 조회 요청: ID={}", id);
            return ResponseEntity.ok(categoryService.getCategoryById(id));
        } catch (RuntimeException e) {
            log.warn("카테고리 조회 실패: ID={}, 오류={}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Category>> getCategoriesByType(@PathVariable String type) {
        log.info("타입별 카테고리 조회 요청: type={}", type);
        return ResponseEntity.ok(categoryService.getCategoriesByType(type));
    }

    @PostMapping
    public ResponseEntity<Category> createCategory(@RequestBody Category category) {
        log.info("카테고리 생성 요청: name={}", category != null ? category.getName() : null);
        Category created = categoryService.createCategory(category);
        log.info("카테고리 생성 성공: ID={}, name={}", created.getId(), created.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Category> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        try {
            log.info("카테고리 수정 요청: ID={}, name={}", id, category != null ? category.getName() : null);
            Category updated = categoryService.updateCategory(id, category);
            log.info("카테고리 수정 성공: ID={}", id);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            log.warn("카테고리 수정 실패: ID={}, 오류={}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        try {
            log.info("카테고리 삭제 요청: ID={}", id);
            categoryService.deleteCategory(id);
            log.info("카테고리 삭제 성공: ID={}", id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            log.warn("카테고리 삭제 실패: ID={}, 오류={}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
}

