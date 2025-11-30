# 코드 리뷰 - 추가 문제점

Rule 파일들을 기준으로 추가로 발견된 문제점들을 정리합니다.

## 🔴 심각도 높음 (반드시 수정 필요)

### 1. InventoryController - Repository 직접 사용 (Rule 위반)

**문제점**: Controller에서 Repository를 직접 사용하고 있음

**위치**: `inventory-service/src/main/java/com/example/inventory/controller/InventoryController.java`

**Rule 위반**: `backend-layer-standard.cursor-rule.mdc` - Controller는 Repository를 직접 사용하면 안 됨

**현재 상태**:
```java
@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    @Autowired
    private RawMaterialRepository rawMaterialRepository;  // ❌ Repository 직접 주입
    @Autowired
    private RecipeMappingRepository recipeMappingRepository;  // ❌
    @Autowired
    private OptionMappingRepository optionMappingRepository;  // ❌
}
```

**문제**:
- 복잡한 비즈니스 로직이 Controller에 있음 (check-stock 메서드)
- Rule 위반
- 테스트 어려움

**수정 방안**: InventoryService 생성 필요 (복잡한 로직 포함)

---

### 2. AuthService 일관성 문제

**문제점**: 다른 Service들과 패턴이 일치하지 않음

**위치**: `gateway-service/src/main/java/com/example/gatewayservice/service/AuthService.java`

**현재 상태**:
```java
@Service
public class AuthService {
    @Autowired  // ❌ @RequiredArgsConstructor 사용 안 함
    private UserRepository userRepository;
    
    // ❌ @Transactional(readOnly = true) 없음
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();  // ❌ 매번 새 인스턴스 생성
}
```

**문제**:
- 다른 Service들은 `@RequiredArgsConstructor` 사용
- `@Transactional(readOnly = true)` 기본 설정 없음
- BCryptPasswordEncoder를 매번 새로 생성 (Bean으로 주입받아야 함)

**수정 방안**: 
- `@RequiredArgsConstructor` 사용
- `@Transactional(readOnly = true)` 추가
- BCryptPasswordEncoder Bean 주입

---

## 🟡 중간 심각도 (개선 권장)

### 3. 로깅 부재

**문제점**: 여러 Controller와 Service에서 로깅이 없음

**위치**:
- `ProductController` - 예외 발생 시 로그 없음
- `CategoryController` - 예외 발생 시 로그 없음
- `AdminController` - 예외 발생 시 로그 없음
- `ProductService` - 로깅 없음
- `CategoryService` - 로깅 없음

**비교**: `OrderController`와 `OrderService`는 `@Slf4j` 사용

**문제**: 
- 디버깅 어려움
- 운영 환경에서 문제 추적 불가
- 일관성 부족

**수정 방안**: 모든 Controller와 Service에 로깅 추가

---

### 4. AdminService.deleteUser 예외 처리 부족

**문제점**: 존재하지 않는 ID를 삭제할 때 예외를 던지지 않음

**위치**: `gateway-service/src/main/java/com/example/gatewayservice/service/AdminService.java:34-37`

**현재 코드**:
```java
@Transactional
public void deleteUser(Long id) {
    userRepository.deleteById(id);  // 존재하지 않아도 예외 없음
}
```

**문제**: 
- 다른 Service 메서드들은 존재 확인 후 예외를 던지는데, deleteUser만 없음
- 일관성 부족

**비교**: `ProductService.deleteProduct()`는 존재 확인 후 삭제

**수정 방안**:
```java
@Transactional
public void deleteUser(Long id) {
    User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다. ID: " + id));
    userRepository.delete(user);
}
```

---

### 5. AuthController 로그인 응답 - Email 누락

**문제점**: LoginResponse에 email 필드가 없는데, 프론트엔드에서 email을 저장함

**위치**: 
- `gateway-service/src/main/java/com/example/gatewayservice/dto/LoginResponse.java`
- `gateway-service/src/main/java/com/example/gatewayservice/service/AuthService.java:33-34`

