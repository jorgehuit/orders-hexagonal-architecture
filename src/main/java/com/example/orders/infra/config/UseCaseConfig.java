package com.example.orders.infra.config;

import com.example.orders.application.port.in.CancelOrderUseCase;
import com.example.orders.application.port.in.CreateOrderUseCase;
import com.example.orders.application.port.in.GetOrderUseCase;
import com.example.orders.application.port.in.ShipOrderUseCase;
import com.example.orders.application.port.out.OrderRepository;
import com.example.orders.application.service.CancelOrderService;
import com.example.orders.application.service.CreateOrderService;
import com.example.orders.application.service.GetOrderService;
import com.example.orders.application.service.ShipOrderService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The hexagon's "assembler": here, and only here, each inbound port is wired
 * to its service and each service to whichever outbound adapter is active.
 * This way the application layer needs no Spring annotations.
 */
@Configuration
public class UseCaseConfig {

    @Bean
    CreateOrderUseCase createOrderUseCase(OrderRepository repository) {
        return new CreateOrderService(repository);
    }

    @Bean
    GetOrderUseCase getOrderUseCase(OrderRepository repository) {
        return new GetOrderService(repository);
    }

    @Bean
    ShipOrderUseCase shipOrderUseCase(OrderRepository repository) {
        return new ShipOrderService(repository);
    }

    @Bean
    CancelOrderUseCase cancelOrderUseCase(OrderRepository repository) {
        return new CancelOrderService(repository);
    }
}
