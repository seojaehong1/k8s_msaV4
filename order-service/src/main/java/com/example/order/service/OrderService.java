package com.example.order.service;

import com.example.order.dto.OrderCreateRequest;
import com.example.order.dto.OrderItemRequest;
import com.example.order.exception.InventoryUnavailableException;
import com.example.order.messaging.OrderMessageProducer;
import com.example.order.model.Order;
import com.example.order.model.OrderItem;
import com.example.order.model.OrderStatus;
import com.example.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;
    private final OrderMessageProducer orderMessageProducer;
    
    @Value("${inventory.service.url:http://localhost:8004}")
    private String inventoryServiceUrl;

    // 전체 주문 조회
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // ID로 주문 조회
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("주문을 찾을 수 없습니다. ID: " + id));
    }

    // 사용자별 주문 조회 (최신순)
    public List<Order> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserIdOrderByOrderDateDesc(userId);
    }

    // 상태별 주문 조회
    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    // 오늘 주문 조회
    public List<Order> getTodayOrders() {
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        return orderRepository.findByOrderDateAfter(startOfDay);
    }

    // 주문 생성
    @Transactional
    public Order createOrder(OrderCreateRequest request) {
        // 주문 아이템 검증
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new RuntimeException("주문 항목이 필요합니다.");
        }

        // 재고 사전 검증 (동기적 호출)
        validateInventoryAvailability(request.getItems());

        // 주문 생성
        Order order = new Order();
        order.setUserId(request.getUserId());
        order.setCustomerName(request.getCustomerName());
        order.setCustomerEmail(request.getCustomerEmail());
        LocalDateTime orderDate = LocalDateTime.now();
        order.setOrderDate(orderDate);
        order.setMemo(request.getMemo());
        order.setStatus(OrderStatus.PENDING);
        
        // 초기 expectedCompletionTime 설정 (최소 조리 시간 5분으로 설정)
        // 아이템 추가 후 calculateTotals()에서 재계산됨
        order.setExpectedCompletionTime(orderDate.plusMinutes(5));

        // 주문 아이템 추가 및 검증
        for (OrderItemRequest itemRequest : request.getItems()) {
            // 필수 필드 검증
            if (itemRequest.getMenuId() == null) {
                throw new RuntimeException("메뉴 ID가 필요합니다.");
            }
            if (itemRequest.getMenuName() == null || itemRequest.getMenuName().trim().isEmpty()) {
                throw new RuntimeException("메뉴 이름이 필요합니다.");
            }
            if (itemRequest.getPrice() == null || itemRequest.getPrice() <= 0) {
                throw new RuntimeException("유효한 가격이 필요합니다.");
            }
            if (itemRequest.getQuantity() == null || itemRequest.getQuantity() <= 0) {
                throw new RuntimeException("유효한 수량이 필요합니다.");
            }
            if (itemRequest.getPreparationTime() == null || itemRequest.getPreparationTime() < 0) {
                throw new RuntimeException("유효한 조리 시간이 필요합니다.");
            }

            // Product Service에서 메뉴 정보 조회 (실제로는 Feign Client 사용 권장)
            // 여기서는 간단히 직접 값을 사용
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setMenuId(itemRequest.getMenuId());
            item.setMenuName(itemRequest.getMenuName());
            item.setMenuCode(itemRequest.getMenuCode());
            item.setPrice(itemRequest.getPrice());
            item.setQuantity(itemRequest.getQuantity());
            item.setPreparationTime(itemRequest.getPreparationTime());
            item.setTemperature(itemRequest.getTemperature());
            item.setOptions(itemRequest.getOptions());

            // addOrderItem은 자동으로 calculateTotals()를 호출하여 expectedCompletionTime을 설정합니다
            order.addOrderItem(item);
        }

        // 총액 및 예상 완료 시간 계산 (아이템이 없는 경우를 대비해 한 번 더 호출)
        order.calculateTotals();

        // 모든 데이터가 설정된 후 한 번에 저장 (cascade로 OrderItem도 함께 저장됨)
        Order savedOrder = orderRepository.save(order);
        
        // 주문 생성 이벤트 발행 (예외 처리 필수 - RabbitMQ 연결 실패 시에도 주문 저장은 성공해야 함)
        try {
            orderMessageProducer.sendOrderCreatedEvent(savedOrder);
        } catch (Exception e) {
            // RabbitMQ 연결 실패해도 주문 저장은 성공
            log.error("주문 이벤트 발행 실패: 주문 ID={}, 오류={}", savedOrder.getId(), e.getMessage());
            // 주문은 이미 저장되었으므로 계속 진행
        }
        
        return savedOrder;
    }

    // 주문 상태 변경
    @Transactional
    public Order updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Order order = getOrderById(orderId);

        // 상태 전환 가능 여부 체크
        if (!order.getStatus().canTransitionTo(newStatus)) {
            throw new RuntimeException(
                    "주문 상태를 변경할 수 없습니다. 현재: " + order.getStatus() + ", 요청: " + newStatus
            );
        }

        order.updateStatus(newStatus);
        return orderRepository.save(order);
    }

    // 주문 취소
    @Transactional
    public Order cancelOrder(Long orderId) {
        Order order = getOrderById(orderId);

        // 완료된 주문은 취소 불가
        if (order.getStatus() == OrderStatus.COMPLETED) {
            throw new RuntimeException("완료된 주문은 취소할 수 없습니다.");
        }

        order.updateStatus(OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }

    // 준비 중인 주문 조회 (조리 중 + 준비 완료)
    public List<Order> getActiveOrders() {
        List<Order> preparing = orderRepository.findByStatus(OrderStatus.PREPARING);
        List<Order> ready = orderRepository.findByStatus(OrderStatus.READY);
        preparing.addAll(ready);
        return preparing;
    }

    // 주문 삭제 (관리자용)
    @Transactional
    public void deleteOrder(Long orderId) {
        Order order = getOrderById(orderId);
        orderRepository.delete(order);
    }

    /**
     * 재고 가용성 검증 (동기적 호출)
     * Inventory-Service의 check-stock API를 호출하여 재고 부족 시 주문 생성을 차단
     * 옵션 정보도 함께 전달하여 옵션 추가 재료까지 검증
     */
    private void validateInventoryAvailability(List<OrderItemRequest> items) {
        for (OrderItemRequest item : items) {
            Long menuId = item.getMenuId();
            Integer quantity = item.getQuantity();
            String options = item.getOptions();  // 옵션 정보

            if (menuId == null || quantity == null || quantity <= 0) {
                continue; // 이미 다른 검증에서 처리됨
            }

            try {
                // 옵션이 있으면 URL에 포함
                String url = inventoryServiceUrl + "/api/inventory/check-stock?menuId=" + menuId + "&quantity=" + quantity;
                if (options != null && !options.trim().isEmpty()) {
                    // URL 인코딩 필요 (공백, 특수문자 처리)
                    url += "&options=" + java.net.URLEncoder.encode(options, "UTF-8");
                }
                
                log.info("재고 확인 요청: 메뉴 ID={}, 수량={}, 옵션={}", menuId, quantity, options);

                ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference<Map<String, Object>>() {}
                );

                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    Map<String, Object> body = response.getBody();
                    Boolean available = (Boolean) body.get("available");

                    if (available == null || !available) {
                        String message = (String) body.getOrDefault("message", "재고가 부족합니다.");
                        log.warn("재고 부족: 메뉴 ID={}, 수량={}, 옵션={}, 메시지={}", menuId, quantity, options, message);
                        throw new InventoryUnavailableException("주문 실패: " + message);
                    }

                    log.info("재고 확인 성공: 메뉴 ID={}, 수량={}, 옵션={}", 
                            menuId, quantity, options);
                } else {
                    log.warn("재고 확인 실패: 메뉴 ID={}, 응답 상태={}", menuId, response.getStatusCode());
                    throw new RuntimeException("재고 확인 중 오류가 발생했습니다.");
                }
            } catch (java.io.UnsupportedEncodingException e) {
                log.error("URL 인코딩 실패: 메뉴 ID={}, 옵션={}", menuId, options);
                throw new RuntimeException("옵션 정보 처리 중 오류가 발생했습니다.");
            } catch (RestClientException e) {
                log.error("재고 서비스 호출 실패: 메뉴 ID={}, 오류={}", menuId, e.getMessage());
                throw new RuntimeException("재고 서비스에 연결할 수 없습니다. 잠시 후 다시 시도해주세요.");
            }
        }
    }
}