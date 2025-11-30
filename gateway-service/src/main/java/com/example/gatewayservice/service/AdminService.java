package com.example.gatewayservice.service;

import com.example.gatewayservice.entity.User;
import com.example.gatewayservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminService {

    private final UserRepository userRepository;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public User updateUser(Long id, User user) {
        log.debug("사용자 수정: ID={}, username={}", id, user != null ? user.getUsername() : null);
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("사용자를 찾을 수 없음: ID={}", id);
                    return new RuntimeException("사용자를 찾을 수 없습니다. ID: " + id);
                });

        existingUser.setUsername(user.getUsername());
        existingUser.setEmail(user.getEmail());
        existingUser.setRole(user.getRole());

        User saved = userRepository.save(existingUser);
        log.info("사용자 수정 완료: ID={}, username={}", id, saved.getUsername());
        return saved;
    }

    @Transactional
    public void deleteUser(Long id) {
        log.debug("사용자 삭제: ID={}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("사용자를 찾을 수 없음: ID={}", id);
                    return new RuntimeException("사용자를 찾을 수 없습니다. ID: " + id);
                });
        userRepository.delete(user);
        log.info("사용자 삭제 완료: ID={}", id);
    }
}

