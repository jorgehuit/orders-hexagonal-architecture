package com.example.orders.infra.config;

import com.example.orders.application.port.out.OrderRepository;
import com.example.orders.infra.memory.InMemoryOrderAdapter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Registers the in-memory adapter when orders.persistence=memory. */
@Configuration
public class PersistenceConfig {

    @Bean
    @ConditionalOnProperty(name = "orders.persistence", havingValue = "memory")
    OrderRepository inMemoryOrderRepository() {
        return new InMemoryOrderAdapter();
    }
}
