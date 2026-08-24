# Migración de monolito legacy a microservicios event-driven

Un monolito con los defectos típicos de un sistema con años de parches encima, y su migración a dos microservicios Spring Boot que se comunican por eventos. El objetivo no es mostrar "otro CRUD con Spring": es documentar **las decisiones** que se toman al modernizar un sistema en producción.

Está inspirado en migraciones reales de procesos logísticos desde AS/400 (RPG/DB2) y servicios SOAP en C# hacia microservicios REST. El dominio —guías de remisión y sustento de entrega— es genérico y el código es completamente original.

---

## El problema

El monolito (`monolith/`) es una aplicación Spring Boot de una sola clase de servicio que mezcla transporte y entrega. Está mal escrito **a propósito**: cada defecto lleva un comentario `PROBLEMA N` en el código fuente.

| # | Defecto en el monolito | Cómo se resolvió |
|---|---|---|
| 1 | Contador `int` mutable en un singleton → colisiones bajo concurrencia | `GeneradorNumeroGuia` sin estado, basado en UUID |
| 2 | Tarifas como constantes compiladas | Configuración externa inyectada en el objeto de valor `Tarifa` |
| 3 | Método "Dios": valida, calcula, persiste y notifica | Responsabilidades separadas en dominio, caso de uso y adaptadores |
| 4, 7 | SQL concatenado → inyección SQL | JPA con consultas parametrizadas |
| 5, 16 | `Map<String,Object>` como contrato de entrada y salida | DTOs tipados con Bean Validation |
| 6 | Validación a medias | Reglas en el dominio + validación declarativa en el borde |
| 8 | Sin transacción explícita | `@Transactional` en el caso de uso |
| 9, 17 | Excepciones tragadas, siempre HTTP 200 | `ProblemDetail` (RFC 7807) con 404, 409 y 400 |
| 10 | Cierre manual de conexiones | Gestión delegada a Spring y HikariCP |
| 11 | Transporte y entrega en el mismo desplegable | Dos servicios independientes |
| 12 | `SELECT *` y lectura por índice de columna | Proyecciones explícitas |
| 13 | Estados como strings sueltos | `enum` con máquina de transiciones |
| 14 | Listado sin paginación | Paginación obligatoria, máximo 100 por página |
| 15 | Notificación síncrona dentro de la transacción | Evento publicado en Kafka |

## La solución

```
                    ┌──────────────────────┐
   POST /guias ───► │  transport-service   │ ──► PostgreSQL (transporte)
                    │       :8081          │
                    └──────────┬───────────┘
                               │ publica GuiaRegistrada
                               ▼
                    ┌──────────────────────┐
                    │ Kafka                │
                    │ transporte.guia.     │
                    │      registrada      │
                    └──────────┬───────────┘
                               │ consume
                               ▼
                    ┌──────────────────────┐
   POST /entregas ► │  delivery-service    │ ──► PostgreSQL (entrega)
                    │       :8082          │
                    └──────────────────────┘
```

**Por qué eventos y no una llamada REST entre servicios.** Si transporte llamara directamente a entrega, una caída de entrega tumbaría también el registro de guías —exactamente el acoplamiento que la migración quiere eliminar—. Con Kafka de por medio, transporte publica un hecho y sigue. Si entrega está caído, los eventos se acumulan en el topic y se procesan al volver.

**Por qué una base de datos por servicio.** Compartir esquema es compartir un punto de despliegue: una migración de tabla obliga a coordinar ambos equipos. Cada servicio es dueño de sus datos.

**Por qué no hay una librería compartida con el contrato del evento.** Un JAR común vuelve a acoplar los despliegues. Cada servicio declara el `record` que necesita leer y tolera campos desconocidos.

**Arquitectura hexagonal por dentro.** El paquete `domain` no tiene una sola anotación de Spring ni de JPA: es Java puro. Los casos de uso dependen de interfaces (`GuiaRepositorio`, `EventoPublicador`), no de implementaciones. Por eso los tests del dominio corren en milisegundos sin levantar nada.

---

## Cómo levantarlo

Requisitos: Docker y Docker Compose.

```bash
git clone https://github.com/JBJoseGC/legacy-to-microservices.git
cd legacy-to-microservices
docker compose up --build
```

Eso levanta PostgreSQL, Kafka y los dos microservicios. Espera a que los health checks pasen (unos 40 segundos la primera vez).

### Probar el flujo completo

Registra una guía en transporte:

```bash
curl -X POST http://localhost:8081/api/v1/guias \
  -H "Content-Type: application/json" \
  -d '{
        "cliente": "DISTRIBUIDORA NORTE SAC",
        "destino": "LIMA - SAN JUAN DE LURIGANCHO",
        "kilometros": 45.5,
        "observaciones": "Mercadería frágil"
      }'
```

Respuesta `201 Created`:

