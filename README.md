# 🍎 Fruit Provider API

**Description**: REST API for managing fruit stock and providers, built with Spring Boot and MySQL.
Implements full CRUD operations with a @ManyToOne relationship between entities, following MVC
architecture and TDD methodology.

## 📌 Exercise Statement

Develop a REST API to manage fruit stock and providers for a fruit shop. The application must:
- Allow CRUD operations on providers (name, country)
- Allow CRUD operations on fruits (name, weight, provider)
- Associate each fruit with a provider via @ManyToOne relationship
- Use MySQL as production database and H2 for testing
- Follow TDD (Test-Driven Development) approach
- Implement proper validation and exception handling
- Use DTO pattern to separate entities from API responses
- Support containerized deployment with Docker and Docker Compose

## ✨ Features

- **RESTful API** with proper HTTP status codes (200, 201, 204, 400, 404, 409)
- **Bean Validation** for input data (@NotBlank, @Positive, @NotNull)
- **Global Exception Handler** for centralized error management
- **DTO Pattern** to avoid exposing JPA entities
- **Separate Create/Update DTOs** for Fruit to prevent provider reassignment
- **Three-layer architecture**: Controller → Service → Repository
- **JPA @ManyToOne** relationship between Fruit and Provider
- **Derived Query Methods** (Spring Data JPA)
- **Circular dependency** resolved with @Lazy injection
- **Comprehensive test suite**:
    - Unit tests for Controller (MockMvc + @WebMvcTest)
    - Unit tests for Service (Mockito)
    - Integration tests (@SpringBootTest)
- **Docker support** with multi-stage build and Docker Compose

## 🛠 Technologies

**Backend Framework:**
- Java 21 (LTS)
- Spring Boot 4.0.3
- Spring Data JPA
- Spring Web MVC
- Spring Validation
- Hibernate ORM 7.2.4

**Database:**
- MySQL 8.0 (production)
- H2 Database (testing, in-memory)

**Build Tool:**
- Maven

**Testing:**
- JUnit 5
- Mockito
- MockMvc
- AssertJ

**DevOps:**
- Docker
- Docker Compose
- Multi-stage Dockerfile

**Development Tools:**
- IntelliJ IDEA
- Git/GitHub
- Postman/curl
- Spring Boot DevTools
- Lombok

## 🚀 Installation and Execution

### Prerequisites
- Docker and Docker Compose installed
- Java 21 (for local execution without Docker)
- Maven 3.9+ or use included wrapper `./mvnw`

### 1. Clone the repository

**Using SSH:**
```bash
git clone git@github.com:federicopratico/S4.2-fruit-api-MySQL.git
cd S4.2-fruit-api-MySQL
```

**Using HTTPS:**
```bash
git clone https://github.com/federicopratico/S4.2-fruit-api-MySQL.git
cd S4.2-fruit-api-MySQL
```

### 2. Run with Docker Compose (recommended)
```bash
# Build and start all services (app + MySQL)
docker compose up --build
```

The API will be available at `http://localhost:8080`.

### 3. Run locally (without Docker)
```bash
# Start MySQL container only
docker compose up mysql -d

# Run the application
./mvnw spring-boot:run
```

### 4. Run with IntelliJ IDEA

1. Open IntelliJ IDEA
2. **File → Open** → Select the cloned project folder
3. Wait for Maven to download dependencies
4. Locate `FruitApiMySqlApplication.java` in `src/main/java/.../fruit/`
5. **Right-click → Run 'FruitApiMySqlApplication'**
6. The application will start on `http://localhost:8080`

**Run tests in IntelliJ:**
- **Right-click on `src/test/java` → Run 'All Tests'**
- Or run individual test classes by right-clicking on them

### 5. Run tests with Maven
```bash
./mvnw clean test
```

## 📸 Demo

### Provider Endpoints

#### Create Provider (POST)
```bash
curl -X POST http://localhost:8080/providers \
  -H "Content-Type: application/json" \
  -d '{"name":"FreshFarms","country":"Spain"}'

# Response: 201 Created
{
  "id": 1,
  "name": "FreshFarms",
  "country": "Spain"
}
```

#### Get All Providers (GET)
```bash
curl http://localhost:8080/providers

# Response: 200 OK
[
  {"id": 1, "name": "FreshFarms", "country": "Spain"},
  {"id": 2, "name": "TropicalCo", "country": "Brazil"}
]
```

#### Update Provider (PUT)
```bash
curl -X PUT http://localhost:8080/providers/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"FreshFarms Italy","country":"Italy"}'

# Response: 200 OK
{
  "id": 1,
  "name": "FreshFarms Italy",
  "country": "Italy"
}
```

