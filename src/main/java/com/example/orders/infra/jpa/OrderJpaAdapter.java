package com.example.orders.infra.jpa;

import com.example.orders.application.port.out.OrderRepository;
import com.example.orders.domain.Order;
import com.example.orders.domain.OrderId;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * OUTBOUND (or "driven") adapter: implements the OrderRepository port
 * using JPA. Enabled with orders.persistence=jpa (the default).
 */
@Component
@ConditionalOnProperty(name = "orders.persistence", havingValue = "jpa", matchIfMissing = true)
public class OrderJpaAdapter implements OrderRepository {

    private final OrderSpringDataRepository springData;

    OrderJpaAdapter(OrderSpringDataRepository springData) {
        this.springData = springData;
    }

    @Override
    @Transactional
    public Order save(Order order) {
        var saved = springData.save(OrderJpaMapper.toEntity(order));
        return OrderJpaMapper.toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> findById(OrderId id) {
        return springData.findById(id.value()).map(OrderJpaMapper::toDomain);
    }
}
