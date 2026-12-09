package com.example.orders.infra.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/** Spring Data repository. An internal detail of the JPA adapter. */
interface OrderSpringDataRepository extends JpaRepository<OrderEntity, UUID> {
}
