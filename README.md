# Orders: a hexagonal architecture example

A small REST API to create, ship, cancel and get orders.
It is small on purpose: the point is to see **the architecture**, not the business.

- Java 25 (LTS) + Spring Boot 4.2
- Swappable persistence: JPA with H2, or in memory
- HTTP errors as Problem Details (RFC 9457)
- Domain tests without Spring, plus an ArchUnit test that enforces the dependency rules

## Architecture diagram

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/architecture-dark.png">
  <img alt="Hexagonal architecture of orders-hexagonal: HTTP client, OrderController, inbound ports, application services, Order domain, OrderRepository port, and the JPA and in-memory adapters" src="docs/architecture-light.png">
</picture>

Made with [Archify](https://github.com/tt-a1i/archify). For the interactive version (click a box to see what it does), download [`docs/architecture.html`](docs/architecture.html) and open it in your browser.

## The idea in one picture

```
                 ┌──────────────────────── infra ────────────────────────┐
                 │                                                       │
   HTTP  ──────► │  rest/OrderController                                 │
                 │        │ uses                                         │
                 │        ▼                                              │
                 │  ┌─────────────── application ────────────────┐       │
                 │  │  port/in  (CreateOrderUseCase, ...)         │       │
                 │  │        ▲ implements                         │       │
                 │  │  service/  (CreateOrderService, ...)        │       │
                 │  │        │ uses                               │       │
                 │  │        ▼                                    │       │
                 │  │  ┌──────────── domain ─────────────┐        │       │
                 │  │  │ Order, OrderLine, Money, ...    │        │       │
                 │  │  │ (business rules, plain Java)    │        │       │
                 │  │  └─────────────────────────────────┘        │       │
                 │  │  port/out  (OrderRepository)                │       │
                 │  └────────────────────▲────────────────────────┘       │
                 │                       │ implement                      │
                 │        jpa/OrderJpaAdapter   memory/InMemoryOrderAdapter ───► H2 / Map
                 └───────────────────────────────────────────────────────┘
```

**The golden rule: dependencies point inward.**
`infra` knows `application` and `domain`; `application` knows `domain`;
`domain` knows nobody. Not Spring, not JPA, not Jackson.

## The layers, one by one

Everything lives in `src/main/java/com/example/orders/`.

### 1. `domain/`: the heart

Business rules, written in plain Java with `record`s.

| Class | What it does |
|---|---|
| `Order` | Aggregate root. Cannot be empty, cannot mix currencies, computes its total. `ship()` and `cancel()` return a new order (it is immutable). **A SHIPPED order cannot be cancelled.** |
| `OrderLine` | Product, quantity (> 0) and unit price. |
| `Money` | Value object: non-negative amount, ISO currency, two decimals. |
| `Customer`, `OrderId`, `OrderStatus` | Domain values. `OrderId` is a typed id so it cannot be confused with another UUID. |
| `BusinessRuleException` | What the domain throws when a rule is violated. It does not know it will end up as an HTTP 422. |

Since it depends on nothing, you test it with a plain `new` (see `OrderTest`).

### 2. `application/`: the use cases

Describes **what** the system can do and **what it needs** from the outside.

- `port/in/`: **inbound ports**: `CreateOrderUseCase`, `ShipOrderUseCase`,
  `CancelOrderUseCase`, `GetOrderUseCase`. They are interfaces; the controller depends on them.
- `port/out/`: **outbound port**: `OrderRepository`. The application says
  "I need to save and find orders" in its own terms, without saying how.
- `service/`: the use case implementations. **They orchestrate, they don't decide**:
  they load the order, ask the domain to change state and save it.
  Look at `CancelOrderService`: the "cannot cancel if SHIPPED" rule is not there,
  it is in `Order.cancel()`.

Services have no `@Service`. They are registered in `infra/config`, so this layer stays free of Spring.

### 3. `infra/`: the adapters

Everything that touches a concrete technology.

- `rest/`: **inbound adapter**.
  - `OrderController`: receives HTTP and calls the inbound ports.
  - `OrderDtos`: the JSON shape (with `@Valid`). Separate from the domain so the API
    and the model can evolve independently.
  - `OrderRestMapper`: DTO ⇄ command / domain.
  - `ErrorHandler`: domain exception → `ProblemDetail` (422, 404, 400).
- `jpa/`: **outbound adapter** with JPA + H2.
  - `OrderEntity`, `OrderLineEntity`: the table shape, with everything JPA requires
    (no-args constructor, annotations). That is why they are **not** the domain.
  - `OrderJpaMapper`: domain ⇄ entity.
  - `OrderJpaAdapter`: implements `OrderRepository` using Spring Data.
- `memory/`: **another outbound adapter** for the same port, backed by a `Map`.
- `config/`: the "assembler": wires each port to its implementation.

## How to run it

You need JDK 25. The Maven wrapper downloads Maven for you.

```bash
./mvnw test             # 23 tests
./mvnw spring-boot:run  # starts on http://localhost:8080 with JPA + H2
```

### Swap the adapter without touching the core

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments=--orders.persistence=memory
```

That property (also in `application.properties`) decides which bean implements
`OrderRepository`. Not a single line of `domain/` or `application/` changes.
That is the whole point of the hexagon.

### Try the API

```bash
# Create
curl -i -X POST localhost:8080/orders -H 'Content-Type: application/json' -d '{
  "customerId": "c-1", "customerName": "Ana", "currency": "USD",
  "lines": [{"product": "Coffee", "quantity": 2, "unitPrice": 45.50}]
}'

