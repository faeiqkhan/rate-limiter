# Rate Limiter (Spring Boot + Redis)

A Spring Boot application implementing a **Redis-backed API rate limiter** to control the number of requests a user can make within a given time window.

This project demonstrates real-world backend concepts such as request filtering, distributed counters, JWT-based user identification, and externalized configuration.

---

## 🚀 Features

- Fixed-window rate limiting using Redis
- Configurable limits via `application.properties`
- Path-based exclusion (health checks, public endpoints)
- JWT-based user identification (`Authorization: Bearer <token>`)
- Concurrency-safe request counting
- Clean separation of concerns (Filter, Service, Config)

---

## 🧠 How It Works

1. Incoming requests pass through a `OncePerRequestFilter`
2. User identity is extracted from the JWT `sub` claim
3. Redis stores request counts per user with TTL
4. Requests exceeding the limit receive **HTTP 429**
5. Counters reset automatically after the time window expires

---

## 🛠 Tech Stack

- Java 17+
- Spring Boot
- Spring Web
- Spring Data Redis
- Redis
- JJWT (JWT parsing)
- Maven

---

## ⚙️ Configuration

### application.properties

```properties
ratelimiter.max-requests=5
ratelimiter.window-seconds=60
ratelimiter.excluded-paths=/actuator/health,/swagger-ui,/v3/api-docs

jwt.secret=ThisIsAVeryStrongJWTSecretKeyWithAtLeast32Chars!!
```

---

## 🔐 Authentication

Requests must include a valid JWT:

```
Authorization: Bearer <JWT>
```

The user identifier is extracted from the `sub` (subject) claim.

---

## ▶️ Running the Project

### Prerequisites
- Java 17+
- Redis running locally on port 6379

### Start Redis
```bash
redis-server
```

### Run the application
```bash
mvn spring-boot:run
```

---

## 🧪 Test Endpoint

```
GET /api/test
```

Expected behavior:
- First N requests → 200 OK
- Requests beyond limit → 429 Too Many Requests
- Limit resets after time window

---

## 📌 Future Improvements

- Sliding window rate limiting
- Token bucket algorithm
- Per-endpoint rate limits
- Redis failure fallback
- Integration tests using Testcontainers

---

## 📄 License

MIT
