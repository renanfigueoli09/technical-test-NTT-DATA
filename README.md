# Bank API - Project Summary

## Overview

**Bank API** é uma solução bancária completa desenvolvida em **Spring Boot 3.x com Java 17**, seguindo os princípios **SOLID** e as melhores práticas de desenvolvimento moderno.


## Technology Stack

### Backend
- Java 17
- Spring Boot 3.x
- Spring Data MongoDB
- Spring Cloud OpenFeign
- Spring Kafka

### Data & Messaging
- MongoDB 7.0 (NoSQL)
- Apache Kafka 7.5.0 (Event Streaming)
- Zookeeper

### Testing & Documentation
- Swagger/OpenAPI 3.0
- JUnit 5
- Mockito
- WireMock

### DevOps
- Docker & Docker Compose
- GitHub Actions (CI/CD)
- Maven 3.8+


### Start services Local
```bash
docker-compose -f docker-compose.dev.yml up 
```

# Access API
Swagger: http://localhost:8080/swagger-ui.html
Health: http://localhost:8080/actuator/health

# 5. Run tests
```bash
mvn test
```

### Production Environment
```bash
docker-compose up
```