**현재 상태**:
```java
// LoginResponse
public class LoginResponse {
    private String token;
    private String username;
    private String role;
    // email 없음
}

// AuthService
String token = jwtUtil.generateToken(user.getUsername());
return new LoginResponse(token, user.getUsername(), user.getRole());
// email 전달 안 함
```

**프론트엔드 확인**:
```javascript
localStorage.setItem('email', data.email);  // email을 저장하는데
```

**문제**: 
- 프론트엔드에서 email을 저장하려 하는데 응답에 없음
- 데이터 불일치

**수정 방안**: LoginResponse에 email 필드 추가

---

### 6. Controller 예외 처리 일관성 부족

**문제점**: Controller들의 예외 처리 방식이 일관되지 않음

**비교**:
- `OrderController`: `@Slf4j` 사용, 상세한 예외 처리, 로깅
- `ProductController`: 로깅 없음, 단순 try-catch
- `CategoryController`: 로깅 없음, 단순 try-catch
- `AdminController`: 로깅 없음, 단순 try-catch

**문제**: 일관성 부족

**개선 방안**: 공통 예외 처리 패턴 정의 (선택사항)

---

## 🟢 낮은 심각도 (선택적 개선)

### 7. Service 메서드의 예외 메시지

**문제점**: 예외 메시지가 한글로 되어 있어, API 응답 시 일관성 문제 가능

**위치**: 모든 Service

**예시**:
```java
.orElseThrow(() -> new RuntimeException("상품을 찾을 수 없습니다. ID: " + id));
.orElseThrow(() -> new RuntimeException("카테고리를 찾을 수 없습니다. ID: " + id));
```

**문제**: 
- API 응답이 한글이면 국제화 지원 어려움
- 일관성 문제 가능

**개선 방안**: 예외 메시지를 영어로 통일하거나, 별도 ErrorCode 사용 (선택사항)

---

### 8. AuthController의 Mono 사용

**문제점**: WebFlux의 Mono를 사용하지만 실제로는 블로킹 코드

**위치**: `gateway-service/src/main/java/com/example/gatewayservice/controller/AuthController.java`

**현재 코드**:
```java
@PostMapping("/login")
public Mono<ResponseEntity<LoginResponse>> login(@RequestBody LoginRequest loginRequest) {
    return Mono.just(authService.login(loginRequest))  // 블로킹 코드를 Mono로 감쌈
            .map(response -> ResponseEntity.ok(response));
}
```

**문제**: 
- WebFlux를 사용하는 것처럼 보이지만 실제로는 블로킹
- 혼란스러울 수 있음

**개선 방안**: Mono 제거하고 일반 ResponseEntity 사용 (선택사항)

---

## 📋 수정 우선순위

1. **🔴 높음**: InventoryController → InventoryService 생성 (Rule 위반)
2. **🔴 높음**: AuthService 일관성 개선
3. **🟡 중간**: 로깅 추가 (일관성)
4. **🟡 중간**: AdminService.deleteUser 예외 처리 추가
5. **🟡 중간**: LoginResponse에 email 추가
6. **🟢 낮음**: 예외 메시지 영어화 (선택)
7. **🟢 낮음**: AuthController Mono 제거 (선택)

## 체크리스트

- [ ] InventoryService 생성 및 InventoryController 리팩토링
- [ ] AuthService에 @RequiredArgsConstructor 및 @Transactional(readOnly = true) 추가
- [ ] BCryptPasswordEncoder Bean 주입으로 변경
- [ ] ProductController에 @Slf4j 및 로깅 추가
- [ ] CategoryController에 @Slf4j 및 로깅 추가
- [ ] AdminController에 @Slf4j 및 로깅 추가
- [ ] ProductService에 @Slf4j 및 로깅 추가
- [ ] CategoryService에 @Slf4j 및 로깅 추가
- [ ] AdminService.deleteUser 예외 처리 추가
- [ ] LoginResponse에 email 필드 추가
- [ ] AuthService.login()에서 email 포함하여 반환

---
**이 문서의 문제점들은 프로젝트 Rule 파일들을 기준으로 작성되었습니다.**