# With the returned id (it is also in the Location header):
curl localhost:8080/orders/{id}
curl -X POST localhost:8080/orders/{id}/ship
curl -X POST localhost:8080/orders/{id}/cancel   # → 422, a SHIPPED order cannot be cancelled
```

Error response (Problem Details):

```json
{
  "type": "https://example.com/problems/business-rule",
  "title": "Business rule violated",
  "status": 422,
  "detail": "A SHIPPED order cannot be cancelled"
}
```

## The tests, and what each one shows

| Test | Spring | What it shows |
|---|---|---|
| `domain/OrderTest`, `MoneyTest` | No | Business rules are tested in milliseconds, with nothing around them. |
| `application/OrderServicesTest` | No | Use cases are tested by wiring them by hand to the in-memory adapter. The outbound port makes that possible. |
| `architecture/HexagonalArchitectureTest` | No | ArchUnit enforces the dependency rule: if someone adds `@Service`, `@Entity` or imports Jackson in `domain` or `application`, **the build fails**. |
| `infra/OrderApiTest` | Yes | End to end: HTTP → controller → use case → domain → JPA → H2. |
| `infra/InMemoryOrderApiTest` | Yes | The same API with the other adapter, changing only one property. |

Try breaking the architecture: add `@org.springframework.stereotype.Service` to
`CreateOrderService` and run `./mvnw test -Dtest=HexagonalArchitectureTest`.

## Suggested reading order

1. `domain/Order.java` and `domain/OrderTest.java`
2. `application/port/out/OrderRepository.java`
3. `application/service/CancelOrderService.java`
4. `infra/rest/OrderController.java` and `infra/rest/ErrorHandler.java`
5. `infra/jpa/OrderJpaAdapter.java` and `infra/memory/InMemoryOrderAdapter.java`
6. `infra/config/UseCaseConfig.java`
7. `architecture/HexagonalArchitectureTest.java`

## Design decisions worth knowing

- **Two models (domain and JPA entity) with a mapper between them.** More code, but the
  domain stays free of JPA's requirements. Small projects sometimes merge them; here they
  are kept apart so the boundary is visible.
- **Transactions live in the JPA adapter** (`@Transactional` on `OrderJpaAdapter`).
  That is enough because each use case saves a single aggregate. If a use case had to
  write several things at once, you would wrap the service in a transaction from
  `infra/config` (for example with `TransactionTemplate`), without putting Spring in `application`.
- **Immutability.** `Order` is a `record`: changing state creates a new one. That makes the
  rules easy to reason about and to test.
- **Natural next steps:** replace H2 with PostgreSQL using Testcontainers (only `infra/jpa`
  and the tests change), or add an outbound port to notify shipments (e.g. `OrderNotifier`)
  with an adapter that sends emails or publishes to a queue.
