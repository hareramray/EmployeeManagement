# 🎯 Backend Interview Guide — Employee Management System
## Spring Boot · JWT · Redis · Kafka · Kong

> Comprehensive interview prep: **Basic → Intermediate → Advanced → Expert**

---

## 🟢 Level 1 — Basic (Junior Developer)

### Spring Boot Fundamentals

**Q1: What is Spring Boot and why was it chosen?**
> Auto-configured framework on top of Spring. Powers REST APIs, security, caching, and Kafka with minimal boilerplate. Embedded Tomcat, no XML config needed.

**Q2: What does `@SpringBootApplication` combine?**
> `@Configuration` + `@EnableAutoConfiguration` + `@ComponentScan`

**Q3: What does `application.properties` configure in this project?**
> Server port (8080), H2 database, JWT secret/expiry, Kafka bootstrap servers, Redis host/port/TTL, Swagger paths.

**Q4: Difference between `@Controller` and `@RestController`?**
> `@RestController` = `@Controller` + `@ResponseBody`. All methods auto-serialize to JSON.

**Q5: List all HTTP methods in `EmployeeController` and their purpose.**
> - `GET /api/employees` — list all
> - `GET /api/employees/{id}` — get one
> - `POST /api/employees` — create
> - `PUT /api/employees/{id}` — update
> - `DELETE /api/employees/{id}` — delete

**Q6: Why use `ResponseEntity` instead of plain objects?**
> Wraps response with HTTP status + headers. Create returns `201 CREATED`, delete returns `204 NO_CONTENT`.

**Q7: What is H2 and why use it?**
> In-memory relational DB. Zero setup, resets on restart. Configured as `jdbc:h2:mem:employeedb`.

**Q8: What does `ddl-auto=create-drop` do?**
> Hibernate creates tables on startup from entities and drops them on shutdown.

