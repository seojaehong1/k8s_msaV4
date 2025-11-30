package com.example.inventory.repository;

import com.example.inventory.entity.RecipeMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecipeMappingRepository extends JpaRepository<RecipeMapping, Long> {
    List<RecipeMapping> findByMenuId(Long menuId);
    List<RecipeMapping> findByRawMaterialId(Long rawMaterialId);
}

