# microservice-transfer

Microservicio reactivo en Java para gestión de transferencias, construido con arquitectura hexagonal, PostgreSQL, Flyway y Docker.

## Stack

- Java 17
- Spring Boot WebFlux + R2DBC
- PostgreSQL
- Flyway
- JUnit 5 + Mockito + Testcontainers

## Requisitos

- Docker y Docker Compose
- Java 17 (si quieres ejecutar local sin Docker)
- Maven 3.9+ (si quieres ejecutar local sin Docker)

## Ejecutar con Docker

```bash
docker compose up --build
```

Servicio disponible en `http://localhost:8080`.

## Ejecutar pruebas

```bash
mvn test
```

## API

### Crear transferencia

`POST /transferencias`

```json
{
  "origen": "CuentaA",
  "destino": "CuentaB",
  "monto": 100.00,
  "moneda": "USD"
}
```

### Aceptar transferencia

`PATCH /transferencias/{id}/aceptar`

### Rechazar transferencia

`PATCH /transferencias/{id}/rechazar`

```json
{
  "motivoRechazo": "Fondos insuficientes"
}
```

### Modificar transferencia

`PUT /transferencias/{id}`

```json
{
  "origen": "CuentaX",
  "destino": "CuentaY",
  "monto": 200.00,
  "moneda": "EUR"
}
```

Si la transferencia está en estado `RECHAZADA`, la modificación devuelve `409 CONFLICT`.