#### Delete Provider (DELETE)
```bash
curl -X DELETE http://localhost:8080/providers/1

# Response: 204 No Content
```

### Fruit Endpoints

#### Create Fruit (POST)
```bash
curl -X POST http://localhost:8080/fruits \
  -H "Content-Type: application/json" \
  -d '{"name":"Apple","weightInKilos":5,"providerId":1}'

# Response: 201 Created
{
  "id": 1,
  "name": "Apple",
  "weightInKilos": 5,
  "providerId": 1
}
```

#### Get Fruits by Provider (GET)
```bash
curl http://localhost:8080/fruits?providerId=1

# Response: 200 OK
[
  {"id": 1, "name": "Apple", "weightInKilos": 5, "providerId": 1},
  {"id": 2, "name": "Banana", "weightInKilos": 3, "providerId": 1}
]
```

#### Update Fruit (PUT)
```bash
curl -X PUT http://localhost:8080/fruits/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Green Apple","weightInKilos":6}'

# Response: 200 OK
{
  "id": 1,
  "name": "Green Apple",
  "weightInKilos": 6,
  "providerId": 1
}
```

#### Delete Fruit (DELETE)
```bash
curl -X DELETE http://localhost:8080/fruits/1

# Response: 204 No Content
```

#### Validation Error Example
```bash
curl -X POST http://localhost:8080/providers \
  -H "Content-Type: application/json" \
  -d '{"name":"","country":"Spain"}'

# Response: 400 Bad Request
{
  "status": 400,
  "message": "Validation failed",
  "errors": {
    "name": "Provide a name for the new provider"
  }
}
```

#### Duplicate Name Error Example
```bash
curl -X POST http://localhost:8080/providers \
  -H "Content-Type: application/json" \
  -d '{"name":"FreshFarms","country":"Italy"}'

# Response: 409 Conflict
{
  "status": 409,
  "message": "FreshFarms name already exists. Duplicate provider's names are not allowed"
}
```

## 🧩 Diagrams and Technical Decisions

### MVC Architecture
```
┌─────────────────────────────────────────────────────┐
│                   Client (HTTP)                     │
└──────────────────────┬──────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────┐
│                 CONTROLLER LAYER                    │
│  - ProviderController                               │
│  - FruitController                                  │
│  - Handles HTTP requests/responses                  │
│  - Input validation (@Valid)                        │
└──────────────────────┬──────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────┐
│                  SERVICE LAYER                      │
│  - ProviderServiceImpl                              │
│  - FruitServiceImpl                                 │
│  - Business logic                                   │
│  - DTO ↔ Entity mapping (Mapper classes)           │
└──────────────────────┬──────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────┐
│                REPOSITORY LAYER                     │
│  - ProviderRepository (JpaRepository)               │
│  - FruitRepository (JpaRepository)                  │
│  - Derived Query Methods                            │
└──────────────────────┬──────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────┐
│                 DATABASE (MySQL)                    │
│  - Table: providers                                 │
│  - Table: fruits (FK: provider_id)                  │
└─────────────────────────────────────────────────────┘
```

### Database Schema
```
┌──────────────────────────────────────┐
│             PROVIDERS                │
├──────────────────────────────────────┤
│ id (BIGINT) [PK, AUTO_INCREMENT]     │
│ name (VARCHAR(255)) [UNIQUE]         │
│ country (VARCHAR(255))               │
└──────────────────────────────────────┘
           │
           │ 1
           │
           │ N
┌──────────────────────────────────────┐
│               FRUITS                 │
├──────────────────────────────────────┤
│ id (BIGINT) [PK, AUTO_INCREMENT]     │
│ name (VARCHAR(255))                  │
│ weight_in_kilos (INTEGER)            │
│ provider_id (BIGINT) [FK]            │
└──────────────────────────────────────┘
```

### Request/Response Flow — POST /fruits
```
POST /fruits
{"name":"Apple","weightInKilos":5,"providerId":1}
         │
         ▼
┌────────────────────────┐
│  1. FruitController    │
│  @PostMapping          │
│  @Valid input          │
└───────────┬────────────┘
            │ Bean Validation
            ▼
     ✅ Valid? ──No──> 400 Bad Request
            │
           Yes
            │
            ▼
┌────────────────────────┐
│  2. FruitServiceImpl   │
│  createFruit(dto)      │
└───────────┬────────────┘
            │
            ▼
┌────────────────────────┐
│  3. ProviderService    │
│  getProviderEntityById │
│  → 404 if not found    │
└───────────┬────────────┘
            │
            ▼
┌────────────────────────┐
│  4. FruitMapper        │
│  DTO + Provider→ Entity│
└───────────┬────────────┘
            │
            ▼
┌────────────────────────┐
│  5. FruitRepository    │
│  save(entity)          │
└───────────┬────────────┘
            │
            ▼
┌────────────────────────┐
│  6. MySQL Database     │
│  INSERT INTO fruits    │
└───────────┬────────────┘
            │
            ▼
┌────────────────────────┐
│  7. FruitMapper        │
│  Entity → ResponseDTO  │
└───────────┬────────────┘
            │
            ▼
  {"id":1,"name":"Apple","weightInKilos":5,"providerId":1}
  201 Created
```

