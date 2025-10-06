# 1. Elegir arquitectura hexagonal para el Order Service

## Estado
Aceptada

## Contexto

El servicio de gestión de pedidos debe servir como un proyecto de práctica que ilustre principios de DDD, separación de preocupaciones y facilidad de pruebas. Se requiere soportar múltiples adaptadores (REST, Kafka, JPA) y mantener independencia del dominio.

## Decisión

Adoptamos arquitectura hexagonal con capas diferenciadas (`domain`, `application`, `infrastructure`, `entrypoints`). Los puertos definen contratos para persistencia, mensajería y manejo de eventos externos. Las implementaciones concretas de JPA, Kafka y Redis viven en la infraestructura.

## Consecuencias

- El dominio permanece libre de frameworks, facilitando pruebas unitarias puras.
- Cambiar una tecnología (por ejemplo, pasar de Kafka a otro bus) sólo afecta a adaptadores.
- Existe overhead inicial al definir más interfaces y clases de mapeo, pero se compensa con claridad.
