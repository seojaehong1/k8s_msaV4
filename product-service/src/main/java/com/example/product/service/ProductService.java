package com.example.product.service;

import com.example.product.model.Product;
import com.example.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        log.debug("상품 조회: ID={}", id);
        return productRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("상품을 찾을 수 없음: ID={}", id);
                    return new RuntimeException("상품을 찾을 수 없습니다. ID: " + id);
                });
    }

    @Transactional
    public Product createProduct(Product product) {
        log.debug("상품 생성: name={}", product != null ? product.getName() : null);
        Product saved = productRepository.save(product);
        log.info("상품 생성 완료: ID={}, name={}", saved.getId(), saved.getName());
        return saved;
    }

    @Transactional
    public Product updateProduct(Long id, Product product) {
        log.debug("상품 수정: ID={}, name={}", id, product != null ? product.getName() : null);
        Product existingProduct = getProductById(id);
        product.setId(id);
        Product saved = productRepository.save(product);
        log.info("상품 수정 완료: ID={}", id);
        return saved;
    }

    @Transactional
    public void deleteProduct(Long id) {
        log.debug("상품 삭제: ID={}", id);
        Product product = getProductById(id);
        productRepository.delete(product);
        log.info("상품 삭제 완료: ID={}", id);
    }

    public List<Product> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }

    public List<Product> getAvailableProducts() {
        return productRepository.findByStockGreaterThan(0);
    }

    @Transactional
    public Product updateProductStock(Long id, Integer stock) {
        log.debug("상품 재고 수정: ID={}, stock={}", id, stock);
        Product product = getProductById(id);
        product.setStock(stock);
        Product saved = productRepository.save(product);
        log.info("상품 재고 수정 완료: ID={}, stock={}", id, stock);
        return saved;
    }
}

