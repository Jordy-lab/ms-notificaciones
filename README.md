# ms-notificaciones

Alertas de actividades próximas o vencidas y de stock bajo (PROXIMIDAD, VENCIMIENTO, STOCK_BAJO).

**Responsable:** Jordy Padilla

| | |
|---|---|
| Puerto | `8089` |
| Base de datos | `db_notificaciones` (MariaDB, una BD por servicio) |
| Stack | Java 17 · Spring Boot 3 · JPA/Hibernate · Patrón CSR + DTO |

## Endpoints principales

- `/api/notificaciones`

Documentación Swagger: `http://localhost:8089/swagger-ui.html`

## Ejecución local

```bash
# Requiere Laragon (MariaDB) corriendo y ms-discovery levantado
mvn spring-boot:run
```

También puede levantarse todo el sistema con `docker compose up` desde la raíz del proyecto.

## Pruebas unitarias

```bash
mvn test    # o desde IntelliJ (Given-When-Then, Mockito + AssertJ, Jacoco)
```
