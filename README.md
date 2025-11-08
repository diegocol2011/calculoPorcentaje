# Proyecto Base Implementando Clean Architecture


# Arquitectura

![Clean Architecture](https://miro.medium.com/max/1400/1*ZdlHz8B0-qu9Y-QO3AXR_w.png)

# Challenge Backend - Spring Boot

Requisitos: Java 21, Gradle, Docker, Docker Compose

## Ejecutar localmente

1. Compilar: `./gradlew clean build -x test`
2. Levantar con Docker Compose: `docker-compose up --build`
3. API disponible en http://localhost:8080
4. Swagger UI en http://localhost:8080/swagger-ui.html
5. OpenAPI JSON en http://localhost:8080/v3/api-docs

## Endpoints principales

- POST /api/calculate
    - body: `{ "num1": 10, "num2": 5 }`
- GET /api/history?page=0&size=10

## Notas

- El porcentaje se obtiene de un mock `PercentageClient`.
- La caché guarda el porcentaje por 30 minutos.
- Historial se guarda asíncronamente en PostgreSQL.