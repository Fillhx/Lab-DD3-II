# Sistema de Gestión de Taller Automotriz

Laboratorio #2 — **Desarrollo de Software III**

**Integrantes:**
- Gustavo Restrepo
- Santiago Velásquez

Aplicación Spring Boot para gestionar los clientes de un taller automotriz, sus vehículos, los servicios realizados a cada vehículo y los repuestos usados en cada servicio. Expone una API REST y una interfaz web con Thymeleaf + Bootstrap 5.

## Tecnologías

- Java 21
- Spring Boot 3.5 (Maven)
- Spring Web, Spring Data JPA, Thymeleaf, Validation
- H2 Database (en memoria) con consola web
- Bootstrap 5 (CDN)

## Cómo ejecutar

Requisito: JDK 21 (con `JAVA_HOME` apuntando a él). No hace falta tener Maven instalado: el proyecto trae el Maven Wrapper (`mvnw`).

```bash
# Linux / macOS
./mvnw clean compile
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

La aplicación queda en **http://localhost:8080**.

Al arrancar, Hibernate crea las tablas (`ddl-auto=create-drop`) y luego se carga `src/main/resources/data.sql` con datos de prueba. Como la base de datos es en memoria, los datos se reinician cada vez que se levanta la aplicación.

### Consola H2

- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:tallerdb`
- Usuario: `sa`
- Contraseña: *(vacía)*

## Modelo de datos

```
┌──────────────┐ 1      * ┌──────────────┐ 1      * ┌──────────────┐ 1      * ┌──────────────┐
│   Cliente    │──────────│   Vehiculo   │──────────│   Servicio   │──────────│   Repuesto   │
├──────────────┤          ├──────────────┤          ├──────────────┤          ├──────────────┤
│ id (PK)      │          │ id (PK)      │          │ id (PK)      │          │ id (PK)      │
│ nombre       │          │ placa        │          │ fecha        │          │ nombre       │
│ telefono     │          │ marca        │          │ descripcion  │          │ precio       │
│ correo       │          │ modelo       │          │ costo        │          │ servicio_id  │
│ direccion    │          │ tipo         │          │ vehiculo_id  │          │   (FK)       │
│              │          │ cliente_id   │          │   (FK)       │          │              │
│              │          │   (FK)       │          │              │          │              │
└──────────────┘          └──────────────┘          └──────────────┘          └──────────────┘
```

- **Cliente → Vehículo (1:N):** un cliente puede tener muchos vehículos; cada vehículo pertenece a un cliente (`vehiculo.cliente_id`).
- **Vehículo → Servicio (1:N):** a un vehículo se le hacen muchos servicios; cada servicio es de un vehículo (`servicio.vehiculo_id`).
- **Servicio → Repuesto (1:N):** en un servicio se usan muchos repuestos; cada repuesto pertenece a un servicio (`repuesto.servicio_id`).

Detalles de implementación:

- Los lados `@ManyToOne` usan `fetch = FetchType.LAZY` y `@JoinColumn` con el nombre de la llave foránea.
- Los lados `@OneToMany` usan `mappedBy`, `cascade = CascadeType.ALL` y `orphanRemoval = true`: al eliminar un cliente se eliminan en cascada sus vehículos, servicios y repuestos.
- Las colecciones `@OneToMany` llevan `@JsonIgnore` para evitar la recursión infinita al serializar a JSON (Cliente → Vehículos → Cliente → …, que terminaría en `StackOverflowError`).
- Las entidades llevan `@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})` para que Jackson pueda serializar los proxies LAZY de Hibernate.
- `costo` y `precio` son `Double` porque así lo pide el enunciado; en un sistema real se usaría `BigDecimal` para dinero.

## Estructura del proyecto

```
src/main/java/com/taller
├── TallerApplication.java
├── entity/            Cliente, Vehiculo, Servicio, Repuesto
├── repository/        un JpaRepository por entidad
├── service/           un @Service por entidad (listarTodos, buscarPorId, guardar, eliminar)
├── controller/        controladores REST (@RestController)
└── controller/web/    controladores MVC de Thymeleaf (@Controller)

src/main/resources
├── application.properties
├── data.sql
├── static/css/estilos.css
└── templates/
    ├── fragments/layout.html   (head, menu, alertas, scripts)
    ├── index.html
    ├── clientes/   lista.html, formulario.html
    ├── vehiculos/  lista.html, formulario.html
    ├── servicios/  lista.html, formulario.html
    └── repuestos/  lista.html, formulario.html
```

## Endpoints REST

