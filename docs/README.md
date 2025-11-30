# Coffee Shop MSA 프로젝트

## 📋 프로젝트 개요

이 프로젝트는 **Spring Boot 3.1.5** 기반의 **마이크로서비스 아키텍처(MSA)** 예제 프로젝트입니다. 
커피샵 주문 관리 시스템을 MSA로 구현하여, 실제 운영 환경에서 사용할 수 있는 수준의 아키텍처와 패턴을 학습하고 구현합니다.

**핵심 특징**:
- **원재료 기반 재고 관리 시스템**: 메뉴별 레시피와 옵션에 따라 필요한 원재료를 자동으로 차감
- **이벤트 기반 아키텍처**: RabbitMQ를 활용한 비동기 메시징으로 재고 차감 및 알림 처리
- **옵션 기반 재고 차감**: 샷 추가, 시럽 추가 등 옵션 선택 시 추가 원재료 자동 반영
- **자동 품절 처리**: 재고 부족이 5회 누적되면 해당 메뉴를 자동으로 품절 처리
- **재고 관리 대시보드**: 원재료별 재고 현황, 부족 알림, 상태 모니터링 실시간 확인

### 프로젝트 목표

- **MSA 아키텍처** 이해 및 구현
- **서비스 디스커버리** 패턴 학습 (Eureka)
- **API Gateway** 패턴 구현 (Spring Cloud Gateway)
- **비동기 메시징** 구현 (RabbitMQ)
- **Kubernetes** 배포 및 운영
- **이벤트 기반 아키텍처** 구현
- **원재료 기반 재고 관리** 시스템 구현
- **Database per Service** 패턴 적용

---

## 🏗️ 시스템 아키텍처

```mermaid
graph TB
    subgraph "Client Layer"
        Browser[웹 브라우저]
        Mobile[모바일 앱]
    end
    
    subgraph "API Gateway"
        Gateway[Gateway Service<br/>:8000]
    end
    
    subgraph "Service Discovery"
        Eureka[Eureka Server<br/>:8761]
    end
    
    subgraph "Business Services"
        Product[Product Service<br/>:8001]
        Order[Order Service<br/>:8002]
        Board[Board Service<br/>:8080]
        Inventory[Inventory Service<br/>:8003]
        Notification[Notification Service<br/>:8004]
    end
    
    subgraph "Message Broker"
        RabbitMQ[RabbitMQ<br/>:5672]
    end
    
    subgraph "Data Layer"
        H2_Product[(H2 DB<br/>Product)]
        H2_Order[(H2 DB<br/>Order)]
        H2_Board[(H2 DB<br/>Board)]
        H2_Inventory[(H2 DB<br/>Inventory)]
    end
    
    Browser --> Gateway
    Mobile --> Gateway
    Gateway --> Eureka
    Gateway --> Product
    Gateway --> Order
    Gateway --> Board
    Gateway --> Inventory
    
    Product --> Eureka
    Order --> Eureka
    Board --> Eureka
    Inventory --> Eureka
    Notification --> Eureka
    
    Order -->|이벤트 발행| RabbitMQ
    RabbitMQ -->|이벤트 수신| Inventory
    RabbitMQ -->|이벤트 수신| Notification
    Inventory -->|알림 이벤트| RabbitMQ
    
    Product --> H2_Product
    Order --> H2_Order
    Board --> H2_Board
    Inventory --> H2_Inventory
```

### 아키텍처 설명

1. **Client Layer**: 웹 브라우저나 모바일 앱이 Gateway를 통해 시스템에 접근
2. **API Gateway**: 모든 외부 요청의 진입점, 라우팅 및 인증/인가 처리
3. **Service Discovery**: Eureka를 통한 서비스 자동 등록 및 발견
4. **Business Services**: 각 도메인별 독립적인 마이크로서비스
   - **Product Service**: 상품 관리
   - **Order Service**: 주문 관리 및 이벤트 발행
   - **Board Service**: 게시판 관리
   - **Inventory Service**: 원재료 기반 재고 관리
   - **Notification Service**: 알림 처리
