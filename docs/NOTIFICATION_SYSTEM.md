# 알림 시스템 작동 방식 및 테스트 가이드

## 📢 알림 시스템 작동 방식

### 전체 흐름

```
1. 주문 생성
   ↓
2. Inventory Service: 주문 이벤트 수신
   ↓
3. 원재료 재고 차감
   ↓
4. 재고가 임계값(lowThreshold) 이하로 떨어짐
   ↓
5. Inventory Service: "inventory.low" 이벤트 발행 (RabbitMQ)
   ↓
6. Notification Service: 이벤트 수신
   ↓
7. 알림 출력 (콘솔/이메일/SMS 등)
```

### 알림 발송 조건

**재고 부족 알림이 발송되는 조건**:
- 원재료의 현재 재고(`currentStock`)가 임계값(`lowThreshold`) 이하로 떨어질 때
- 기본 임계값: **100**
- 주문 처리 후 재고를 차감한 직후에 체크

### 코드 위치

#### 1. 알림 발행 (Inventory Service)
```12:14:inventory-service/src/main/java/com/example/inventory/messaging/InventoryMessageConsumer.java
// 재고가 낮아지면 알림 발행
if (rawMaterial.getCurrentStock() <= rawMaterial.getLowThreshold()) {
    sendInventoryLowEvent(rawMaterialId, rawMaterial.getName(), rawMaterial.getCurrentStock());
}
```

#### 2. 알림 수신 (Notification Service)
```9:22:notification-service/src/main/java/com/example/notification/messaging/NotificationMessageConsumer.java
@RabbitListener(queues = "inventory.low")
public void handleInventoryLow(InventoryLowEvent event) {
    System.out.println("========================================");
    System.out.println("⚠️  재고 부족 알림");
    System.out.println("원재료 ID: " + event.getRawMaterialId());
    System.out.println("원재료명: " + event.getRawMaterialName());
    System.out.println("현재 재고: " + event.getCurrentStock());
    System.out.println("발생 시간: " + event.getTimestamp());
    System.out.println("========================================");
    
    // 실제 운영 환경에서는 여기서 이메일, SMS, 슬랙 알림 등을 발송
    // 예: emailService.sendLowStockAlert(event);
    // 예: slackService.sendNotification(event);
}
```

---

## 🧪 테스트 방법

### 문제점
- **기본 임계값이 100**이고 초기 재고가 1000이므로, 재고가 100 이하가 되려면 많은 주문이 필요
- 알림이 **콘솔에만 출력**되어 확인하기 어려울 수 있음

### 방법 1: 임계값을 높여서 테스트하기 (추천)

**Inventory Service의 data.sql에서 임계값 수정**:

```sql
-- 예: 임계값을 950으로 설정 (초기 재고 1000에서 바로 테스트 가능)
UPDATE RAW_MATERIAL SET low_threshold = 950 WHERE name = '에스프레소 원두';
```

또는 특정 원재료만 테스트:

```sql
-- 물의 임계값을 900으로 설정
UPDATE RAW_MATERIAL SET low_threshold = 900 WHERE name = '물';
UPDATE RAW_MATERIAL SET current_stock = 950 WHERE name = '물';
```

### 방법 2: 재고를 직접 줄여서 테스트하기

1. **Inventory Service API를 통해 재고 수정**:
```bash
# 재고 조회
curl http://localhost:8003/api/inventory/raw-materials

# 재고 수정 (예: 에스프레소 원두를 50으로)
curl -X PUT http://localhost:8003/api/inventory/raw-materials/{id}/stock \
  -H "Content-Type: application/json" \
  -d "50"
```

2. **주문 생성** (재고 차감 시 알림 발송):
```bash
curl -X POST http://localhost:8000/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "테스트",
    "customerEmail": "test@example.com",
    "items": [{
      "productId": 16,
      "productName": "아메리카노",
      "quantity": 1,
      "price": 4000.0
    }]
  }'
```

### 방법 3: Notification Service 로그 확인

**Notification Service가 실행 중인지 확인**:
```bash
# 로그에서 다음 메시지 확인
⚠️  재고 부족 알림
원재료 ID: ...
원재료명: ...
현재 재고: ...
```