### Technical Decisions

**1. Separate CreateFruitDTO and UpdateFruitDTO**
- `CreateFruitDTO` includes `providerId` → required on creation
- `UpdateFruitDTO` excludes `providerId` → provider cannot be reassigned
- Enforces business rule at the DTO level

**2. Service Collaboration over Repository Injection**
- `ProviderServiceImpl` depends on `FruitService`, not `FruitRepository`
- Respects encapsulation between domains
- `FruitRepository` is an implementation detail of `FruitService`

**3. Circular Dependency Resolution**
- `FruitService` → `ProviderService` (for provider validation on create)
- `ProviderService` → `FruitService` (for fruit check on delete)
- Resolved with `@Lazy` on `FruitService` injection in `ProviderServiceImpl`

**4. getProviderEntityById() in ProviderService**
- Internal method returning `Provider` entity (not DTO)
- Used by `FruitServiceImpl` to build `Fruit` entity with full Provider
- Avoids passing DTOs between service layers

**5. GlobalExceptionHandler (@ControllerAdvice)**
- Centralized exception management
- Handles: 400 (validation), 404 (not found), 409 (duplicate), 400 (resource in use)
- Consistent `ErrorResponseDTO` format across all endpoints

**6. Multi-Stage Docker Build**
- Stage 1 (build): Maven + JDK 21 → compile JAR
- Stage 2 (runtime): JRE 21 → execute JAR
- Result: smaller final image

**7. TDD Approach**
- Tests written before implementation (RED → GREEN)
- Unit tests: MockMvc (@WebMvcTest), Mockito (@ExtendWith)
- Integration tests: @SpringBootTest with real H2 database
- All happy and unhappy paths covered

## 📁 Project Structure
```
src/
├── main/
│   ├── java/.../fruit/
│   │   ├── fruit/
│   │   │   ├── controllers/
│   │   │   │   └── FruitController.java
│   │   │   ├── services/
│   │   │   │   ├── FruitService.java
│   │   │   │   └── FruitServiceImpl.java
│   │   │   ├── repository/
│   │   │   │   └── FruitRepository.java
│   │   │   ├── model/
│   │   │   │   └── Fruit.java
│   │   │   ├── dtos/
│   │   │   │   ├── CreateFruitDTO.java
│   │   │   │   ├── UpdateFruitDTO.java
│   │   │   │   └── ResponseFruitDTO.java
│   │   │   └── mappers/
│   │   │       └── FruitMapper.java
│   │   ├── provider/
│   │   │   ├── controllers/
│   │   │   │   └── ProviderController.java
│   │   │   ├── services/
│   │   │   │   ├── ProviderService.java
│   │   │   │   └── ProviderServiceImpl.java
│   │   │   ├── repository/
│   │   │   │   └── ProviderRepository.java
│   │   │   ├── model/
│   │   │   │   └── Provider.java
│   │   │   ├── dtos/
│   │   │   │   ├── RequestProviderDTO.java
│   │   │   │   └── ResponseProviderDTO.java
│   │   │   └── mappers/
│   │   │       └── ProviderMapper.java
│   │   └── exceptions/
│   │       ├── GlobalExceptionHandler.java
│   │       ├── ResourceNotFoundException.java
│   │       ├── DuplicateResourceException.java
│   │       ├── ResourceInUseException.java
│   │       └── ErrorResponseDTO.java
│   └── resources/
│       └── application.properties
└── test/
    ├── java/.../fruit/
    │   ├── fruit/
    │   │   ├── FruitControllerTest.java
    │   │   ├── FruitServiceImplTest.java
    │   │   └── FruitIntegrationTest.java
    │   └── provider/
    │       ├── ProviderControllerTest.java
    │       ├── ProviderServiceImplTest.java
    │       └── ProviderIntegrationTest.java
    └── resources/
        └── application.properties
```

---

**Author**: Federico Praticò  
**Course**: IT Academy - Spring Framework Specialization  
**Exercise**: S4.02 N02 - Fruit Provider API with MySQL