5. **Message Broker**: RabbitMQ를 통한 비동기 이벤트 기반 통신
   - 주문 생성 이벤트 → 재고 차감
   - 재고 부족 이벤트 → 알림 발송
6. **Data Layer**: 각 서비스별 독립적인 데이터베이스 (Database per Service 패턴)

---

## 🛠️ 기술 스택

### Backend
- **Spring Boot 3.1.5**: 마이크로서비스 프레임워크
- **Spring Cloud 2022.0.4**: 클라우드 네이티브 기능
- **JDK 17**: Java 개발 환경
- **Gradle 8.8**: 빌드 도구
- **Spring Cloud Gateway**: API Gateway (WebFlux 기반)
- **Netflix Eureka**: 서비스 디스커버리
- **Spring AMQP**: RabbitMQ 통신
- **Spring Data JPA**: 데이터 접근 계층
- **H2 Database**: 인메모리 데이터베이스

### Frontend
- **Thymeleaf**: 서버 사이드 템플릿 엔진
- **HTML/CSS/JavaScript**: 클라이언트 사이드 기술
- **Bootstrap 5**: UI 프레임워크 (CDN)

### Infrastructure
- **Docker**: 컨테이너화
- **Kubernetes**: 오케스트레이션
- **RabbitMQ**: 메시지 브로커

### Security
- **JWT (JSON Web Token)**: 인증 토큰
- **BCrypt**: 비밀번호 암호화

---

## 🎯 주요 기능

### 1. 사용자 인증 및 권한 관리
- JWT 기반 인증 시스템
- 역할 기반 접근 제어 (RBAC)
- BCrypt를 사용한 비밀번호 암호화
- 세션 관리

### 2. 상품 관리 (Product Service)
- 상품 CRUD 작업
- 카테고리별 상품 조회
- 상품 정보 관리

### 3. 주문 관리 (Order Service)
- 주문 생성 및 관리
- 주문 상태 추적
- 주문 항목 관리
- 주문 생성 시 이벤트 발행 (Inventory Service로 전송)
- 옵션 선택 지원 (샷 추가, 시럽 추가 등)

### 4. 게시판 관리 (Board Service)
- 게시글 CRUD
- 댓글 기능
- 검색 기능

### 5. 원재료 기반 재고 관리 (Inventory Service) ⭐
- **원재료 관리**: 커피콩, 우유, 시럽, 물 등 원재료별 재고 관리
- **레시피 기반 차감**: 메뉴별 레시피에 따라 필요한 원재료 자동 차감
- **옵션 기반 차감**: 샷 추가, 시럽 추가 등 옵션 선택 시 추가 원재료 차감
- **자동 품절 처리**: 재고 부족이 5회 누적되면 해당 메뉴 자동 품절 처리
- **재고 부족 알림**: 원재료 재고가 임계값 이하일 때 Notification Service로 알림 발송
- **재고 관리 대시보드**: 원재료별 재고 현황, 부족 알림, 상태 모니터링

### 6. 알림 서비스 (Notification Service)
- 재고 부족 알림 처리
- 메뉴 품절 알림 발송
- 이벤트 기반 알림 시스템

### 7. 이벤트 기반 통신
- 주문 생성 시 Inventory Service에 재고 차감 이벤트 전송
- 재고 부족 시 Notification Service로 알림 이벤트 전송
- RabbitMQ를 통한 비동기 메시징
- 이벤트 기반 아키텍처 구현

### 8. 서비스 디스커버리
- Eureka를 통한 자동 서비스 등록
- 동적 서비스 발견
- 로드 밸런싱

### 9. API Gateway
- 단일 진입점 제공
- 라우팅 및 로드 밸런싱
- 인증/인가 처리
- 프론트엔드 UI 제공
- 재고 관리 대시보드 제공

---

## 🔄 시스템 작업 흐름

### 주문 생성 및 재고 차감 플로우

