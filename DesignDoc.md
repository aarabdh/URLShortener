# 🧭 Phase 0 — Define the System Clearly

Before coding, lock down behavior.

### Core features

* Create short URL
* Redirect short → original
* Track click count

### Example flow

```text
POST /shorten
→ returns: short.ly/abc123

GET /abc123
→ redirects to original URL
→ increments analytics
```

---

# 🧱 Phase 1 — Start as a Monolith (IMPORTANT)

Do NOT start with microservices. Build one clean app first.

### Step 1: Create Spring Boot project

Dependencies:

* Spring Web
* Spring Data JPA
* PostgreSQL Driver
* Lombok

---

### Step 2: Design DB schema

```sql
urls (
  id BIGSERIAL PRIMARY KEY,
  original_url TEXT NOT NULL,
  short_code VARCHAR(10) UNIQUE,
  created_at TIMESTAMP,
  click_count BIGINT DEFAULT 0
)
```

---

### Step 3: Core logic

#### Shorten URL

* Generate unique code (Base62 encoding or random string)
* Store mapping

#### Redirect

* Lookup by short_code
* Increment click_count
* Return HTTP 302

---

### Step 4: Implement endpoints

```java
@PostMapping("/shorten")
public String shorten(@RequestBody String url);

@GetMapping("/{code}")
public ResponseEntity<Void> redirect(@PathVariable String code);
```

---

### Step 5: Test locally

* Use Postman / curl
* Ensure:

    * Redirect works
    * Duplicate handling works

---

# 🧩 Phase 2 — Split into Microservices

Now break the monolith.

### Target architecture

```
[API Gateway]
      |
 -------------------------
 |           |           |
URL       Redirect    Analytics
Service    Service     Service
```

---

## Step 6: Create services

### 1. URL Service

* Handles creation
* Stores mappings

**Endpoints**

```
POST /urls
GET /urls/{code}
```

---

### 2. Redirect Service

* Handles incoming traffic
* Calls URL Service
* Returns redirect

---

### 3. Analytics Service

* Tracks clicks
* Stores events separately

---

### Step 7: Inter-service communication

Start simple:

* Use REST via `RestTemplate` or `WebClient`

Later:

* Replace with Kafka (event-driven)

---

# 🐳 Phase 3 — Dockerize Everything

### Step 8: Write Dockerfile (for each service)

```dockerfile
FROM openjdk:17-jdk-slim
COPY target/app.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

---

### Step 9: Use docker-compose

```yaml
version: '3'
services:
  url-service:
    build: ./url-service
    ports:
      - "8081:8080"

  redirect-service:
    build: ./redirect-service
    ports:
      - "8082:8080"

  postgres:
    image: postgres
```

---

### Step 10: Test full flow

* Create short URL
* Hit redirect-service
* Verify behavior

---

# ⚡ Phase 4 — Add API Gateway

Use **Spring Cloud Gateway**

### Step 11: Gateway routes

```yaml
routes:
  - id: url-service
    uri: http://url-service:8080
    predicates:
      - Path=/api/urls/**

  - id: redirect
    uri: http://redirect-service:8080
    predicates:
      - Path=/**
```

---

### Why this matters

* Central entry point
* Later: auth, rate limiting

---

# 📡 Phase 5 — Add Messaging (Kafka)

Now make analytics async.

### Step 12: Add Kafka

Flow:

```
Redirect Service → Kafka → Analytics Service
```

### Redirect Service

```java
kafkaTemplate.send("click-events", code);
```

### Analytics Service

```java
@KafkaListener(topics = "click-events")
public void consume(String code);
```

---

### Why this matters

* Decoupling
* Handles traffic spikes
* Real-world pattern

---

# ☸️ Phase 6 — Kubernetes Deployment

Use **Minikube** or **Kind**

---

### Step 13: Create deployments

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: url-service
spec:
  replicas: 2
```

---

### Step 14: Create services

```yaml
kind: Service
spec:
  type: ClusterIP
```

---

### Step 15: Add Ingress

Expose your app externally.

---

# 📊 Phase 7 — Add Production Features

### Step 16: Caching (Redis)

* Cache short_code → URL
* Reduce DB hits

---

### Step 17: Rate limiting

* Prevent abuse

---

### Step 18: Observability

* Logs (ELK)
* Metrics (Prometheus + Grafana)

---

### Step 19: Fault tolerance

* Retry logic
* Circuit breaker (Resilience4j)

---

# 🧠 Key Design Decisions (you should think about)

### 1. Short code generation

* Random vs hash
* Collision handling

### 2. DB choice

* PostgreSQL vs Redis vs NoSQL

### 3. Scaling

* Redirect service = high traffic
* URL service = low traffic

---

# 🗺️ Suggested Timeline

### Day 1–2

* Monolith complete

### Day 3–4

* Split services + REST communication

### Day 5

* Docker + docker-compose

### Day 6–7

* Kafka + async analytics

### Day 8+

* Kubernetes + scaling

---

# If you want to go deeper

I can help you with:

* Exact **project structure (multi-module Maven/Gradle)**
* **Code templates** for each service
* Kafka + Spring config (this part trips people up)
* Kubernetes YAML that actually works locally

Just tell me where you want to focus next.
