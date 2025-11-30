package com.example.order.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {

    /**
     * 직접 URL 호출용 RestTemplate
     * @LoadBalanced 없이 직접 호스트:포트로 호출 (로컬 및 Kubernetes 모두)
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}