1. **주문 생성**
   - 사용자가 Gateway를 통해 주문 요청
   - Order Service에서 주문 생성 및 저장
   - 주문에 포함된 메뉴와 옵션 정보 확인

2. **재고 차감 이벤트 발행**
   - Order Service가 `order.created` 이벤트를 RabbitMQ로 발행
   - 이벤트에는 메뉴 ID, 옵션 정보, 수량 포함

3. **재고 차감 처리**
   - Inventory Service가 이벤트 수신
   - 메뉴별 레시피를 조회하여 필요한 원재료 확인
   - 옵션 매핑을 조회하여 추가 원재료 확인
   - 각 원재료별 재고 차감 처리

4. **재고 부족 처리**
   - 원재료 재고가 부족한 경우:
     - 재고 부족 카운터 증가
     - 임계값 이하인 경우 `inventory.low` 이벤트 발행
     - 부족 카운터가 5회 도달 시 메뉴 자동 품절 처리

5. **알림 발송**
   - Notification Service가 `inventory.low` 이벤트 수신
   - 재고 부족 알림 발송
   - 메뉴 품절 알림 발송 (해당 시)

### 예시: 아메리카노 주문 (샷 추가 옵션)

```
1. 주문 생성: 아메리카노 1잔 + 샷 1개 추가
   ↓
2. Order Service: order.created 이벤트 발행
   {
     "menuId": 1,
     "quantity": 1,
     "options": ["extra-shot"]
   }
   ↓
3. Inventory Service: 이벤트 수신
   - 레시피 조회: 커피콩 20g, 물 200ml
   - 옵션 매핑 조회: 샷 추가 = 커피콩 10g 추가
   - 총 필요량: 커피콩 30g, 물 200ml
   - 재고 차감 실행
   ↓
4. 재고 확인
   - 커피콩 재고: 100g → 70g
   - 물 재고: 1000ml → 800ml
   - 재고 충분: 정상 처리
   ↓
5. (재고 부족 시) Notification Service: 알림 발송
```

---

## 📁 프로젝트 구조

```
k8s_msa/
├── gateway-service/          # API Gateway 서비스
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/        # Spring Boot 애플리케이션
│   │   │   └── resources/
│   │   │       ├── templates/  # Thymeleaf HTML 템플릿
│   │   │       └── static/     # CSS, JavaScript 정적 파일
│   │   └── test/
│   ├── Dockerfile           # Docker 이미지 빌드
│   └── build.gradle         # Gradle 빌드 설정
│
├── eureka-server/           # 서비스 디스커버리 서버
│   └── ...
│
├── product-service/         # 상품 관리 서비스
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/example/product/
│   │       │       ├── config/      # RabbitMQ 설정
│   │       │       ├── controller/  # REST API
│   │       │       ├── messaging/   # 메시지 Consumer
│   │       │       ├── model/       # 엔티티
│   │       │       └── repository/  # 데이터 접근
│   │       └── resources/
│   └── Dockerfile
│
├── order-service/           # 주문 관리 서비스
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/example/order/
│   │       │       ├── config/      # RabbitMQ 설정
│   │       │       ├── controller/  # REST API
│   │       │       ├── messaging/   # 메시지 Producer
│   │       │       ├── model/       # 엔티티
│   │       │       └── repository/  # 데이터 접근
│   │       └── resources/
│   └── Dockerfile
│
├── board-service/          # 게시판 서비스
│   └── ...
│
├── inventory-service/       # 원재료 재고 관리 서비스
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/example/inventory/
│   │       │       ├── config/      # RabbitMQ 설정
│   │       │       ├── controller/  # REST API
│   │       │       ├── messaging/   # 메시지 Consumer
│   │       │       ├── entity/      # 엔티티 (원재료, 레시피, 옵션 매핑)
│   │       │       └── repository/  # 데이터 접근
│   │       └── resources/
│   └── Dockerfile
│
├── notification-service/    # 알림 서비스
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/example/notification/
│   │       │       ├── config/      # RabbitMQ 설정
│   │       │       └── messaging/   # 메시지 Consumer
│   │       └── resources/
│   └── Dockerfile
│
├── k8s/                     # Kubernetes 배포 파일
│   ├── gateway-deployment.yaml
│   ├── eureka-deployment.yaml
│   ├── product-deployment.yaml
│   ├── order-deployment.yaml
│   ├── board-deployment.yaml
│   ├── inventory-deployment.yaml
│   ├── notification-deployment.yaml
│   └── rabbitmq-statefulset.yaml
│
├── build.gradle             # 루트 빌드 설정
├── settings.gradle          # 프로젝트 설정
├── gradlew                  # Gradle Wrapper
└── docs/                    # 문서
    ├── README.md
    ├── ARCHITECTURE.md
    ├── TROUBLESHOOTING.md
    ├── DEVELOPMENT.md
    └── API.md
```

