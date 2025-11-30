package com.example.gatewayservice.service;

import com.example.gatewayservice.dto.LoginRequest;
import com.example.gatewayservice.dto.LoginResponse;
import com.example.gatewayservice.dto.RegisterRequest;
import com.example.gatewayservice.entity.User;
import com.example.gatewayservice.repository.UserRepository;
import com.example.gatewayservice.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder;

    public LoginResponse login(LoginRequest loginRequest) {
        log.info("로그인 요청: username={}", loginRequest.getUsername());
        
        User user = userRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> {
                    log.warn("로그인 실패: 사용자를 찾을 수 없음 - username={}", loginRequest.getUsername());
                    return new RuntimeException("사용자를 찾을 수 없습니다.");
                });

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            log.warn("로그인 실패: 비밀번호 불일치 - username={}", loginRequest.getUsername());
            throw new RuntimeException("비밀번호가 일치하지 않습니다.");
        }

        String token = jwtUtil.generateToken(user.getUsername());
        log.info("로그인 성공: username={}, role={}", user.getUsername(), user.getRole());
        
        return new LoginResponse(token, user.getUsername(), user.getRole(), user.getEmail());
    }

    @Transactional
    public void register(RegisterRequest registerRequest) {
        log.info("회원가입 요청: username={}, email={}", registerRequest.getUsername(), registerRequest.getEmail());
        
        if (userRepository.findByUsername(registerRequest.getUsername()).isPresent()) {
            log.warn("회원가입 실패: 이미 존재하는 사용자명 - username={}", registerRequest.getUsername());
            throw new RuntimeException("이미 존재하는 사용자명입니다.");
        }

        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setEmail(registerRequest.getEmail());
        user.setRole("USER");

        userRepository.save(user);
        log.info("회원가입 성공: username={}, email={}", user.getUsername(), user.getEmail());
    }
} 