**Q9: What annotations are on the `Employee` entity?**
> `@Entity`, `@Table`, `@Id`, `@GeneratedValue(IDENTITY)`, `@NotBlank`, `@Email`, `@Positive`, `@Size`, `@Data`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor`, `implements Serializable`.

**Q10: What Lombok annotations does this project use?**
> `@Data` (getters/setters/toString), `@Builder`, `@RequiredArgsConstructor` (DI via final fields), `@Slf4j` (logging), `@NoArgsConstructor`, `@AllArgsConstructor`.

**Q11: How does Spring Data JPA repository work?**
> `EmployeeRepository extends JpaRepository<Employee, Long>` — auto-generates `findAll()`, `findById()`, `save()`, `delete()` without SQL.

**Q12: What is `CommandLineRunner` and how is `DataInitializer` using it?**
> Runs code after startup. Seeds admin user (`admin/admin123`) and 3 sample employees. Checks `existsByUsername` to avoid duplicates.

---

## 🟡 Level 2 — Intermediate

### Security & JWT

**Q13: Explain the complete JWT auth flow.**
> 1. `POST /api/auth/login` with credentials
> 2. `AuthController` validates via `PasswordEncoder.matches()`
> 3. `JwtUtil.generateToken()` creates signed JWT (username, role, expiry)
> 4. Client stores token in `localStorage`
> 5. Each request: `JwtAuthFilter` extracts `Bearer` token from header
> 6. Filter validates token, sets `SecurityContext`
> 7. Spring Security grants/denies access

**Q14: Walk through `JwtAuthFilter`.**
> Extends `OncePerRequestFilter`. Extracts `Authorization` header → checks `"Bearer "` prefix → validates token → extracts username/role → creates `UsernamePasswordAuthenticationToken` with `SimpleGrantedAuthority` → sets in `SecurityContextHolder` → calls `filterChain.doFilter()`.

**Q15: What signing algorithm does `JwtUtil` use?**
> HMAC-SHA256 via `Keys.hmacShaKeyFor(secret.getBytes())`. Key must be ≥256 bits.

**Q16: Which endpoints are public vs protected in `SecurityConfig`?**
> Public: `/api/auth/**`, `/swagger-ui/**`, `/v3/api-docs/**`, `/h2-console/**`
> Protected: everything else (`/api/employees/**`, `/api/kafka/**`)

**Q17: Why is CSRF disabled?**
> JWT is in `Authorization` header, not cookies. CSRF only applies to cookie-based auth.

**Q18: How does password hashing work?**
> `BCryptPasswordEncoder.encode()` on registration. `BCryptPasswordEncoder.matches()` on login. Passwords are never stored in plain text.

**Q19: Why doesn't `AuthController` use `AuthenticationManager`?**
> It manually validates via `UserRepository.findByUsername()` + `PasswordEncoder.matches()`. Simpler than full `UserDetailsService` setup.

### Validation & Exceptions

**Q20: How does Bean Validation work?**
> `@Valid` on `@RequestBody Employee` triggers constraint checks (`@NotBlank`, `@Email`, `@Positive`). Failures throw `MethodArgumentNotValidException`.

**Q21: Explain `GlobalExceptionHandler`.**
> `@RestControllerAdvice` catches globally:
> - `RuntimeException` → `404` with message
> - `MethodArgumentNotValidException` → `400` with field-level errors map

### Redis Caching

**Q22: Why Redis over in-memory caching?**
> Distributed (survives restarts, shared across instances), supports TTL, eviction policies, monitoring.

**Q23: Explain caching annotations in `EmployeeService`.**
> - `@Cacheable("employees", key="'all'")` on `findAll()` — cache result
> - `@Cacheable("employee", key="#id")` on `findById()` — cache by ID
> - `@CachePut` on create/update — always execute + update cache
> - `@CacheEvict` on delete — remove from cache
> - `@Caching` — combines put + evict in one operation

**Q24: Why `@CachePut` on create instead of `@Cacheable`?**
> `@Cacheable` skips the method if cached. `@CachePut` always executes (writes to DB) then updates cache.

**Q25: Why evict the list cache on every write?**
> The "all employees" list becomes stale on any change. `@CacheEvict(value="employees", allEntries=true)` forces next `findAll()` to rebuild.

**Q26: What does `RedisConfig` configure?**
> `RedisCacheManager` with JSON serialization (`GenericJackson2JsonRedisSerializer`), string keys, separate TTLs (employees=5min, employee=10min), `disableCachingNullValues()`.

**Q27: Why does `Employee` implement `Serializable`?**
> Required for Redis serialization. Best practice for cache-eligible entities.

---

## 🔴 Level 3 — Advanced (Senior Developer)

### Kafka

**Q28: What event-driven pattern is used?**
> **Event Notification** — CRUD ops publish `EmployeeEvent` (CREATED/UPDATED/DELETED) to Kafka. Consumers process asynchronously, decoupling producer from downstream systems.

**Q29: Complete Kafka flow for creating an employee.**
> Controller → Service saves to DB → updates Redis → `EmployeeEventProducer.sendCreatedEvent()` → `ObjectMapper` serializes to JSON → `KafkaTemplate.send("employee-events", id, json)` → broker stores in partition → `@KafkaListener` consumer receives → deserializes → logs.

**Q30: Why is Kafka producer wrapped in try-catch?**
> Makes Kafka **optional**. If broker is down, CRUD still succeeds — only event is lost. Graceful degradation.

**Q31: Why use employee ID as Kafka message key?**
> Guarantees ordering within partition. All events for same employee go to same partition: CREATED → UPDATED → DELETED in order.

**Q32: Explain the serialization strategy.**
> Producer: `StringSerializer` for key/value. `ObjectMapper` converts `EmployeeEvent` to JSON string manually. Consumer: `StringDeserializer` + manual `ObjectMapper.readValue()`. Avoids coupling to Kafka's JsonSerializer.

**Q33: What does `KafkaConfig.employeeEventsTopic()` do?**
> Auto-creates `employee-events` topic with 3 partitions, replication factor 1 on startup via `NewTopic` bean.

**Q34: What does `auto-offset-reset=earliest` mean?**
> New consumer groups read from beginning (no missed messages). `latest` would skip existing messages.

### Architecture & Patterns

**Q35: Design patterns used?**
> Repository, Builder, Filter Chain, Pub-Sub (Kafka), Cache-Aside (Redis), DTO, Strategy (PasswordEncoder).

**Q36: Explain the layered architecture.**
> Controller (HTTP/validation) → Service (business logic/cache/events) → Repository (JPA) → DB. Cross-cutting: Security filter, Exception handler, Redis cache, Kafka events.

**Q37: How does Kong API Gateway work here?**
> Reverse proxy routing `/api/**` and `/swagger-ui/**` to `host.docker.internal:8080`. DB-less mode with declarative `kong.yml`. Can add rate limiting, auth, load balancing.

**Q38: Why `SessionCreationPolicy.STATELESS`?**
> JWT is self-contained — no server-side session needed. Prevents `HttpSession` creation, enables horizontal scaling (any server handles any request).

---

## ⚫ Level 4 — Expert (Architect / Lead)

**Q39: What changes for production?**
> PostgreSQL, Vault for secrets, Kafka replication=3 + SSL + Schema Registry, Redis Sentinel/Cluster, HTTPS, refresh tokens, rate limiting, OpenTelemetry, Micrometer+Prometheus, Kubernetes, integration tests.

**Q40: How to handle Redis downtime?**
> `@CacheErrorHandler` to catch `RedisConnectionFailureException`, Circuit breaker (Resilience4j), multi-layer caching (Caffeine L1 + Redis L2), Redis Sentinel for HA.

**Q41: Kafka consumer crashes after read but before processing?**
> Default `enable.auto.commit=true` commits periodically. Crash between commits = re-delivery (**at-least-once**). Fix: idempotent consumers, manual offset commits, or Kafka Transactions for exactly-once.

**Q42: How to scale horizontally?**
> Multiple backend instances (JWT is stateless), shared Redis cache, Kafka consumer group rebalancing (3 partitions = 3 parallel consumers), DB read replicas, Kong upstream load balancing.

**Q43: Cache consistency problem?**
> Two instances updating same employee = stale cache. Solutions: distributed locks (Redis SETNX), event-based invalidation via Kafka consumer, short TTL (already 5-10min), write-through cache.

**Q44: Is mapping `RuntimeException` to 404 correct?**
> Too broad — includes NPE, IllegalArgument, etc. Better: custom `EmployeeNotFoundException → 404`, generic `RuntimeException → 500`, catch-all `Exception → 500`.

**Q45: How to implement RBAC?**
> `@PreAuthorize("hasRole('ADMIN')")` on write methods, `@EnableMethodSecurity` on config. JWT already has `role` claim. Filter creates `SimpleGrantedAuthority(role)`. Users get `ROLE_USER` (read), admins get `ROLE_ADMIN` (full CRUD).

---

## 🎯 Scenario-Based Questions

**S1: Employee created but Kafka event never received?**
> Check logs for "📤 Kafka Event Sent" or "⚠️ Kafka unavailable". Verify broker: `docker-compose ps`. Check Kafdrop for messages. Verify `bootstrap-servers` config.

**S2: GET /api/employees is slow — is Redis working?**
> Check logs for "🔍 Cache MISS" (should only appear once). Run `docker exec redis-cache redis-cli keys "*"`. Ping Redis: `redis-cli ping → PONG`.

**S3: App throws `RedisConnectionFailureException`?**
> Check Redis container: `docker-compose ps`. Check port 6379: `netstat -ano | findstr :6379`. Test: `redis-cli ping`. Fallback: set `spring.cache.type=simple`.

---

## 💻 Code Walkthrough Questions

**C1: Why does `update()` call `employeeRepository.findById()` directly instead of `this.findById()`?**
> Spring AOP proxy limitation. Self-invocation (`this.findById()`) bypasses the proxy, so `@Cacheable` wouldn't work. Using repository directly ensures fresh DB data.

**C2: In `KafkaTemplate.send()`, what does `.whenComplete()` do?**
> `send()` returns `CompletableFuture`. `.whenComplete()` handles success/failure **asynchronously** — HTTP response returns before Kafka confirms delivery.

**C3: Why does `KafkaConfig` create a `NewTopic` bean?**
> Auto-creates the topic on startup. Without it, first message fails if `auto.create.topics.enable=false` on broker.

---

*End of Backend Interview Guide*
