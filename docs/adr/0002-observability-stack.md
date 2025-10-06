# 2. Integrar Prometheus + OpenTelemetry para observabilidad

## Estado
Aceptada

## Contexto

Se requieren métricas, logs estructurados y trazas distribuidas para estudiar el comportamiento del sistema. La solución debe ser reproducible con Docker y compatible con Spring Boot 3.

## Decisión

- Usar Micrometer y el starter Actuator para exponer métricas y healthchecks.
- Exportar métricas a Prometheus mediante el endpoint `/actuator/prometheus` y configurar Prometheus/Grafana en `docker-compose.yml`.
- Emplear `micrometer-tracing-bridge-otel` y un OpenTelemetry Collector (configurado en `docker/otel/collector-config.yml`) para gestionar trazas.
- Estandarizar el logging en JSON con Logback y el encoder logstash.

## Consecuencias

- Se obtiene un pipeline completo de observabilidad listo para laboratorio.
- Los servicios deben configurar el endpoint OTLP vía `OTEL_EXPORTER_OTLP_ENDPOINT`.
- El mantenimiento de Prometheus/Grafana y del Collector aumenta la complejidad de la infraestructura local.