---

## 🚀 빠른 시작

### 사전 요구사항
- JDK 17 이상
- Gradle 8.8 이상
- Docker (선택사항)
- Kubernetes (선택사항)

### 로컬 실행

1. **프로젝트 클론**
```bash
git clone <repository-url>
cd k8s_msa
```

2. **각 서비스 실행**
```bash
# Eureka Server 실행
cd eureka-server
../gradlew bootRun

# Product Service 실행 (새 터미널)
cd product-service
../gradlew bootRun

# Order Service 실행 (새 터미널)
cd order-service
../gradlew bootRun

# Inventory Service 실행 (새 터미널)
cd inventory-service
../gradlew bootRun

# Notification Service 실행 (새 터미널, 선택사항)
cd notification-service
../gradlew bootRun

# Gateway Service 실행 (새 터미널)
cd gateway-service
../gradlew bootRun

# Board Service 실행 (새 터미널, 선택사항)
cd board-service
../gradlew bootRun
```

**참고**: 서비스 실행 순서는 다음과 같습니다:
1. Eureka Server (필수)
2. RabbitMQ (필수)
3. Business Services (Product, Order, Inventory, Board)
4. Notification Service
5. Gateway Service (마지막)

3. **RabbitMQ 실행** (Docker 사용)
```bash
docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management
```

4. **접속**
- Gateway: http://localhost:8000
- Eureka Dashboard: http://localhost:8761
- RabbitMQ Management: http://localhost:15672 (guest/guest)

**서비스 포트 정보**:
- Gateway Service: `8000`
- Eureka Server: `8761`
- Product Service: `8001`
- Order Service: `8002`
- Inventory Service: `8003`
- Notification Service: `8004`
- Board Service: `8080`
- RabbitMQ AMQP: `5672`
- RabbitMQ Management UI: `15672`

---

## 📚 문서

- [ARCHITECTURE.md](./ARCHITECTURE.md) - 아키텍처 상세 설명
- [DEVELOPMENT.md](./DEVELOPMENT.md) - 개발 환경 설정
- [API.md](./API.md) - API 문서
- [TROUBLESHOOTING.md](./TROUBLESHOOTING.md) - 문제 해결 가이드
- [PROJECT_SUMMARY.md](./PROJECT_SUMMARY.md) - 프로젝트 요약
- [NOTIFICATION_SYSTEM.md](./NOTIFICATION_SYSTEM.md) - 알림 시스템 작동 방식 및 테스트 가이드
- [AWS_SERVICES_RECOMMENDATION.md](./AWS_SERVICES_RECOMMENDATION.md) - AWS 서비스 권장사항
- [AWS_IMAGE_ARCHITECTURE.md](./AWS_IMAGE_ARCHITECTURE.md) - AWS 이미지 아키텍처

---

## 🤝 기여

이 프로젝트는 학습 목적으로 만들어졌습니다. 개선 사항이나 버그 리포트는 이슈로 등록해주세요.

---

## 📄 라이선스

이 프로젝트는 교육 목적으로 자유롭게 사용할 수 있습니다.

