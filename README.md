# HabitaGest · Portal web del Conjunto Residencial Torres del Mirador

Sistema web para administrar un conjunto residencial (3 torres y 120 apartamentos): cuotas y mora, reservas de zonas comunes, PQR, portería y mantenimiento, con **11 roles** y una arquitectura de **microservicios**. Proyecto del curso Desarrollo de Aplicaciones Empresariales, desarrollado con **Scrum aplicado a SDD** (desarrollo dirigido por especificaciones).

![Java](https://img.shields.io/badge/Java-17-orange) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen) ![MongoDB](https://img.shields.io/badge/MongoDB-Atlas-green) ![Docker](https://img.shields.io/badge/Docker-ready-blue) ![Render](https://img.shields.io/badge/Deploy-Render-purple)

**Demo en línea:** https://torres-mirador-web.onrender.com (el plan gratuito de Render duerme los servicios; la primera carga puede tardar un minuto).

## Capturas

| Inicio por roles | Estado de cuenta | Reservas |
|---|---|---|
| ![Inicio](docs/img/01-inicio.png) | ![Estado de cuenta](docs/img/02-estado-cuenta.png) | ![Reservas](docs/img/03-reservas.png) |

| Cuotas y mora | PQR | Mantenimiento |
|---|---|---|
| ![Cuotas y mora](docs/img/04-cuotas-mora.png) | ![PQR](docs/img/05-pqr.png) | ![Mantenimiento](docs/img/06-mantenimiento.png) |

## Qué hace

- **Cuotas y mora:** presupuesto mensual repartido por coeficiente, pagos y mora del 2 % mensual.
- **Reservas:** zonas comunes sin cruces de horario, máximo 2 al mes y 4 horas cada una.
- **PQR:** peticiones, quejas y reclamos con estados en orden (Radicada, En revisión, En gestión, Resuelta, Cerrada).
- **Portería:** visitantes autorizados, paquetes y novedades de seguridad.
- **Mantenimiento:** órdenes con aprobación del Consejo si superan $2.000.000.
- **Comunicados, resumen de cartera y observaciones** del revisor fiscal.

## Roles

| Rol | Qué hace |
|---|---|
| Administrador del sistema | Crea usuarios, les asigna rol y apartamento, y los activa o desactiva |
| Administrador del conjunto | Torres, apartamentos, zonas, comunicados, estados de cuenta, PQR y observaciones |
| Consejo de administración | Resumen financiero y aprobación de órdenes sobre el tope |
| Propietario | Estado de cuenta, reservas, visitas, PQR y comunicados de su apartamento |
| Residente | Reservas, PQR, autorización de visitantes y paquetes |
| Portero | Ingreso y salida de visitantes y entrega de paquetes |
| Vigilante | Novedades de seguridad |
| Contador | Presupuesto, cuotas, pagos y mora |
| Revisor fiscal | Consulta en solo lectura y observaciones |
| Encargado de mantenimiento | Órdenes de mantenimiento y materiales |
| Proveedor | Órdenes que le asignaron |

## Arquitectura

```mermaid
flowchart LR
    U[Navegador] --> W[web :8080]
    W --> G[api-gateway :8090]
    G --> C[ms-copropiedad :8081]
    G --> F[ms-finanzas :8082]
    G --> R[ms-reservas :8083]
    G --> P[ms-pqr :8084]
    G --> O[ms-porteria :8085]
    G --> M[ms-mantenimiento :8086]
    C & F & R & P & O & M & W --> D[(MongoDB Atlas)]
```

Cada módulo tiene su propia base de datos. La web inicia sesión con Spring Security (contraseñas con BCrypt) y habla con los servicios por el gateway.

| Módulo | Puerto | Base de datos |
|---|---|---|
| ms-copropiedad | 8081 | copropiedad_db |
| ms-finanzas | 8082 | finanzas_db |
| ms-reservas | 8083 | reservas_db |
| ms-pqr | 8084 | pqr_db |
| ms-porteria | 8085 | porteria_db |
| ms-mantenimiento | 8086 | mantenimiento_db |
| web | 8080 | web_db |
| api-gateway | 8090 | — |

## API REST

Los 6 servicios de negocio exponen una API REST en JSON, documentada con OpenAPI (Swagger). El api-gateway las publica bajo `/api/<servicio>/...`, que es la única puerta que usa la web.

| Servicio | Ruta en el gateway | Ejemplos |
|---|---|---|
| ms-copropiedad | `/api/copropiedad/**` | `GET /torres`, `POST /apartamentos`, `POST /propietarios` |
| ms-finanzas | `/api/finanzas/**` | `POST /presupuestos`, `POST /cuotas/generaciones`, `POST /pagos`, `POST /mora/aplicaciones`, `GET /estado-de-cuenta/{apartamentoId}` |
| ms-reservas | `/api/reservas/**` | `GET /zonas`, `POST /reservas`, `POST /reservas/{id}/cancelaciones` |
| ms-pqr | `/api/pqr/**` | radicar y avanzar PQR, comunicados |
| ms-porteria | `/api/porteria/**` | visitantes, paquetes y novedades |
| ms-mantenimiento | `/api/mantenimiento/**` | órdenes de mantenimiento y materiales |

- **Documentación interactiva:** `http://localhost:<puerto>/swagger-ui.html` en cada servicio.
- **Contratos:** `specs/001-habitagest/contracts/*.yaml`. Una prueba automática (`ContratoOpenApiTest`) comprueba que cada endpoint del código coincide con su contrato.
- **Errores:** respuestas JSON con el campo `mensaje` y los códigos 400, 403 o 404 según el caso.

## Tecnología

Java 17 · Spring Boot 3 · Spring Data MongoDB · Spring Security · Thymeleaf y Bootstrap · OpenAPI/Swagger · Maven · Docker · Render · MongoDB Atlas.

## Cómo se hizo: Scrum + SDD

Primero se escribió la especificación (45 requisitos EARS, 47 criterios de aceptación y 12 reglas de negocio), después el plan técnico con 6 contratos OpenAPI y las tareas, y por último el código y las pruebas. Cada requisito se traza hasta su criterio, su tarea y su prueba. Todo cambio entra por pull request con revisión cruzada.

| Sprint | Fechas | Entrega |
|---|---|---|
| 0 | 26 oct – 3 nov | Preparación: 34 historias y Product Backlog de 99 puntos |
| 1 | 3 – 9 nov | Especificación, 8 módulos base e inicio de sesión por rol |
| 2 | 10 – 17 nov | Copropiedad, cuotas, pagos y mora, reservas |
| 3 | 17 – 23 nov | PQR, comunicados, portería y mantenimiento |
| 4 | 24 – 30 nov | Resumen, observaciones, despliegue en Render, calidad |

## Equipo

| Rol en Scrum | Persona |
|---|---|
| Product Owner (docente) | Julian Barney Jaimes Rincón |
| Scrum Master y Developer | Felix José Navarro Ortiz |
| Developer | Angel Daniel Moreno Lazcano |
| Developer | Estiven Alexander Rodríguez Pérez |

## Requisitos

- Java 17 y Maven (o Spring Tools for Eclipse con soporte de Maven).
- Un clúster de MongoDB Atlas con acceso desde tu IP.

## Variables de entorno

Nunca se guardan en el repositorio.

| Variable | Dónde | Para qué |
|---|---|---|
| `MONGODB_URI` | Los 7 módulos con base de datos | Cadena de conexión a Atlas. Sin ella, el módulo no arranca y lo informa. |
| `ADMIN_PASSWORD` | web | Contraseña del administrador del sistema que se crea si la base está vacía. |
| `APP_DEMO` y `DEMO_PASSWORD` | web | Con `APP_DEMO=true` crea un usuario de demostración por rol (`demo_<rol>`), con la contraseña de `DEMO_PASSWORD`. |
| `COPROPIEDAD_URL`, `FINANZAS_URL`, `RESERVAS_URL`, `PQR_URL`, `PORTERIA_URL`, `MANTENIMIENTO_URL` | api-gateway | Direcciones de los servicios (por defecto, localhost). |
| `COPROPIEDAD_URL` y `MANTENIMIENTO_URL` | ms-finanzas | Direcciones de ms-copropiedad (coeficientes) y de ms-mantenimiento (gastos del resumen). |
| `COPROPIEDAD_URL` y `FINANZAS_URL` | ms-reservas | Direcciones de ms-copropiedad y ms-finanzas. |
| `COPROPIEDAD_URL` | ms-porteria | Dirección de ms-copropiedad. |
| `GATEWAY_URL` | web | Dirección del api-gateway (por defecto, `http://localhost:8090`). |

## Cómo arrancar un módulo en local

1. Define `MONGODB_URI` en la configuración de ejecución del IDE (Run Configurations → Environment) o en tu terminal.
2. Desde la carpeta del módulo: `mvn verify` y luego `mvn spring-boot:run`.
3. Comprueba `http://localhost:<puerto>/actuator/health` (debe responder `UP`) y `http://localhost:<puerto>/swagger-ui.html`.
4. Para la web: define también `ADMIN_PASSWORD`; entra en `http://localhost:8080` con el usuario `admin`.

## Docker

Cada módulo tiene su `Dockerfile` de dos etapas: `docker build -t habitagest-<modulo> .` dentro de la carpeta del módulo.

## Despliegue en Render

El archivo `render.yaml` describe los 8 servicios. Los pasos, las variables y la verificación están en `docs/despliegue-render.md`; `verificar-despliegue.ps1` comprueba que los 8 respondan.

## Documentación del proyecto

- `constitution.md` y `AGENTS.md`: reglas del proyecto y de la IA.
- `specs/001-habitagest/`: spec, plan, tareas y contratos OpenAPI.
- `docs/`: acuerdos, trazabilidad, ADR, bitácora de IA y actas.
