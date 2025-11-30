package com.example.product.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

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

    public static final String ORDER_CREATED_QUEUE = "order.created";
    public static final String ORDER_STATUS_CHANGED_QUEUE = "order.status.changed";
    public static final String INVENTORY_UPDATED_QUEUE = "inventory.updated";
    public static final String MENU_STOCK_EXHAUSTED_QUEUE = "menu.stock.exhausted";
    public static final String EXCHANGE_NAME = "coffee-shop-exchange";

    @Bean
    public DirectExchange exchange() {
        return new DirectExchange(EXCHANGE_NAME, true, false);
    }

    @Bean
    public Queue orderCreatedQueue() {
        return new Queue(ORDER_CREATED_QUEUE, true, false, false);
    }

    @Bean
    public Binding bindingOrderCreated(Queue orderCreatedQueue, DirectExchange exchange) {
        return BindingBuilder.bind(orderCreatedQueue)
                .to(exchange)
                .with(ORDER_CREATED_QUEUE);
    }

    @Bean
    public Queue orderStatusChangedQueue() {
        return new Queue(ORDER_STATUS_CHANGED_QUEUE, true, false, false);
    }

    @Bean
    public Queue inventoryUpdatedQueue() {
        return new Queue(INVENTORY_UPDATED_QUEUE, true, false, false);
    }

    @Bean
    public Queue menuStockExhaustedQueue() {
        return new Queue(MENU_STOCK_EXHAUSTED_QUEUE, true, false, false);
    }

    @Bean
    public Binding orderStatusChangedBinding(Queue orderStatusChangedQueue, DirectExchange exchange) {
        return BindingBuilder.bind(orderStatusChangedQueue)
                .to(exchange)
                .with(ORDER_STATUS_CHANGED_QUEUE);
    }

    @Bean
    public Binding inventoryUpdatedBinding(Queue inventoryUpdatedQueue, DirectExchange exchange) {
        return BindingBuilder.bind(inventoryUpdatedQueue)
                .to(exchange)
                .with(INVENTORY_UPDATED_QUEUE);
    }

    @Bean
    public Binding menuStockExhaustedBinding(Queue menuStockExhaustedQueue, DirectExchange exchange) {
        return BindingBuilder.bind(menuStockExhaustedQueue)
                .to(exchange)
                .with(MENU_STOCK_EXHAUSTED_QUEUE);
    }

    @Bean
    public MessageConverter messageConverter() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}