```json
{
  "numero": "GR-20260824-A3F81B92",
  "cliente": "DISTRIBUIDORA NORTE SAC",
  "destino": "LIMA - SAN JUAN DE LURIGANCHO",
  "kilometros": 45.50,
  "tarifa": 58.87,
  "estado": "REGISTRADA",
  "creadoEn": "2026-08-24T14:32:10.482Z"
}
```

Sin ninguna llamada adicional, `delivery-service` ya creó la entrega pendiente al consumir el evento:

```bash
curl http://localhost:8082/api/v1/entregas/GR-20260824-A3F81B92
```

Confirma la entrega:

```bash
curl -X POST http://localhost:8082/api/v1/entregas/GR-20260824-A3F81B92/confirmar \
  -H "Content-Type: application/json" \
  -d '{"receptor": "María Quispe", "documento": "40567819"}'
```

### Ver los errores bien manejados

Intentar entregar una guía que nunca salió a ruta devuelve `409 Conflict` con el detalle del problema, no un `200` con un `Map`:

```bash
curl -X PATCH http://localhost:8081/api/v1/guias/GR-20260824-A3F81B92/estado \
  -H "Content-Type: application/json" \
  -d '{"estado": "ENTREGADA"}'
```

```json
{
  "type": "https://api.jgc.com/errores/transicion-invalida",
  "title": "Transicion de estado invalida",
  "status": 409,
  "detail": "La guia GR-20260824-A3F81B92 no puede pasar de REGISTRADA a ENTREGADA",
  "numeroGuia": "GR-20260824-A3F81B92"
}
```

### Documentación de la API

- Transporte: http://localhost:8081/swagger-ui.html
- Entrega: http://localhost:8082/swagger-ui.html

### Comparar con el monolito

```bash
cd monolith
./mvnw spring-boot:run
```

Corre en el puerto 8080 contra la base `logistica`. Sirve para contrastar los endpoints lado a lado y ver la diferencia en los códigos de respuesta y en el manejo de errores.

---

## Tests

```bash
cd services/transport-service && ./mvnw test
cd ../delivery-service && ./mvnw test
```

Los tests del dominio (`TarifaTest`, `GuiaRemisionTest`, `PruebaEntregaTest`) no levantan Spring ni tocan la base de datos. Los de caso de uso (`GuiaServicioTest`, `EntregaServicioTest`) usan Mockito contra los puertos.

Vale la pena mirar `EntregaServicioTest.ignoraEventoDuplicado`: cubre la idempotencia del consumidor, que es el error más común al empezar con Kafka. El broker garantiza entrega *al menos una vez*, así que tras un rebalanceo el mismo evento puede llegar dos veces.

---

## Stack

| Capa | Tecnología |
|---|---|
| Lenguaje | Java 21 |
| Framework | Spring Boot 3.3 |
| Persistencia | Spring Data JPA + PostgreSQL 16 |
| Migraciones | Flyway |
| Mensajería | Apache Kafka (modo KRaft, sin Zookeeper) |
| Documentación | springdoc-openapi |
| Tests | JUnit 5, Mockito, AssertJ |
| Despliegue | Docker multi-etapa + Docker Compose |

---

## Qué queda fuera a propósito

Este repositorio demuestra decisiones de migración, no una plataforma lista para producción. Faltan deliberadamente:

- **Autenticación y autorización** — está cubierto en el proyecto `fullstack-crud`.
- **Patrón Outbox.** Hoy el evento se publica dentro de la transacción; si Kafka está caído justo en ese instante, se pierde. La solución correcta es escribir el evento en una tabla `outbox` en la misma transacción y publicarlo con un proceso aparte. Lo dejé señalado porque saber que existe el problema importa más que ocultarlo.
- **Trazabilidad distribuida** con OpenTelemetry.
- **Circuit breakers** con Resilience4j.

---

## Correrlo sin Docker (perfil `local`)

Si no tienes Docker, cada proyecto trae un perfil `local` que usa H2 en memoria.
No hace falta instalar Maven: el wrapper lo descarga solo.

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

El perfil por defecto sigue siendo **PostgreSQL**, que es el que refleja el
comportamiento real. H2 en modo compatibilidad no maneja igual los tipos
`NUMERIC`, los indices funcionales ni los `CHECK` constraints, asi que el
perfil local sirve para desarrollar rapido, no para sacar conclusiones.

Ver `EMPIEZA-AQUI.md` en la raiz del portafolio para el detalle.

En este proyecto el perfil `local` ademas sustituye Kafka por una llamada HTTP
directa entre servicios (`HttpEventoPublicador`). Es el **mismo puerto**
`EventoPublicador` con otro adaptador: el caso de uso no cambia una linea.

Conviene ser explicito: HTTP no es equivalente a Kafka. Con HTTP, si
delivery-service esta caido el registro de la guia falla; con eventos el
mensaje espera en el topic. Por eso el modo por defecto sigue siendo Kafka.

---

## Autor

**José Everardo García Camarena** — Analista Programador Full Stack
[LinkedIn](https://www.linkedin.com/in/) · [GitHub](https://github.com/JBJoseGC)
