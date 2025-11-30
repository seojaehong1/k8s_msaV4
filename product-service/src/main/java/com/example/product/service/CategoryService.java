package com.example.product.service;

import com.example.product.model.Category;
import com.example.product.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Category getCategoryById(Long id) {
        log.debug("카테고리 조회: ID={}", id);
        return categoryRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("카테고리를 찾을 수 없음: ID={}", id);
                    return new RuntimeException("카테고리를 찾을 수 없습니다. ID: " + id);
                });
    }

    public List<Category> getCategoriesByType(String type) {
        log.debug("타입별 카테고리 조회: type={}", type);
        return categoryRepository.findByType(type);
    }

    @Transactional
    public Category createCategory(Category category) {
        log.debug("카테고리 생성: name={}", category != null ? category.getName() : null);
        Category saved = categoryRepository.save(category);
        log.info("카테고리 생성 완료: ID={}, name={}", saved.getId(), saved.getName());
        return saved;
    }

    @Transactional
    public Category updateCategory(Long id, Category category) {
        log.debug("카테고리 수정: ID={}, name={}", id, category != null ? category.getName() : null);
        Category existingCategory = getCategoryById(id);
        category.setId(id);
        Category saved = categoryRepository.save(category);
        log.info("카테고리 수정 완료: ID={}", id);
        return saved;
    }

    @Transactional
    public void deleteCategory(Long id) {
        log.debug("카테고리 삭제: ID={}", id);
        Category category = getCategoryById(id);
        categoryRepository.delete(category);
        log.info("카테고리 삭제 완료: ID={}", id);
    }
}

