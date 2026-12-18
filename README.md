# Reto tecnico IDM - Backend Java Developer

Microservicio reactivo con Spring WebFlux, R2DBC + H2 y cache reactiva en Redis.

## Stack

- Java 21
- Spring Boot 3.4.x
- Spring WebFlux
- Spring Data R2DBC + H2
- Spring Data Redis Reactive
- MapStruct
- JUnit 5, Mockito, WebTestClient
- JaCoCo
- Docker + Docker Compose

## Ejecutar con Docker Compose

```bash
docker compose up --build app redis
```

La API queda disponible en `http://localhost:8080`.

## Ejecutar local (sin Docker)

1. Levantar Redis con Docker:

```bash
docker compose up -d redis
```

2. Exportar variable única de Redis:

```bash
export REDIS_URL=redis://localhost:6379
```

3. Ejecutar:

```bash
./gradlew bootRun
```

Alternativa (Redis nativo local): definir `REDIS_URL=redis://localhost:6379` y ejecutar la app.

## Endpoints CRUD

- `POST /api/v1/alumnos`
- `GET /api/v1/alumnos`
- `GET /api/v1/alumnos/{id}`
- `PUT /api/v1/alumnos/{id}`
- `DELETE /api/v1/alumnos/{id}`

Filtro opcional en listado:

- `GET /api/v1/alumnos?estado=ACTIVO`
- `GET /api/v1/alumnos?estado=INACTIVO`

## Ejemplos cURL

Crear alumno:

```bash
curl -X POST http://localhost:8080/api/v1/alumnos \
  -H "Content-Type: application/json" \
  -d '{
    "nombre":"Juan",
    "apellido":"Perez",
    "estado":"ACTIVO",
    "edad":20
  }'
```

Listar alumnos:

```bash
curl http://localhost:8080/api/v1/alumnos
```

Consultar por id:

```bash
curl http://localhost:8080/api/v1/alumnos/{id}
```

Actualizar:

```bash
curl -X PUT http://localhost:8080/api/v1/alumnos/{id} \
  -H "Content-Type: application/json" \
  -d '{
    "nombre":"Juan",
    "apellido":"Perez",
    "estado":"INACTIVO",
    "edad":21
  }'
```

Eliminar:

```bash
curl -X DELETE http://localhost:8080/api/v1/alumnos/{id}
```

## Pruebas y cobertura

Ejecutar pruebas:

```bash
./gradlew test
```

Generar reporte de cobertura:

```bash
./gradlew jacocoTestReport
```

Reporte HTML:

`build/reports/jacoco/test/html/index.html`
