# 코드 개선 필요 사항

이 문서는 현재 코드에서 발견된 문제점과 개선이 필요한 사항을 정리합니다.

## 🔴 심각도 높음 (반드시 수정 필요)

### 1. RabbitMQ 예외 처리 부재

**문제점**: Order Service에서 RabbitMQ 연결 실패 시 주문 저장도 실패할 수 있음

**위치**: `order-service/src/main/java/com/example/order/service/OrderService.java:134`

**현재 코드**:
```java
Order savedOrder = orderRepository.save(order);

// 주문 생성 이벤트 발행 (옵션 정보 포함)
orderMessageProducer.sendOrderCreatedEvent(savedOrder);  // 예외 처리 없음

return savedOrder;
```

**문제**: RabbitMQ 연결 실패 시 예외가 발생하면 주문 저장까지 롤백됨

**수정 방안**:
```java
Order savedOrder = orderRepository.save(order);

// 주문 생성 이벤트 발행 (예외 처리 필수)
try {
    orderMessageProducer.sendOrderCreatedEvent(savedOrder);
} catch (Exception e) {
    log.error("주문 이벤트 발행 실패: 주문 ID={}, 오류={}", savedOrder.getId(), e.getMessage());
    // 주문은 이미 저장되었으므로 계속 진행
}

return savedOrder;
```

### 2. JavaScript에서 JWT 토큰 미포함

**문제점**: POST/PUT/DELETE 요청에 Authorization 헤더가 없음

**위치**: 
- `gateway-service/src/main/resources/static/js/products.js`
- `gateway-service/src/main/resources/static/js/orders.js`

**현재 코드 (products.js)**:
```javascript
const response = await fetch(url, {
    method: method,
    headers: {
        'Content-Type': 'application/json'  // Authorization 헤더 없음
    },
    body: JSON.stringify(product)
});
```

**문제**: 인증이 필요한 API 호출 시 401 에러 발생 가능

**수정 방안**:
```javascript
function getAuthHeaders() {
    const token = localStorage.getItem('token');
    const headers = {
        'Content-Type': 'application/json'
    };
    
    if (token) {
        headers['Authorization'] = `Bearer ${token}`;
    }
    
    return headers;
}

const response = await fetch(url, {
    method: method,
    headers: getAuthHeaders(),  // JWT 토큰 포함
    body: JSON.stringify(product)
});
```

## 🟡 중간 심각도 (개선 권장)

### 3. Controller에서 Repository 직접 사용

**문제점**: Controller-Service-Repository 3계층 구조 미준수

**위치**:
1. `product-service/.../ProductController.java` - ProductRepository 직접 사용
2. `product-service/.../CategoryController.java` - CategoryRepository 직접 사용
3. `gateway-service/.../AdminController.java` - UserRepository 직접 사용
4. `inventory-service/.../InventoryController.java` - Repository 직접 사용
5. `gateway-service/.../AuthController.java` - UserRepository 직접 사용 (register)

**현재 코드 (ProductController)**:
```java
@RestController
@RequestMapping("/api/products")
public class ProductController {
    
    @Autowired
    private ProductRepository productRepository;  // ❌ Repository 직접 주입
    
    @PostMapping
    public Product createProduct(@RequestBody Product product) {
        return productRepository.save(product);  // ❌ Controller에서 직접 저장
    }
}
```

**문제**: 
- 비즈니스 로직이 Controller에 포함될 수 있음
- 트랜잭션 관리가 어려움
- 코드 재사용성 저하

**수정 방안**:
Service 계층 추가 또는 단순 CRUD의 경우 Service 계층 없이 사용해도 되지만, 일관성을 위해 Service 계층 추가 권장

```java
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {
    
    private final ProductRepository productRepository;
    
    @Transactional
    public Product createProduct(Product product) {
        // 비즈니스 로직이 필요한 경우 여기에 추가
        return productRepository.save(product);
    }
    
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
}

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    
    private final ProductService productService;  // ✅ Service 주입
    
    @PostMapping
    public Product createProduct(@RequestBody Product product) {
        return productService.createProduct(product);  // ✅ Service 호출
    }
}
```

### 4. 인라인 이벤트 핸들러 사용

**문제점**: HTML에 인라인 이벤트 핸들러 사용

**위치**: 
- `gateway-service/src/main/resources/static/js/products.js:25-26`
- `gateway-service/src/main/resources/static/js/orders.js:28-29`

**현재 코드**:
```javascript
tr.innerHTML = `
    <td>
        <button class="btn btn-sm btn-primary" onclick="editProduct(${product.id})">수정</button>
        <button class="btn btn-sm btn-danger" onclick="deleteProduct(${product.id})">삭제</button>
    </td>
`;
```

**문제**: 
- HTML과 JavaScript 결합도 증가
- 이벤트 위임 패턴 사용 불가

