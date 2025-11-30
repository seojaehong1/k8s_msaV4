package com.example.product.controller;

import com.example.product.model.Product;
import com.example.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        log.info("전체 상품 조회 요청");
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        try {
            log.info("상품 조회 요청: ID={}", id);
            return ResponseEntity.ok(productService.getProductById(id));
        } catch (RuntimeException e) {
            log.warn("상품 조회 실패: ID={}, 오류={}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        log.info("상품 생성 요청: name={}", product != null ? product.getName() : null);
        Product created = productService.createProduct(product);
        log.info("상품 생성 성공: ID={}, name={}", created.getId(), created.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        try {
            log.info("상품 수정 요청: ID={}, name={}", id, product != null ? product.getName() : null);
            Product updated = productService.updateProduct(id, product);
            log.info("상품 수정 성공: ID={}", id);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            log.warn("상품 수정 실패: ID={}, 오류={}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        try {
            log.info("상품 삭제 요청: ID={}", id);
            productService.deleteProduct(id);
            log.info("상품 삭제 성공: ID={}", id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            log.warn("상품 삭제 실패: ID={}, 오류={}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<Product>> getProductsByCategory(@PathVariable Long categoryId) {
        log.info("카테고리별 상품 조회 요청: categoryId={}", categoryId);
        return ResponseEntity.ok(productService.getProductsByCategory(categoryId));
    }

    @GetMapping("/available")
    public ResponseEntity<List<Product>> getAvailableProducts() {
        log.info("재고 있는 상품 조회 요청");
        return ResponseEntity.ok(productService.getAvailableProducts());
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<Product> updateProductStock(@PathVariable Long id, @RequestBody Integer stock) {
        try {
            log.info("상품 재고 수정 요청: ID={}, stock={}", id, stock);
            Product updated = productService.updateProductStock(id, stock);
            log.info("상품 재고 수정 성공: ID={}, stock={}", id, stock);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            log.warn("상품 재고 수정 실패: ID={}, 오류={}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
} 