| Método | Ruta | Descripción | Respuesta |
|--------|------|-------------|-----------|
| GET | `/api/clientes` | Lista todos los clientes | 200 |
| GET | `/api/clientes/{id}` | Obtiene un cliente por id | 200 / 404 |
| POST | `/api/clientes` | Crea un cliente | 201 / 400 |
| PUT | `/api/clientes/{id}` | Actualiza un cliente | 200 / 404 / 400 |
| DELETE | `/api/clientes/{id}` | Elimina un cliente (y en cascada sus vehículos) | 204 / 404 |
| GET | `/api/vehiculos` | Lista todos los vehículos (incluye el cliente) | 200 |
| GET | `/api/vehiculos/{id}` | Obtiene un vehículo por id | 200 / 404 |
| POST | `/api/vehiculos` | Crea un vehículo | 201 / 400 |
| PUT | `/api/vehiculos/{id}` | Actualiza un vehículo | 200 / 404 / 400 |
| DELETE | `/api/vehiculos/{id}` | Elimina un vehículo (y en cascada sus servicios) | 204 / 404 |
| GET | `/api/servicios` | Lista todos los servicios (incluye el vehículo) | 200 |
| GET | `/api/servicios/{id}` | Obtiene un servicio por id | 200 / 404 |
| POST | `/api/servicios` | Crea un servicio | 201 / 400 |
| PUT | `/api/servicios/{id}` | Actualiza un servicio | 200 / 404 / 400 |
| DELETE | `/api/servicios/{id}` | Elimina un servicio (y en cascada sus repuestos) | 204 / 404 |
| GET | `/api/repuestos` | Lista todos los repuestos (incluye el servicio) | 200 |
| GET | `/api/repuestos/{id}` | Obtiene un repuesto por id | 200 / 404 |
| POST | `/api/repuestos` | Crea un repuesto | 201 / 400 |
| PUT | `/api/repuestos/{id}` | Actualiza un repuesto | 200 / 404 / 400 |
| DELETE | `/api/repuestos/{id}` | Elimina un repuesto | 204 / 404 |

Para las relaciones, el JSON indica solo el id del padre:

```bash
curl -X POST http://localhost:8080/api/vehiculos \
  -H "Content-Type: application/json" \
  -d '{"placa":"QWE-555","marca":"Kia","modelo":"Picanto 2023","tipo":"Automóvil","cliente":{"id":2}}'

curl -X POST http://localhost:8080/api/servicios \
  -H "Content-Type: application/json" \
  -d '{"fecha":"2026-11-26","descripcion":"Alineación y balanceo","costo":90000,"vehiculo":{"id":1}}'

curl -X POST http://localhost:8080/api/repuestos \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Filtro de aire","precio":45000,"servicio":{"id":1}}'
```

## Rutas web (Thymeleaf)

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/` | Página de inicio con el nombre del taller y totales |
| GET | `/clientes` | Listado de clientes |
| GET | `/clientes/nuevo` | Formulario de creación |
| GET | `/clientes/editar/{id}` | Formulario de edición |
| POST | `/clientes/guardar` | Guarda y redirige al listado |
| GET | `/clientes/eliminar/{id}` | Elimina y redirige al listado |
| GET | `/vehiculos` | Listado de vehículos (muestra el nombre del cliente) |
| GET | `/vehiculos/nuevo` | Formulario con `<select>` de clientes |
| GET | `/vehiculos/editar/{id}` | Formulario de edición |
| POST | `/vehiculos/guardar` | Guarda y redirige al listado |
| GET | `/vehiculos/eliminar/{id}` | Elimina y redirige al listado |
| GET | `/servicios` | Listado de servicios |
| GET | `/servicios/nuevo` | Formulario con `<select>` de vehículos (placa y marca) |
| GET | `/servicios/editar/{id}` | Formulario de edición |
| POST | `/servicios/guardar` | Guarda y redirige al listado |
| GET | `/servicios/eliminar/{id}` | Elimina y redirige al listado |
| GET | `/repuestos` | Listado de repuestos |
| GET | `/repuestos/nuevo` | Formulario con `<select>` de servicios |
| GET | `/repuestos/editar/{id}` | Formulario de edición |
| POST | `/repuestos/guardar` | Guarda y redirige al listado |
| GET | `/repuestos/eliminar/{id}` | Elimina y redirige al listado |

Todas las vistas incluyen el menú de navegación desde `templates/fragments/layout.html` con `th:replace`. Después de guardar o eliminar se muestra un mensaje de confirmación (flash attribute de `RedirectAttributes`), y el botón **Eliminar** pide confirmación con `confirm()` de JavaScript.
