package com.example.orders.infrastructure.config;

import com.example.orders.domain.service.OrderDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrderDomainConfiguration {

    @Bean
    public OrderDomainService orderDomainService() {
        return new OrderDomainService();
    }
}
