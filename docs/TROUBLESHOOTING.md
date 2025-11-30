# 문제 해결 가이드

이 문서는 프로젝트 개발 및 배포 과정에서 발생한 문제들과 해결 방법을 정리한 것입니다.

---

## 📋 목차

1. [빌드 관련 문제](#빌드-관련-문제)
2. [데이터베이스 초기화 문제](#데이터베이스-초기화-문제)
3. [RabbitMQ 연결 문제](#rabbitmq-연결-문제)
4. [RabbitMQ 큐 선언 및 리스너 문제](#rabbitmq-큐-선언-및-리스너-문제)
5. [서비스 간 통신 문제](#서비스-간-통신-문제)
6. [재고 관리 문제](#재고-관리-문제)
7. [JPA 엔티티 관계 문제](#jpa-엔티티-관계-문제)
8. [JSON 직렬화 문제](#json-직렬화-문제)
9. [Kubernetes 배포 문제](#kubernetes-배포-문제)
10. [Docker 빌드 문제](#docker-빌드-문제)

---

## 🔨 빌드 관련 문제

### 문제 1: Java가 설치되지 않음

**증상**:
```
ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.
```

**원인**:
- Java가 설치되지 않았거나
- JAVA_HOME 환경 변수가 설정되지 않음

**해결 방법**:

1. **Java 설치 확인**
```bash
java -version
```

2. **JAVA_HOME 설정 (Windows PowerShell)**
```powershell
$env:JAVA_HOME = "C:\util\jdk-17.0.12_windows-x64_bin\jdk-17.0.12"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
```

3. **영구적으로 설정하려면**
- 시스템 환경 변수에 JAVA_HOME 추가
- PATH에 `%JAVA_HOME%\bin` 추가

**교훈**:
- 프로젝트 시작 전 Java 설치 및 환경 변수 설정 확인
- Gradle Wrapper를 사용하면 일부 문제 해결 가능

---

### 문제 2: Gradle 파일 잠금 오류

**증상**:
```
java.io.FileNotFoundException: .gradle\8.8\fileHashes\fileHashes.lock (파일이 삭제되었습니다)
```

**원인**:
- Gradle Daemon이 비정상 종료
- 파일 잠금 문제
- Windows 파일 시스템 이슈

**해결 방법**:

1. **Gradle Daemon 중지**
```bash
./gradlew --stop
```

2. **잠금 파일 삭제**
```powershell
Remove-Item -Path ".gradle\8.8\fileHashes\fileHashes.lock" -Force
```

3. **전체 .gradle 디렉토리 삭제 (최후의 수단)**
```powershell
Remove-Item -Path ".gradle" -Recurse -Force
```

4. **다시 빌드**
```bash
./gradlew build
```

**교훈**:
- 빌드 실패 시 Gradle Daemon 상태 확인
- Windows에서는 파일 잠금 문제가 자주 발생하므로 주의

---

## 💾 데이터베이스 초기화 문제

### 문제 1: Product-Service 기동 실패 - SMOOTHIE 카테고리 오류

**증상**:
```
JdbcSQLIntegrityConstraintViolationException: Check constraint violation: "CONSTRAINT_24"
```

**에러 로그**:
```
Failed to execute SQL script statement #XX: INSERT INTO MENU (category, ...) VALUES ('SMOOTHIE', ...)
```

**원인**:
- `MenuCategory` enum에 `SMOOTHIE` 값이 없음
- `Menu` 엔티티가 `MenuCategory` enum을 직접 사용하는데, enum에 정의되지 않은 값이 `data.sql`에 포함됨

**해결 방법**:

1. **MenuCategory enum에 SMOOTHIE 추가**
```java
// product-service/src/main/java/com/example/product/model/MenuCategory.java
public enum MenuCategory {
    COFFEE("커피"),
    LATTE("라떼"),
    ADE("에이드"),
    TEA("티"),
    SMOOTHIE("스무디");  // 추가
    
    private final String displayName;
    
    MenuCategory(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}
```

**교훈**:
- Enum 타입 사용 시 모든 가능한 값이 enum에 정의되어 있어야 함
- `data.sql`의 데이터와 enum 정의 일치 확인 필요
- 데이터베이스 제약 조건과 애플리케이션 코드의 일관성 유지

---

## 🐰 RabbitMQ 연결 문제

### 문제 1: Connection Refused

**증상**:
```
Connection refused: localhost:5672
```

**원인**:
- RabbitMQ가 실행되지 않음
- 호스트 주소가 잘못됨 (Kubernetes 환경)

**해결 방법**:

1. **로컬 환경**
```bash
# RabbitMQ 실행 확인
docker ps | grep rabbitmq

# RabbitMQ 실행
docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management
```

2. **Kubernetes 환경**
```properties
# application.properties 수정
spring.rabbitmq.host=rabbitmq  # localhost가 아닌 서비스 이름 사용
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest
```

**교훈**:
- 로컬과 Kubernetes 환경의 네트워크 차이 이해
- Kubernetes에서는 서비스 이름으로 통신

---

### 문제 2: Kubernetes 환경에서 Connection Refused (연결 재시도 부족)

**증상**:
```
Connection refused: getsockopt
java.net.ConnectException: Connection refused: getsockopt
```

**에러 로그**:
- 서비스가 시작되자마자 RabbitMQ에 연결 시도
- RabbitMQ가 아직 준비되지 않아 연결 실패
- 서비스가 계속 재시작되는 루프 발생

**원인**:
- Kubernetes 환경에서 서비스 시작 순서 문제
- RabbitMQ가 완전히 준비되기 전에 다른 서비스가 연결 시도
- 재시도 메커니즘이 부족하거나 충분하지 않음

**해결 방법**:

1. **application-k8s.properties에 재시도 설정 추가**
```properties
# RabbitMQ 연결 재시도 설정
spring.rabbitmq.connection-timeout=10000
spring.rabbitmq.template.retry.enabled=true
spring.rabbitmq.template.retry.initial-interval=5000ms
spring.rabbitmq.template.retry.max-attempts=15
spring.rabbitmq.template.retry.multiplier=1.0
spring.rabbitmq.template.retry.max-interval=30000ms

# 리스너 메시지 처리 실패 시 재시도
spring.rabbitmq.listener.simple.retry.enabled=true
spring.rabbitmq.listener.simple.retry.initial-interval=5000ms
spring.rabbitmq.listener.simple.retry.max-attempts=15
spring.rabbitmq.listener.simple.retry.multiplier=1.0
spring.rabbitmq.listener.simple.retry.max-interval=30000ms

# 자동 재연결 활성화
spring.rabbitmq.listener.simple.auto-startup=false
spring.rabbitmq.listener.simple.default-requeue-rejected=false

# 리스너 컨테이너 시작 시 큐 선언 실패 허용
spring.rabbitmq.listener.simple.missing-queues-fatal=false
spring.rabbitmq.listener.simple.startup-timeout=60000

# Connection Recovery 설정
spring.rabbitmq.listener.simple.automatic-recovery-enabled=true
spring.rabbitmq.listener.simple.requested-heartbeat=30
```

2. **RabbitMQListenerStarter 생성 (수동 리스너 시작)**
```java
@Component
public class RabbitMQListenerStarter implements ApplicationListener<ApplicationReadyEvent> {
    
    @Autowired(required = false)
    private RabbitListenerEndpointRegistry rabbitListenerEndpointRegistry;
    
    @Autowired(required = false)
    private ConnectionFactory connectionFactory;
    
    @Value("${spring.rabbitmq.listener.simple.retry.max-attempts:15}")
    private int maxAttempts;
    
    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        if (rabbitListenerEndpointRegistry != null && connectionFactory != null) {
            new Thread(() -> {
                for (int i = 1; i <= maxAttempts; i++) {
                    try {
                        Connection testConnection = connectionFactory.createConnection();
                        if (testConnection != null && testConnection.isOpen()) {
                            testConnection.close();
                            rabbitListenerEndpointRegistry.start();
                            return;
                        }
                    } catch (Exception e) {
                        // 재시도
                    }
                    Thread.sleep(5000);
                }
            }).start();
        }
    }
}
```

**교훈**:
- Kubernetes 환경에서는 서비스 시작 순서를 보장할 수 없음
- 충분한 재시도 메커니즘과 타임아웃 설정 필요
- 리스너를 수동으로 시작하여 연결 확인 후 활성화

---

### 문제 3: RabbitMQ Hostname이 'localhost'로 고정되는 문제

**증상**:
```
Attempting to connect to: [localhost:5672]
Connection refused: getsockopt
```

**에러 로그**:
- `application.properties`에 `spring.rabbitmq.host=rabbitmq` 설정했지만
- 실제로는 `localhost:5672`로 연결 시도

**원인**:
- Spring Boot의 자동 설정이 `ConnectionFactory`를 생성할 때
- `@Value` 주입이 제대로 작동하지 않거나
- 하드코딩된 `localhost` 값이 사용됨

**해결 방법**:

1. **RabbitMQConfig에서 ConnectionFactory 명시적 생성**
```java
@Configuration
public class RabbitMQConfig {
    
    @Value("${spring.rabbitmq.host:rabbitmq}")
    private String host;
    
    @Value("${spring.rabbitmq.port:5672}")
    private int port;
    
    @Value("${spring.rabbitmq.username:guest}")
    private String username;
    
    @Value("${spring.rabbitmq.password:guest}")
    private String password;
    
    @Bean
    @Primary
    public ConnectionFactory connectionFactory() {
        CachingConnectionFactory factory = new CachingConnectionFactory();
        factory.setHost(host);
        factory.setPort(port);
        factory.setUsername(username);
        factory.setPassword(password);
        factory.setConnectionTimeout(10000);
        factory.setRequestedHeartBeat(30);
        System.out.println("RabbitMQ ConnectionFactory 생성: host=" + host + ", port=" + port);
        return factory;
    }
}
```

2. **Kubernetes Deployment에 환경 변수 추가**
```yaml
env:
  - name: SPRING_RABBITMQ_HOST
    value: "rabbitmq"
  - name: SPRING_RABBITMQ_PORT
    value: "5672"
  - name: SPRING_RABBITMQ_USERNAME
    value: "guest"
  - name: SPRING_RABBITMQ_PASSWORD
    value: "guest"
  - name: SPRING_PROFILES_ACTIVE
    value: "k8s"
```

**교훈**:
- Spring Boot 자동 설정에 의존하지 말고 명시적으로 Bean 생성
- 환경 변수로 설정을 오버라이드하여 Kubernetes 환경 대응
- 로그를 통해 실제 연결 호스트 확인

---

### 문제 4: ACCESS_REFUSED

**증상**:
```
ACCESS_REFUSED - Login was refused using authentication mechanism PLAIN
```

**원인**:
- 사용자명/비밀번호가 잘못됨
- RabbitMQ 설정이 누락됨

**해결 방법**:

1. **application.properties 확인**
```properties
spring.rabbitmq.host=rabbitmq
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest
```

2. **RabbitMQ Deployment 확인**
```yaml
env:
  - name: RABBITMQ_DEFAULT_USER
    value: "guest"
  - name: RABBITMQ_DEFAULT_PASS
    value: "guest"
```

**교훈**:
- 환경 변수와 애플리케이션 설정 일치 확인
- Kubernetes Secret 사용 고려 (프로덕션 환경)

---

### 문제 3: Exchange와 Queue가 Binding되지 않음

**증상**:
- 메시지가 발행되지만 수신되지 않음
- RabbitMQ Management에서 메시지가 쌓임

**원인**:
- Exchange와 Queue가 Binding되지 않음
- Routing Key가 일치하지 않음

**해결 방법**:

1. **RabbitMQConfig에 Binding 추가**
```java
@Bean
public DirectExchange exchange() {
    return new DirectExchange("coffee-shop-exchange");
}

@Bean
public Queue orderCreatedQueue() {
    return new Queue("order.created");
}

@Bean
public Binding bindingOrderCreated(Queue orderCreatedQueue, DirectExchange exchange) {
    return BindingBuilder.bind(orderCreatedQueue)
        .to(exchange)
        .with("order.created");
}
```

2. **RabbitMQ Management에서 확인**
- http://localhost:15672 접속
- Exchanges 탭에서 `coffee-shop-exchange` 확인
- Queues 탭에서 `order.created` 확인
- Bindings 탭에서 연결 확인

**교훈**:
- Producer와 Consumer 모두 Exchange, Queue, Binding 설정 필요
- RabbitMQ Management UI 활용

---

## 🔔 RabbitMQ 큐 선언 및 리스너 문제

### 문제 1: Failed to check/redeclare auto-delete queue(s)

**증상**:
```
ERROR o.s.a.r.l.SimpleMessageListenerContainer : Failed to check/redeclare auto-delete queue(s).
Connection refused: getsockopt
```

**에러 로그**:
- RabbitMQ 연결은 성공했지만
- 큐 선언 시도 중 오류 발생
- 리스너 컨테이너가 시작되지 않음

**원인**:
- 큐가 `autoDelete=true`로 설정되어 있음
- 큐 선언 시점에 RabbitMQ 연결이 불안정
- Kubernetes 환경에서 큐 선언 실패가 치명적 오류로 처리됨

**해결 방법**:

1. **RabbitMQConfig에서 큐를 durable로 설정**
```java
@Bean
public DirectExchange exchange() {
    return new DirectExchange(EXCHANGE_NAME, true, false); // durable=true, autoDelete=false
}

@Bean
public Queue orderCreatedQueue() {
    return new Queue(ORDER_CREATED_QUEUE, true); // durable=true
}
```

2. **application-k8s.properties에 큐 선언 비활성화**
```properties
# 큐 선언 오류 무시 (Kubernetes 환경)
spring.rabbitmq.listener.simple.declare-queues=false
spring.rabbitmq.listener.simple.auto-declare=false
spring.rabbitmq.listener.simple.missing-queues-fatal=false
```

3. **모든 Exchange, Queue, Binding을 durable로 설정**
```java
@Bean
public DirectExchange exchange() {
    return new DirectExchange(EXCHANGE_NAME, true, false); // durable=true
}

@Bean
public Queue orderCreatedQueue() {
    return new Queue(ORDER_CREATED_QUEUE, true); // durable=true
}

@Bean
public Binding bindingOrderCreated(Queue orderCreatedQueue, DirectExchange exchange) {
    return BindingBuilder.bind(orderCreatedQueue)
        .to(exchange)
        .with(ORDER_CREATED_ROUTING_KEY);
}
```

**교훈**:
- 프로덕션 환경에서는 모든 큐를 durable로 설정
- Kubernetes 환경에서는 큐 선언 실패를 치명적 오류로 처리하지 않도록 설정
- 큐는 애플리케이션 시작 전에 미리 선언하거나, 선언 실패를 허용하도록 설정

---

## 🔗 서비스 간 통신 문제

### 문제 1: Service Instance cannot be null (Eureka LoadBalancer)

**증상**:
```
주문 실패: 주문 생성 중 오류가 발생했습니다: Service Instance cannot be null
```

**에러 로그**:
- `@LoadBalanced`가 적용된 `RestTemplate` 사용
- `http://localhost:8004` 같은 직접 URL 사용 시
- Eureka를 통해 서비스를 찾으려고 시도하지만 실패

**원인**:
- `@LoadBalanced`가 적용된 `RestTemplate`은 Eureka 서비스 이름만 사용 가능
- 직접 URL(`http://localhost:8004`)을 사용하면 Eureka에서 서비스를 찾으려고 시도
- 로컬 환경에서는 Eureka에 등록되지 않아 `null` 반환

**해결 방법**:

1. **RestTemplateConfig에서 @LoadBalanced 제거**
```java
@Configuration
public class RestTemplateConfig {
    
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate(); // @LoadBalanced 제거
    }
}
```

2. **환경별 Inventory Service URL 설정**
```properties
# application.properties (로컬)
inventory.service.url=http://localhost:8004

# application-k8s.properties (Kubernetes)
inventory.service.url=http://inventory-service:8080
```

3. **OrderService에서 @Value로 주입**
```java
@Service
public class OrderService {
    
    @Value("${inventory.service.url:http://localhost:8004}")
    private String inventoryServiceUrl;
    
    private void validateInventoryAvailability(List<OrderItemRequest> items) {
        String url = inventoryServiceUrl + "/api/inventory/check-stock?...";
        // ...
    }
}
```

**교훈**:
- `@LoadBalanced`는 Eureka 서비스 이름만 사용 가능
- 직접 URL 사용 시 `@LoadBalanced` 제거 필요
- 환경별 설정으로 로컬과 Kubernetes 환경 분리

---

### 문제 2: UnknownHostException - 알려진 호스트가 없습니다 (rabbitmq)

**증상**:
```
java.net.UnknownHostException: 알려진 호스트가 없습니다 (rabbitmq)
```

**에러 로그**:
- 로컬 환경에서 실행 시
- `application.properties`에 RabbitMQ 설정이 없어 기본값 사용
- 또는 `application-k8s.properties` 설정이 로컬에서 적용됨

**원인**:
- `order-service`의 `application.properties`에 RabbitMQ 설정 누락
- 로컬 환경에서 `rabbitmq` 호스트명을 찾을 수 없음

**해결 방법**:

1. **application.properties에 로컬 RabbitMQ 설정 추가**
```properties
# RabbitMQ 설정 (로컬 환경)
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest
```

2. **환경별 프로파일 분리**
- 로컬: `application.properties` (기본 프로파일)
- Kubernetes: `application-k8s.properties` (k8s 프로파일)

**교훈**:
- 모든 서비스의 `application.properties`에 필수 설정 포함
- 로컬과 Kubernetes 환경 설정 분리
- 환경 변수로 프로파일 활성화

---

## 📦 재고 관리 문제

### 문제 1: 재고가 차감되지 않음

**증상**:
- 주문 생성은 성공
- 재고 관리 페이지에서 재고 수량이 줄어들지 않음
- Inventory-Service 로그에 재고 차감 메시지 없음

**원인**:
- `OrderMessageProducer`가 JPA 엔티티 `Order`를 직접 RabbitMQ로 전송
- `OrderItem`의 `@JsonIgnore`로 인해 `orderItems`가 직렬화되지 않음
- `InventoryMessageConsumer`가 `orderItems`를 받지 못해 재고 차감 로직 실행 안 됨

**해결 방법**:

1. **OrderDTO 및 OrderItemDTO 생성**
```java
// order-service/src/main/java/com/example/order/messaging/OrderDTO.java
@Data
public class OrderDTO {
    private Long id;
    private Long userId;
    private String customerName;
    private String customerEmail;
    private LocalDateTime orderDate;
    private String status;
    private Integer totalPrice;
    private List<OrderItemDTO> orderItems;
    
    public static OrderDTO from(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        // ... 필드 매핑
        if (order.getOrderItems() != null) {
            dto.setOrderItems(order.getOrderItems().stream()
                .map(item -> {
                    OrderItemDTO itemDto = new OrderItemDTO();
                    itemDto.setMenuId(item.getMenuId());
                    itemDto.setQuantity(item.getQuantity());
                    itemDto.setOptions(item.getOptions());
                    return itemDto;
                })
                .collect(Collectors.toList()));
        }
        return dto;
    }
}
```

2. **OrderMessageProducer에서 DTO로 변환**
```java
public void sendOrderCreatedEvent(Order order) {
    OrderDTO orderDTO = OrderDTO.from(order);
    rabbitTemplate.convertAndSend(EXCHANGE, "order.created", orderDTO);
}
```

**교훈**:
- JPA 엔티티를 직접 메시지로 전송하지 말고 DTO 사용
- `@JsonIgnore`가 있는 필드는 직렬화되지 않음
- Producer와 Consumer 간 DTO 구조 일치 확인

---

## 💾 JPA 엔티티 관계 문제

### 문제 1: 순환 참조로 인한 500 에러

**증상**:
```
POST /api/orders 요청 시 500 Internal Server Error
```

**원인**:
- Order와 OrderItem 간 양방향 관계
- JSON 직렬화 시 순환 참조 발생

**해결 방법**:

1. **@JsonManagedReference / @JsonBackReference 사용**
```java
// Order.java
@OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
@JsonManagedReference
private List<OrderItem> items;

// OrderItem.java
@ManyToOne
@JoinColumn(name = "order_id")
@JsonBackReference
private Order order;
```

2. **또는 @JsonIgnore 사용**
```java
@ManyToOne
@JoinColumn(name = "order_id")
@JsonIgnore
private Order order;
```

**교훈**:
- 양방향 관계 시 JSON 직렬화 주의
- @JsonManagedReference/@JsonBackReference 또는 @JsonIgnore 사용

---

### 문제 2: orphanRemoval 누락

**증상**:
- Order 삭제 시 OrderItem이 삭제되지 않음
- 데이터베이스에 고아 레코드 남음

**원인**:
- `orphanRemoval = true` 설정 누락

**해결 방법**:
```java
@OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
private List<OrderItem> items;
```

**교훈**:
- 부모-자식 관계에서 orphanRemoval 설정 중요
- 데이터 정합성 유지

---

## 📦 JSON 직렬화 문제

### 문제 1: LocalDateTime 역직렬화 오류

**증상**:
```
Cannot deserialize value of type `java.time.LocalDateTime` from String
```

**원인**:
- JavaTimeModule이 등록되지 않음
- RabbitMQ MessageConverter에 설정 누락

**해결 방법**:

1. **RabbitMQConfig 수정**
```java
@Bean
public MessageConverter messageConverter() {
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
    objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    return new Jackson2JsonMessageConverter(objectMapper);
}
```

2. **필요한 Import 추가**
```java
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
```

**교훈**:
- LocalDateTime 사용 시 JavaTimeModule 필수
- Producer와 Consumer 모두 동일한 설정 필요

---

## ☸️ Kubernetes 배포 문제

### 문제 1: 서비스 간 통신 실패

**증상**:
- Pod는 정상 실행되지만 서비스 간 통신 실패
- Connection refused 오류

**원인**:
- 서비스 이름으로 통신하지 않음
- Service 리소스가 없음

**해결 방법**:

1. **Service 리소스 확인**
```bash
kubectl get services
```

2. **application.properties 수정**
```properties
# localhost 대신 서비스 이름 사용
eureka.client.service-url.defaultZone=http://eureka-service:8761/eureka/
spring.rabbitmq.host=rabbitmq
```

3. **Deployment에 환경 변수 추가**
```yaml
env:
  - name: EUREKA_CLIENT_SERVICEURL_DEFAULTZONE
    value: "http://eureka-service:8761/eureka/"
```

**교훈**:
- Kubernetes에서는 서비스 이름으로 통신
- 로컬과 Kubernetes 환경 분리

---

### 문제 2: 이미지 Pull 실패

**증상**:
```
Failed to pull image "product-service:1.0": rpc error: code = Unknown desc = ...
```

**원인**:
- 이미지가 로컬에만 존재
- imagePullPolicy 설정 문제

**해결 방법**:

1. **imagePullPolicy 설정**
```yaml
spec:
  containers:
    - name: product-service
      image: product-service:1.0
      imagePullPolicy: Never  # 로컬 이미지 사용
```

2. **또는 이미지를 Registry에 Push**
```bash
docker tag product-service:1.0 registry.example.com/product-service:1.0
docker push registry.example.com/product-service:1.0
```

**교훈**:
- 로컬 개발 시 imagePullPolicy: Never 사용
- 프로덕션에서는 이미지 Registry 사용

---

## 🐳 Docker 빌드 문제

### 문제 1: Multi-stage Build 실패

**증상**:
```
COPY failed: file not found in build context
```

**원인**:
- 빌드 컨텍스트 문제
- 파일 경로 오류

**해결 방법**:

1. **Dockerfile 위치 확인**
- Dockerfile은 프로젝트 루트에 있어야 함

2. **빌드 명령어**
```bash
# 프로젝트 루트에서 실행
docker build -f product-service/Dockerfile -t product-service:1.0 .
```

3. **COPY 경로 확인**
```dockerfile
# 루트의 build.gradle 복사
COPY build.gradle settings.gradle gradlew ./
COPY gradle ./gradle
COPY product-service ./product-service
```

**교훈**:
- Docker 빌드 컨텍스트 이해
- 멀티 프로젝트 구조에서 경로 주의

---

### 문제 2: JAR 파일을 찾을 수 없음

**증상**:
```
COPY failed: stat /build/product-service/build/libs/*.jar: no such file or directory
```

**원인**:
- 빌드가 실패했거나
- JAR 파일이 생성되지 않음

**해결 방법**:

1. **빌드 단계 확인**
```dockerfile
RUN ./gradlew :product-service:build -x test --no-daemon
```

2. **빌드 로그 확인**
```bash
docker build --progress=plain -f product-service/Dockerfile -t product-service:1.0 .
```

3. **로컬에서 먼저 빌드 테스트**
```bash
./gradlew :product-service:build
ls product-service/build/libs/
```

**교훈**:
- Docker 빌드 전 로컬 빌드 확인
- 빌드 로그를 자세히 확인

---

## 📝 일반적인 문제 해결 절차

### 1. 로그 확인
```bash
# Kubernetes Pod 로그
kubectl logs <pod-name>

# Docker 컨테이너 로그
docker logs <container-name>

# 애플리케이션 로그
tail -f logs/application.log
```

### 2. 상태 확인
```bash
# Kubernetes 리소스 상태
kubectl get pods
kubectl get services
kubectl describe pod <pod-name>

# Docker 컨테이너 상태
docker ps
docker inspect <container-name>
```

### 3. 네트워크 확인
```bash
# Kubernetes 서비스 확인
kubectl get svc
kubectl describe svc <service-name>

# 포트 포워딩 테스트
kubectl port-forward <pod-name> 8080:8080
```

### 4. 설정 확인
- application.properties
- Kubernetes Deployment YAML
- Dockerfile
- RabbitMQ 설정

---

## 🎓 교훈 정리

### 핵심 원칙

1. **환경 차이 이해**: 로컬과 Kubernetes 환경의 차이를 명확히 구분
   - 로컬: `localhost`, 직접 포트 접근
   - Kubernetes: 서비스 이름, ClusterIP 사용

2. **로그 확인**: 문제 발생 시 로그를 먼저 확인
   - 애플리케이션 로그
   - Kubernetes Pod 로그
   - RabbitMQ Management UI

3. **단계별 테스트**: 작은 단위로 나누어 테스트
   - 단일 서비스부터 확인
   - 서비스 간 통신 순차적으로 테스트

4. **설정 일관성**: 모든 환경에서 설정 일치 확인
   - `application.properties` (로컬)
   - `application-k8s.properties` (Kubernetes)
   - 환경 변수 오버라이드

5. **명시적 설정**: 자동 설정에 의존하지 말고 명시적으로 설정
   - `ConnectionFactory` 명시적 생성
   - `RestTemplate` 설정 명확히
   - DTO 사용으로 직렬화 제어

6. **재시도 메커니즘**: 분산 환경에서는 충분한 재시도 필요
   - RabbitMQ 연결 재시도
   - 서비스 간 통신 재시도
   - 타임아웃 설정

7. **문서화**: 문제 해결 과정을 문서화하여 재발 방지

### 문제 해결 체크리스트

- [ ] 로그 확인 (애플리케이션, Kubernetes, RabbitMQ)
- [ ] 설정 파일 확인 (application.properties, k8s yaml)
- [ ] 네트워크 연결 확인 (서비스 이름, 포트)
- [ ] 환경 변수 확인 (프로파일, 오버라이드)
- [ ] 의존성 서비스 상태 확인 (Eureka, RabbitMQ)
- [ ] 데이터베이스 상태 확인 (H2, 연결)
- [ ] 메시지 큐 상태 확인 (Exchange, Queue, Binding)

---

## 📅 트러블슈팅 히스토리

### 2024년 주요 이슈

1. **Product-Service SMOOTHIE 카테고리 오류** (데이터베이스 초기화)
   - 해결: MenuCategory enum에 SMOOTHIE 추가

2. **RabbitMQ Connection Refused** (Kubernetes 환경)
   - 해결: 재시도 메커니즘 강화, RabbitMQListenerStarter 추가

3. **RabbitMQ Hostname localhost 고정** (설정 문제)
   - 해결: ConnectionFactory 명시적 생성, 환경 변수 설정

4. **RabbitMQ 큐 선언 실패** (Kubernetes 환경)
   - 해결: 큐를 durable로 설정, 큐 선언 실패 허용

5. **Service Instance cannot be null** (Eureka LoadBalancer)
   - 해결: @LoadBalanced 제거, 환경별 URL 설정

6. **재고 차감 안 됨** (메시지 직렬화)
   - 해결: OrderDTO 생성, 엔티티 대신 DTO 전송

---

이 문서는 지속적으로 업데이트됩니다. 새로운 문제를 발견하면 추가해주세요.