### 방법 4: RabbitMQ Management UI에서 확인

1. **RabbitMQ Management 접속**: http://localhost:15672 (guest/guest)
2. **Queues 탭**에서 `inventory.low` 큐 확인
3. 주문 생성 후 메시지가 큐에 쌓이는지 확인

---

## 📋 테스트 체크리스트

### 사전 준비

- [ ] RabbitMQ 실행 중 (`docker ps` 확인)
- [ ] Eureka Server 실행 중 (http://localhost:8761)
- [ ] Inventory Service 실행 중 (포트 8003)
- [ ] Notification Service 실행 중 (포트 8005)
- [ ] Order Service 실행 중 (포트 8002)

### 테스트 단계

1. **원재료 재고 확인**
   ```bash
   curl http://localhost:8003/api/inventory/raw-materials
   ```

2. **임계값 확인**
   - 원재료의 `lowThreshold` 값 확인
   - 현재 재고(`currentStock`)와 비교

3. **재고를 임계값 근처로 조정**
   ```bash
   # 예: 에스프레소 원두의 재고를 110으로 설정 (임계값 100보다 조금 높게)
   curl -X PUT http://localhost:8003/api/inventory/raw-materials/{에스프레소원두ID}/stock \
     -H "Content-Type: application/json" \
     -d "110"
   ```

4. **주문 생성** (재고를 임계값 이하로 만들기)
   ```bash
   # 아메리카노 주문 (에스프레소 원두 18g 차감)
   # 재고 110 - 18 = 92 (< 100 임계값)
   curl -X POST http://localhost:8000/api/orders \
     -H "Content-Type: application/json" \
     -d '{
       "customerName": "알림 테스트",
       "customerEmail": "test@example.com",
       "items": [{
         "productId": 16,
         "productName": "아메리카노",
         "quantity": 1,
         "price": 4000.0
       }]
     }'
   ```

5. **알림 확인**
   - Notification Service 콘솔 로그 확인
   - 다음 메시지가 출력되어야 함:
     ```
     ========================================
     ⚠️  재고 부족 알림
     원재료 ID: ...
     원재료명: 에스프레소 원두
     현재 재고: 92
     발생 시간: ...
     ========================================
     ```

---

## 🔍 디버깅 팁

### 알림이 안 보일 때

1. **Notification Service가 실행 중인지 확인**
   ```bash
   # 로그에서 확인
   RabbitMQ 연결 확인됨. 리스너 컨테이너 시작 중...
   RabbitMQ 리스너 컨테이너 시작됨.
   ```

2. **RabbitMQ 큐 확인**
   - http://localhost:15672 접속
   - Queues 탭에서 `inventory.low` 큐 확인
   - 메시지가 쌓이는지 확인

3. **Inventory Service 로그 확인**
   - 재고 차감 로그 확인
   - 알림 이벤트 발행 로그 확인:
     ```
     재고 부족 알림 이벤트 발행: 원재료 에스프레소 원두 (ID: 5), 현재 재고: 92
     ```

4. **재고가 실제로 임계값 이하인지 확인**
   - 주문 전 재고: 110
   - 주문 후 재고: 92
   - 임계값: 100
   - **92 <= 100** 이므로 알림 발송됨

### 알림이 중복으로 발송될 때

- 같은 원재료에 대해 여러 번 알림이 발송될 수 있음
- 이는 정상 동작 (매 주문마다 체크하기 때문)
- 필요시 중복 방지 로직 추가 가능

---

## 🚀 향후 개선 사항

1. **알림 중복 방지**: 같은 원재료에 대해 일정 시간 내 한 번만 알림 발송
2. **알림 채널 확장**: 이메일, SMS, 슬랙, 웹훅 등
3. **알림 히스토리 저장**: 데이터베이스에 알림 이력 저장
4. **대시보드 연동**: 웹 대시보드에서 알림 확인
5. **임계값별 알림 레벨**: 경고, 위험, 긴급 등 레벨 구분

---

이 문서를 참고하여 알림 시스템을 테스트하고 확인하세요!


