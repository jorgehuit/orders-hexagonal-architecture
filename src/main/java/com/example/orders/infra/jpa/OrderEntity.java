package com.example.orders.infra.jpa;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * JPA entity: the shape of the table. It is NOT the domain.
 * It has a no-args constructor and annotations because JPA requires them;
 * keeping it separate stops those requirements from leaking into Order.
 */
@Entity
@Table(name = "orders")
public class OrderEntity {

    @Id
    private UUID id;
    private String customerId;
    private String customerName;
    private String status;
    private String currency;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "order_id")
    @OrderColumn(name = "position")
    private List<OrderLineEntity> lines = new ArrayList<>();

    protected OrderEntity() {
    }

    public OrderEntity(UUID id, String customerId, String customerName, String status, String currency,
                       List<OrderLineEntity> lines) {
        this.id = id;
        this.customerId = customerId;
        this.customerName = customerName;
        this.status = status;
        this.currency = currency;
        this.lines = new ArrayList<>(lines);
    }

    public UUID getId() { return id; }
    public String getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public String getStatus() { return status; }
    public String getCurrency() { return currency; }
    public List<OrderLineEntity> getLines() { return lines; }
}
