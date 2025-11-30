package com.example.gatewayservice.controller;

import com.example.gatewayservice.dto.LoginRequest;
import com.example.gatewayservice.dto.LoginResponse;
import com.example.gatewayservice.dto.RegisterRequest;
import com.example.gatewayservice.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Mono<ResponseEntity<LoginResponse>> login(@RequestBody LoginRequest loginRequest) {
        try {
            log.info("로그인 요청: username={}", loginRequest != null ? loginRequest.getUsername() : null);
            LoginResponse response = authService.login(loginRequest);
            log.info("로그인 성공: username={}", response.getUsername());
            return Mono.just(ResponseEntity.ok(response));
        } catch (RuntimeException e) {
            log.warn("로그인 실패: username={}, 오류={}", 
                loginRequest != null ? loginRequest.getUsername() : null, e.getMessage());
            return Mono.just(ResponseEntity.badRequest().build());
        }
    }

    @PostMapping("/register")
    public Mono<ResponseEntity<Void>> register(@RequestBody RegisterRequest registerRequest) {
        try {
            log.info("회원가입 요청: username={}, email={}", 
                registerRequest != null ? registerRequest.getUsername() : null,
                registerRequest != null ? registerRequest.getEmail() : null);
            authService.register(registerRequest);
            log.info("회원가입 성공: username={}", 
                registerRequest != null ? registerRequest.getUsername() : null);
            return Mono.just(ResponseEntity.ok().build());
        } catch (RuntimeException e) {
            log.warn("회원가입 실패: username={}, 오류={}", 
                registerRequest != null ? registerRequest.getUsername() : null, e.getMessage());
            return Mono.just(ResponseEntity.badRequest().build());
        }
    }
} 