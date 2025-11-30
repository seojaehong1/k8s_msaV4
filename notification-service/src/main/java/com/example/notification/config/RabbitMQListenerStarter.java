package com.example.notification.config;

import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQListenerStarter implements ApplicationListener<ApplicationReadyEvent> {

    @Autowired(required = false)
    private RabbitListenerEndpointRegistry rabbitListenerEndpointRegistry;

    @Autowired(required = false)
    private ConnectionFactory connectionFactory;

    @Value("${spring.rabbitmq.listener.simple.retry.max-attempts:15}")
    private int maxAttempts;

    @Value("${spring.rabbitmq.listener.simple.retry.initial-interval:5000}")
    private String initialIntervalStr;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        if (rabbitListenerEndpointRegistry != null && connectionFactory != null) {
            new Thread(() -> {
                org.springframework.amqp.rabbit.connection.Connection testConnection = null;
                for (int i = 1; i <= maxAttempts; i++) {
                    try {
                        // 연결 테스트 (연결 후 즉시 닫기)
                        testConnection = connectionFactory.createConnection();
                        if (testConnection != null && testConnection.isOpen()) {
                            testConnection.close();
                            System.out.println("RabbitMQ 연결 확인됨. 리스너 컨테이너 시작 중...");
                            
                            // 리스너 시작 시도
                            try {
                                rabbitListenerEndpointRegistry.start();
                                System.out.println("RabbitMQ 리스너 컨테이너 시작됨.");
                                return;
                            } catch (Exception listenerException) {
                                System.err.println("리스너 시작 실패 (재시도 중): " + listenerException.getMessage());
                                // 리스너 시작 실패해도 연결은 성공했으므로 재시도
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("RabbitMQ 연결 대기 중... (시도 " + i + "/" + maxAttempts + "): " + e.getMessage());
                    } finally {
                        // 테스트 연결 정리
                        if (testConnection != null && testConnection.isOpen()) {
                            try {
                                testConnection.close();
                            } catch (Exception ignored) {}
                        }
                    }
                    
                    // 재시도 전 대기
                    if (i < maxAttempts) {
                        try {
                            long interval = parseInterval(initialIntervalStr);
                            Thread.sleep(interval);
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                    }
                }
                System.err.println("RabbitMQ 연결 실패: 최대 재시도 횟수 초과. 리스너는 나중에 자동으로 시작될 수 있습니다.");
            }).start();
        }
    }

    private long parseInterval(String intervalStr) {
        if (intervalStr == null || intervalStr.isEmpty()) {
            return 5000; // 기본값 5초
        }
        // "5000ms" 형식에서 숫자만 추출
        String numeric = intervalStr.replaceAll("[^0-9]", "");
        if (numeric.isEmpty()) {
            return 5000;
        }
        return Long.parseLong(numeric);
    }
}

