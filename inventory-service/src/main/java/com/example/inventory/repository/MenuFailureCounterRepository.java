package com.example.inventory.repository;

import com.example.inventory.entity.MenuFailureCounter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MenuFailureCounterRepository extends JpaRepository<MenuFailureCounter, Long> {
    Optional<MenuFailureCounter> findByMenuId(Long menuId);
}

