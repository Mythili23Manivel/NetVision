# NetVision - Smart Network Device Management System

NetVision is an enterprise-style backend application built using Java 17 and Spring Boot 3.3.4. It provides RESTful APIs to register, manage, monitor, and search network devices within an enterprise network. The project follows a layered architecture (Controller → Service → Repository → Entity) and demonstrates backend development best practices such as DTO mapping, exception handling, validation, and API documentation using Swagger.

---

## Technical Stack
- **Language**: Java 17
- **Framework**: Spring Boot 3.3.4 (Spring MVC, Spring Data JPA)
- **Database**: MySQL (ORM: Hibernate)
- **API Documentation**: Springdoc OpenAPI / Swagger UI
- **Utilities & Boilerplate**: Lombok, JSR-380 Validation
- **Logging**: SLF4J + Logback

---

## Folder Structure
```
netvision
 ├── src
 │    ├── main
 │    │    ├── java
 │    │    │    └── com
 │    │    │         └── netvision
 │    │    │              └── sys
 │    │    │                   ├── NetvisionApplication.java
 │    │    │                   ├── config
 │    │    │                   │    └── SwaggerConfig.java
 │    │    │                   ├── constants
 │    │    │                   │    └── DeviceStatus.java
 │    │    │                   ├── controller
 │    │    │                   │    └── DeviceController.java
 │    │    │                   ├── dto
 │    │    │                   │    ├── DeviceRequestDto.java
 │    │    │                   │    └── DeviceResponseDto.java
 │    │    │                   ├── entity
 │    │    │                   │    └── Device.java
 │    │    │                   ├── exception
 │    │    │                   │    ├── BadRequestException.java
 │    │    │                   │    ├── DuplicateResourceException.java
 │    │    │                   │    ├── GlobalExceptionHandler.java
 │    │    │                   │    └── ResourceNotFoundException.java
 │    │    │                   ├── repository
 │    │    │                   │    └── DeviceRepository.java
 │    │    │                   ├── response
 │    │    │                   │    ├── ApiResponse.java
 │    │    │                   │    └── PagedResponse.java
 │    │    │                   ├── service
 │    │    │                   │    └── DeviceService.java
 │    │    │                   └── serviceImpl
 │    │    │                        └── DeviceServiceImpl.java
 │    │    └── resources
 │    │         └── application.properties
 ├── pom.xml
 └── NetVision_Postman_Collection.json
```

---

## Architectural Diagrams

### 1. Project Flow Diagram
```mermaid
graph TD
    Client[Client / Postman / Swagger]
    Controller[DeviceController]
    Service[DeviceServiceImpl]
    Repo[DeviceRepository]
    DB[(MySQL Database)]

    Client -->|JSON Request / HTTP| Controller
    Controller -->|Validates & Maps RequestDTO| Service
    Service -->|Business Logic & Mapping| Repo
    Repo -->|JPA/SQL queries| DB
    DB -->|Result Sets| Repo
    Repo -->|Entities| Service
    Service -->|Maps to ResponseDTO| Controller
    Controller -->|Wraps in ApiResponse JSON| Client
```

### 2. Entity Relationship (ER) Diagram
Since it is a monolithic system centered around network device details, the normalized schema design is optimized with proper indexing:

```mermaid
erDiagram
    devices {
        VARCHAR(36) device_id PK "UUID"
        VARCHAR(100) device_name "NOT NULL"
        VARCHAR(50) device_type "NOT NULL, Indexed"
        VARCHAR(100) manufacturer "NOT NULL"
        VARCHAR(100) model_number "NOT NULL"
        VARCHAR(30) firmware_version "NOT NULL"
        VARCHAR(17) mac_address "UNIQUE, NOT NULL"
        VARCHAR(45) ip_address "NOT NULL, Indexed"
        VARCHAR(20) status "NOT NULL, Indexed"
        VARCHAR(200) location "NOT NULL"
        TIMESTAMP installation_date "DEFAULT CURRENT_TIMESTAMP"
        TIMESTAMP last_updated "DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP"
    }
```

### 3. Sequence Diagram (Device Registration Flow)
```mermaid
sequenceDiagram
    autonumber
    actor Client as Client/Postman
    participant C as DeviceController
    participant S as DeviceServiceImpl
    participant R as DeviceRepository
    participant DB as MySQL DB

    Client->>C: POST /api/v1/devices (DeviceRequestDto JSON)
    activate C
    Note over C: Spring Validates DTO<br/>(MAC and IP Regex checks)
    C->>S: registerDevice(requestDto)
    activate S
    S->>R: existsByMacAddress(MAC)
    activate R
    R->>DB: SELECT COUNT FROM devices WHERE mac_address = ?
    DB-->>R: Result (0 or 1)
    deactivate R
    alt MAC Already Exists
        S-->>C: throw DuplicateResourceException
        C-->>Client: 409 Conflict (ApiResponse format)
    else MAC is Unique
        S->>R: save(Device Entity)
        activate R
        R->>DB: INSERT INTO devices (...)
        DB-->>R: Save Success (UUID generated)
        deactivate R
        S-->>C: DeviceResponseDto
        deactivate S
        C-->>Client: 201 Created (ApiResponse with Data)
        deactivate C
    end
```

---

## API Documentation

All REST APIs run on port `8080` by default. Swagger documentation is exposed interactively:
- **Swagger UI**: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- **API Docs (JSON)**: [http://localhost:8080/api-docs](http://localhost:8080/api-docs)

### Endpoints Overview

| HTTP Method | URI Pattern | Description | Request Parameters |
| :--- | :--- | :--- | :--- |
| **POST** | `/api/v1/devices` | Register a new device | Request Body (JSON) |
| **GET** | `/api/v1/devices/{id}` | Get device details by ID | Path Variable `{id}` |
| **GET** | `/api/v1/devices` | Get paginated list of all devices | Query: `page`, `size`, `sortBy`, `sortDir` |
| **PUT** | `/api/v1/devices/{id}` | Update existing device | Path Variable `{id}`, Request Body (JSON) |
| **DELETE** | `/api/v1/devices/{id}` | Delete device by ID | Path Variable `{id}` |
| **PATCH** | `/api/v1/devices/{id}/firmware` | Update device firmware version | Path Variable `{id}`, Query: `version` |
| **PATCH** | `/api/v1/devices/{id}/status` | Update device status | Path Variable `{id}`, Query: `status` |
| **GET** | `/api/v1/devices/search` | Search devices | Query: `type`, `value`, `page`, `size`, etc. |
| **GET** | `/api/v1/devices/dashboard` | Get dashboard statistics | None |

---
## Future Enhancements

- Spring Security + JWT Authentication
- Docker Containerization
- AWS Deployment
- Unit Testing using JUnit & Mockito
- CI/CD using GitHub Actions
- Monitoring using Spring Boot Actuator
- 
## Running the Project

### Prerequisites
1. **Java 17** installed and configured.
2. **MySQL Server** running. 
3. Create the database before running, or let JDBC automatically generate it:
   ```sql
   CREATE DATABASE IF NOT EXISTS netvision_db;
   ```
4. Configure MySQL username and password in [application.properties](file:///e:/netvision/src/main/resources/application.properties) if different from `root/root`.

### Execution
Run the following Maven command from the project root:
```powershell
.\mvnw.cmd spring-boot:run
```
Once the log output prints `Started NetvisionApplication in ... seconds`, open the Swagger URL in your browser to verify operations.