**수정 방안**:
```javascript
// 이벤트 위임 사용
tbody.addEventListener('click', function(e) {
    if (e.target.classList.contains('btn-edit')) {
        const productId = e.target.dataset.productId;
        editProduct(productId);
    } else if (e.target.classList.contains('btn-delete')) {
        const productId = e.target.dataset.productId;
        deleteProduct(productId);
    }
});

// HTML에서는 data 속성 사용
tr.innerHTML = `
    <td>
        <button class="btn btn-sm btn-primary btn-edit" data-product-id="${product.id}">수정</button>
        <button class="btn btn-sm btn-danger btn-delete" data-product-id="${product.id}">삭제</button>
    </td>
`;
```

## 🟢 낮은 심각도 (선택적 개선)

### 5. 일관성 없는 Service 계층 사용

**현재 상태**:
- ✅ Order Service: Service 계층 사용
- ✅ Board Service: Service 계층 사용
- ⚠️ Product Service: 일부만 Service 계층 사용 (MenuService만 있음)
- ❌ Inventory Service: Service 계층 없음
- ❌ Gateway Service: Service 계층 선택적 사용

**개선 방안**: 모든 서비스에서 Service 계층 사용을 일관되게 적용하거나, 단순 CRUD의 경우 명확한 기준 제시

### 6. 에러 처리 개선

**문제점**: JavaScript에서 일관되지 않은 에러 처리

**개선 방안**: 공통 에러 처리 함수 생성

```javascript
// 공통 API 요청 함수
async function apiRequest(url, options = {}) {
    const token = localStorage.getItem('token');
    const headers = {
        'Content-Type': 'application/json',
        ...options.headers
    };
    
    if (token) {
        headers['Authorization'] = `Bearer ${token}`;
    }
    
    try {
        const response = await fetch(url, {
            ...options,
            headers
        });
        
        if (response.status === 401) {
            alert('로그인이 필요합니다.');
            window.location.href = '/login';
            return null;
        }
        
        if (response.status === 403) {
            alert('권한이 없습니다.');
            return null;
        }
        
        if (!response.ok) {
            throw new Error(`HTTP 오류: ${response.status}`);
        }
        
        return await response.json();
    } catch (error) {
        console.error('API 요청 실패:', error);
        alert('요청 처리 중 오류가 발생했습니다.');
        return null;
    }
}
```

### 7. AuthController에서 Repository 직접 사용

**위치**: `gateway-service/.../AuthController.java:34-49`

**문제점**: register 메서드에서 UserRepository 직접 사용

**현재 코드**:
```java
@PostMapping("/register")
public Mono<ResponseEntity<Void>> register(@RequestBody RegisterRequest registerRequest) {
    return Mono.just(registerRequest)
            .flatMap(request -> {
                if (userRepository.findByUsername(request.getUsername()).isPresent()) {  // ❌ Repository 직접 사용
                    return Mono.just(ResponseEntity.badRequest().build());
                }
                
                User user = new User();
                // ... 사용자 생성 로직
                userRepository.save(user);  // ❌ Repository 직접 사용
                return Mono.just(ResponseEntity.ok().build());
            });
}
```

**개선 방안**: AuthService에 register 메서드 추가

```java
// AuthService에 추가
@Transactional
public void register(RegisterRequest request) {
    if (userRepository.findByUsername(request.getUsername()).isPresent()) {
        throw new RuntimeException("이미 존재하는 사용자명입니다.");
    }
    
    User user = new User();
    user.setUsername(request.getUsername());
    user.setPassword(passwordEncoder.encode(request.getPassword()));
    user.setEmail(request.getEmail());
    user.setRole("USER");
    
    userRepository.save(user);
}

// AuthController에서 사용
@PostMapping("/register")
public Mono<ResponseEntity<Void>> register(@RequestBody RegisterRequest registerRequest) {
    try {
        authService.register(registerRequest);
        return Mono.just(ResponseEntity.ok().build());
    } catch (RuntimeException e) {
        return Mono.just(ResponseEntity.badRequest().build());
    }
}
```

## 📋 개선 우선순위

1. **🔴 높음**: RabbitMQ 예외 처리 (주문 데이터 보호)
2. **🔴 높음**: JavaScript JWT 토큰 포함 (인증 오류 방지)
3. **🟡 중간**: AuthController Service 계층 적용
4. **🟡 중간**: JavaScript 인라인 이벤트 핸들러 제거
5. **🟢 낮음**: 일관된 Service 계층 사용
6. **🟢 낮음**: 공통 에러 처리 함수 생성

## 체크리스트

- [ ] OrderService에 RabbitMQ 예외 처리 추가
- [ ] products.js에 JWT 토큰 포함
- [ ] orders.js에 JWT 토큰 포함
- [ ] AuthController에 register 메서드 Service 계층으로 이동
- [ ] 인라인 이벤트 핸들러를 이벤트 위임으로 변경 (선택)
- [ ] 공통 API 요청 함수 생성 (선택)
- [ ] Service 계층 일관성 개선 (선택)

---
**이 문서의 문제점들은 프로젝트 규칙을 기준으로 작성되었습니다.**

