# ApexTrader (MVP v1)

Educational simulated order-processing and matching-engine backend built with **Java 21**, **Spring Boot 4.1.4**, **PostgreSQL 16**, **Flyway**, **Docker**, and **JUnit 5 / Mockito**.

> Note: This is a learning and portfolio simulation project, not a production trading system.

## Architecture

```
Client / Swagger UI
       │
       ▼
OrderController / TradeController / HealthController
  (@Valid + GlobalExceptionHandler -> clean 400 JSON)
       │
       ▼
OrderService (@Transactional)
  ├── OrderBook (in-memory synchronized TreeMap + FIFO Queue)
  ├── OrderRepository (PostgreSQL `orders`)
  └── TradeRepository (PostgreSQL `trades`)
```

## Key Features
- **Price-Time Priority Matching (FIFO):** `OrderBook` uses a descending `TreeMap` for `BUY` orders, ascending `TreeMap` for `SELL` orders, and FIFO `LinkedList` queues at each price level.
- **Thread-Safe In-Memory Book:** Java `synchronized` methods protect concurrent order matching and cancellations.
- **Transactional Persistence:** Matching executes in memory (`matchOrders(List<Trade>)`), and updated orders plus executed trades persist atomically via `@Transactional` (`saveAll`).
- **Ghost-Order Fix on Cancel:** `PATCH /orders/{id}/cancel` updates PostgreSQL **and** removes the order from the live in-memory `OrderBook`.
- **Input Validation & Error Handling:** Jakarta Bean Validation (`@Valid`) with `@RestControllerAdvice` returning structured `400 Bad Request` JSON.
- **Versioned Schema & API Docs:** Flyway migrations (`V1` orders, `V2` trades) and interactive **Swagger UI** (`/swagger-ui.html`).
- **Automated Testing & CI:** **8/8** passing tests (`ApexTraderApplicationTests`, `OrderBookTest` `4/4`, `OrderServiceTest` Mockito `3/3`) running automatically on push/PR via **GitHub Actions**.

## REST API Endpoints

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/health` | Service health check |
| `POST` | `/orders` | Validate, save, and match a new order |
| `GET` | `/orders` | List all orders |
| `GET` | `/orders/{id}` | Fetch a single order (`404` if missing) |
| `PATCH` | `/orders/{id}/cancel` | Cancel an `OPEN` order and remove it from `OrderBook` (`404`/`409`) |
| `GET` | `/trades` | List all executed trades |

## Run Locally
1. Create a local `.env` with `POSTGRES_DB`, `POSTGRES_USER`, and `POSTGRES_PASSWORD`.
2. Start PostgreSQL: `docker compose up -d` (runs on port `5434`).
3. Run tests: `mvnw test` (Windows) or `./mvnw test` (Linux/macOS).
4. Start app: `mvnw spring-boot:run`
5. Open Swagger UI: `http://localhost:8082/swagger-ui.html`

## Known Limitations & Next Iterations
- In-memory `OrderBook` is not yet rebuilt from `OPEN`/`PARTIAL` DB rows on restart.
- Single-symbol matching focus (price-time priority across all orders in one book).
- Planned post-MVP enhancements: per-symbol order books, startup recovery, JWT auth, and cloud VM deployment (`Nginx` + `Docker`).