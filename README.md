# Orders Management Practice Platform

Proyecto de práctica basado en Spring Boot 3.3 / Java 21 que demuestra una arquitectura hexagonal orientada a dominio para la gestión de pedidos. Incluye un API REST, mensajería con Kafka, persistencia en PostgreSQL, observabilidad (Prometheus + OpenTelemetry), seguridad OAuth2, cache con Redis, orquestación en Docker y pipeline CI/CD.

## Módulos
- `order-service`: Microservicio de gestión de pedidos empaquetado por feature.
- `api-gateway`: Spring Cloud Gateway con descubrimiento de servicios y Token Relay.
- `eureka-server`: Servidor de descubrimiento para registrar los microservicios.

## Arquitectura
- **Domain**: Entidades, objetos de valor, servicios y eventos de dominio.
- **Application**: Casos de uso orquestados, DTOs y lógica transaccional, con caché Redis.
- **Infrastructure**: Adaptadores (JPA, Kafka, Redis, seguridad, observabilidad) y configuración.
- **Entrypoints**: REST controllers, manejadores de eventos y mappers.

Los contratos se definen siguiendo API First mediante `src/main/resources/openapi/orders-api.yaml` y se generan stubs con `openapi-generator` durante el build.

## Requisitos
- Java 21
- Maven 3.9+
- Docker / Docker Compose (para levantar dependencias y ejecutar el stack completo)

## Cómo ejecutar localmente
1. Instala dependencias con Docker Compose:
   ```bash
   docker compose up -d postgres redis kafka zookeeper
   ```
2. Ejecuta el servicio (perfil `local` deshabilita Eureka):
   ```bash
   cd order-service
   mvn spring-boot:run -Dspring-boot.run.profiles=local
   ```
3. Swagger UI disponible en `http://localhost:8081/swagger-ui` y API en `http://localhost:8081/api/v1/orders`.

## Stack completo con observabilidad
```bash
docker compose up -d
```
Incluye:
- PostgreSQL, Redis, Kafka/Zookeeper
- Eureka (`http://localhost:8761`)
- API Gateway (`http://localhost:8080`)
- Order Service (`http://localhost:8081`)
- Prometheus (`http://localhost:9090`) y Grafana (`http://localhost:3000`, admin/admin)
- OpenTelemetry Collector (envía métricas a Prometheus)
- SonarQube (`http://localhost:9000`)

> **Nota**: Debes aportar un proveedor OAuth2/JWT (ej. Keycloak) para emitir tokens con roles `ADMIN` o `USER`. Configura variables `SECURITY_*` según tu identidad.

## Eventos Kafka
- Tópicos de salida: `orders.created`, `orders.cancelled`.
- Tópico de entrada simulado: `payments.status`. Publica mensajes JSON de ejemplo:
  ```json
  {"paymentId":"pay-1","orderId":"<uuid>","status":"COMPLETED"}
  ```

## Pruebas
- Unitarias: dominio y aplicación (`mvn test`).
- Integración: MockMvc + Testcontainers (PostgreSQL y Kafka).
- Contrato: se valida contra el OpenAPI generado.

Para ejecutar todas las pruebas y generar cobertura:
```bash
mvn clean verify
```
Los reportes Jacoco se publican en `target/site/jacoco`.

## Calidad y CI/CD
- `sonar-project.properties` preparado para SonarQube.
- Workflow GitHub Actions (`.github/workflows/ci.yml`) ejecuta `mvn verify`, análisis Sonar y construye/push imágenes Docker a GHCR.

## Dockerfiles
Cada microservicio tiene un Dockerfile multistage (`*/Dockerfile`) que construye el módulo de manera aislada, pensados para usar el contexto raíz del repositorio.

## Observabilidad
- Micrometer expone métricas Prometheus en `/actuator/prometheus`.
- Logging JSON mediante Logback.
- OpenTelemetry exporta trazas hacia el Collector (`otel-collector`).
- Actuators disponibles: `/actuator/health`, `/actuator/info`.

## ADRs
Las decisiones relevantes se documentan en `docs/adr`. Consulta `0001-hexagonal-architecture.md` para entender el enfoque principal.

## Próximos pasos sugeridos
- Integrar Keycloak/Identity Provider y provisionar clientes/roles.
- Añadir pipelines de despliegue (ArgoCD, Helm) para entornos Kubernetes.
- Crear microservicio de pagos real que alimente el tópico `payments.status`.
