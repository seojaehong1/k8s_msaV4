package com.example.gatewayservice.controller;

import com.example.gatewayservice.entity.User;
import com.example.gatewayservice.service.AdminService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        log.info("전체 사용자 조회 요청");
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<Void> updateUser(@PathVariable Long id, @RequestBody User user) {
        try {
            log.info("사용자 수정 요청: ID={}, username={}", id, user != null ? user.getUsername() : null);
            adminService.updateUser(id, user);
            log.info("사용자 수정 성공: ID={}", id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            log.warn("사용자 수정 실패: ID={}, 오류={}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        try {
            log.info("사용자 삭제 요청: ID={}", id);
            adminService.deleteUser(id);
            log.info("사용자 삭제 성공: ID={}", id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            log.warn("사용자 삭제 실패: ID={}, 오류={}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
} 