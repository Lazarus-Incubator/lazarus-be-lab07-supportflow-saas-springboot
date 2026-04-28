# supportflow-saas-api

API REST en Spring Boot para la gestión de soporte B2B multi-customer de SupportFlow.

## Stack

- Java 21
- Spring Boot 3.5.x
- Spring Web
- Spring Data JPA
- Spring Security
- JWT simple
- Bean Validation
- PostgreSQL
- Flyway
- OpenAPI / Swagger UI
- Maven
- JUnit 5

## Requisitos

- JDK 21 o superior instalado
- Docker Desktop o Docker Engine
- Git

## Cómo levantar PostgreSQL con Docker

```powershell
docker compose up -d
```

La base se expone en `localhost:5432` con estas credenciales por defecto:

- database: `supportflow`
- username: `supportflow`
- password: `supportflow`

## Cómo ejecutar la aplicación

```powershell
.\mvnw.cmd spring-boot:run
```

Variables opcionales:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`
- `JWT_EXPIRATION_SECONDS`

## Migraciones Flyway

Las migraciones se ejecutan automáticamente al iniciar la aplicación.

- V1__create_schema.sql
- V2__seed_data.sql

Si necesitas forzar una ejecución limpia:

1. Detén la app.
2. Elimina el volumen de PostgreSQL o recrea la base.
3. Ejecuta otra vez `docker compose up -d`.
4. Inicia la aplicación con `.\mvnw.cmd spring-boot:run`.

## Swagger / OpenAPI

- Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- OpenAPI JSON: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

La API usa `Bearer Token` en el header `Authorization`.

## Usuarios semilla

- `admin@supportflow.com / password123` -> `ADMIN`
- `manager@supportflow.com / password123` -> `SUPPORT_MANAGER`
- `agent.ana@supportflow.com / password123` -> `SUPPORT_AGENT`
- `agent.luis@supportflow.com / password123` -> `SUPPORT_AGENT`
- `cliente.acme@acme.com / password123` -> `CUSTOMER_USER` de ACME
- `cliente.globex@globex.com / password123` -> `CUSTOMER_USER` de GLOBEX

## Datos semilla principales

- Customers: ACME Corp, GLOBEX Peru, INNOVA Retail
- Products: Billing Cloud, Inventory Hub, Legacy Reports
- Environments: 4 ambientes iniciales
- Tickets: estados `OPEN`, `TRIAGED`, `ASSIGNED`, `IN_PROGRESS`, `WAITING_CUSTOMER`, `RESOLVED` y `CLOSED`

## Flujo recomendado

1. Haz login como manager o admin.
2. Revisa tickets existentes desde Swagger o desde evidence/requests.http
3. Haz login como customer ACME y crea un ticket nuevo.
4. Haz triage del ticket como manager.
5. Asigna el ticket a un agente activo.
6. Inicia la atención como el agente asignado.
7. Registra comentarios públicos o internos según el caso.
8. Resuelve el ticket con comentario público.
9. Cierra el ticket como customer del mismo customer o como manager/admin.

## Comandos útiles

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
docker compose up -d
docker compose down
docker compose down -v
```

## Evidencia rápida

- Documento del laboratorio: LAB.md
