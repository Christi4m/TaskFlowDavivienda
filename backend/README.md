# TaskFlow Backend — API REST con Arquitectura Hexagonal

> API REST para gestión de proyectos estilo Kanban construida con **Java 17**, **Spring Boot 3** y **arquitectura hexagonal (Ports & Adapters)**.

---

## 📑 Tabla de Contenidos

- [Arquitectura](#-arquitectura)
- [Tecnologías](#-tecnologías)
- [Estructura del Proyecto](#-estructura-del-proyecto)
- [Modelo de Datos](#-modelo-de-datos)
- [Configuración](#-configuración)
- [Ejecución](#-ejecución)
- [Pruebas](#-pruebas)
- [API Endpoints](#-api-endpoints)
- [Seguridad](#-seguridad)
- [Patrones de Diseño](#-patrones-de-diseño)
- [Reglas de Negocio](#-reglas-de-negocio)

---

## 🏗️ Arquitectura

### Arquitectura Hexagonal (Ports & Adapters)

El proyecto implementa **arquitectura hexagonal** para lograr independencia de frameworks, testabilidad completa y separación clara de responsabilidades.

```
┌─────────────────────────────────────────────────────────┐
│                    Application Layer                     │
│              (Business Logic & Use Cases)                │
│  ┌─────────────┐  ┌──────────────┐  ┌────────────────┐ │
│  │   Service   │  │    DTOs      │  │  Mappers       │ │
│  │  (Lógica)   │  │  (Request/   │  │  (Converters)  │ │
│  │             │  │   Response)  │  │                │ │
│  └─────────────┘  └──────────────┘  └────────────────┘ │
└────────────┬────────────────────────────────┬───────────┘
             │                                │
             │ Ports (Interfaces)             │
             │                                │
    ┌────────▼────────┐              ┌───────▼─────────┐
    │   Domain Layer  │              │  Infrastructure │
    │                 │              │      Layer      │
    │  ┌───────────┐  │              │  ┌───────────┐  │
    │  │  Entities │  │              │  │PostgreSQL │  │
    │  │  (Models) │  │              │  │  (JPA)    │  │
    │  └───────────┘  │              │  └───────────┘  │
    │  ┌───────────┐  │              │  ┌───────────┐  │
    │  │   Enums   │  │              │  │   REST    │  │
    │  │  (Types)  │  │              │  │Controllers│  │
    │  └───────────┘  │              │  └───────────┘  │
    │  ┌───────────┐  │              │  ┌───────────┐  │
    │  │Exceptions │  │              │  │    JWT    │  │
    │  │ (Custom)  │  │              │  │  Security │  │
    │  └───────────┘  │              │  └───────────┘  │
    │  ┌───────────┐  │              │                 │
    │  │   Ports   │  │              │                 │
    │  │(Input/Out)│  │              │                 │
    │  └───────────┘  │              │                 │
    └─────────────────┘              └─────────────────┘
```

### Capas del Sistema

#### 1. Domain Layer (`domain/`)
Núcleo de la aplicación, **cero dependencias de frameworks**.

- **Models**: Entidades de negocio (User, Project, Task, BoardColumn, Label, ProjectMember, RefreshToken)
- **Enums**: Tipos constantes (GlobalRole, ProjectRole, TaskPriority, ProjectStatus)
- **Exceptions**: Excepciones personalizadas (ResourceNotFoundException, ForbiddenException, DuplicateResourceException, UnauthorizedException)
- **Ports**:
  - **Input Ports** (`port/in/`): Interfaces de casos de uso (AuthUseCase, ProjectUseCase, TaskUseCase, etc.)
  - **Output Ports** (`port/out/`): Interfaces de repositorios (UserRepositoryPort, ProjectRepositoryPort, etc.)

#### 2. Application Layer (`application/`)
Implementación de la lógica de negocio.

- **Services**: 5 servicios implementando los use cases
  - `AuthService` — Registro, login, refresh token, logout
  - `ProjectService` — CRUD de proyectos + gestión de miembros
  - `TaskService` — CRUD de tareas + drag & drop + asignación
  - `ColumnService` — Columnas Kanban personalizables
  - `LabelService` — Etiquetas con asignación N:N a tareas
- **DTOs**: Request y Response separados de las entidades de dominio
- **Mappers**: Conversión Domain ↔ DTO

#### 3. Infrastructure Layer (`infrastructure/`)
Adaptadores para tecnologías externas.

- **Adapters In (REST)**: Controladores HTTP (`AuthController`, `ProjectController`, etc.)
- **Adapters Out (Persistence)**: Implementaciones JPA de repositorios, entities, mappers
- **Config**: SecurityConfig, CorsConfig, OpenApiConfig, ApplicationConfig
- **Security**: JwtService, JwtAuthenticationFilter, CustomUserDetailsService
- **Exception**: GlobalExceptionHandler con respuestas de error estandarizadas

---

## 🚀 Tecnologías

| Categoría | Tecnología | Propósito |
|-----------|-----------|-----------|
| **Core** | Java 17 | Lenguaje de programación |
| **Framework** | Spring Boot 3.2.x | Framework principal |
| **Web** | Spring Web | API REST |
| **Persistencia** | Spring Data JPA + Hibernate | ORM y acceso a datos |
| **Seguridad** | Spring Security 6 | Autenticación y autorización |
| **Validación** | Bean Validation (`@Valid`) | Validación de inputs |
| **Base de datos** | PostgreSQL 16 | BD relacional |
| **JWT** | JJWT 0.12.x | Tokens de autenticación |
| **Hashing** | BCrypt | Cifrado de contraseñas |
| **Testing** | JUnit 5 + Mockito + AssertJ | Pruebas unitarias |
| **Utilidades** | Lombok | Reducción de boilerplate |
| **Serialización** | Jackson | JSON |
| **Documentación** | Swagger / OpenAPI | API docs |
| **Contenedores** | Docker (multi-stage) | Imagen optimizada |
| **Build** | Maven 3.8+ | Gestión de dependencias |

---

## 📁 Estructura del Proyecto

```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/davivienda/taskflow/
│   │   │   ├── domain/                        # 🔶 DOMINIO (sin dependencias)
│   │   │   │   ├── model/                     #   Entidades de negocio
│   │   │   │   │   ├── User.java
│   │   │   │   │   ├── Project.java
│   │   │   │   │   ├── Task.java
│   │   │   │   │   ├── BoardColumn.java
│   │   │   │   │   ├── Label.java
│   │   │   │   │   ├── ProjectMember.java
│   │   │   │   │   └── RefreshToken.java
│   │   │   │   ├── enums/                     #   Enumeraciones
│   │   │   │   │   ├── GlobalRole.java        #     ADMIN, MEMBER
│   │   │   │   │   ├── ProjectRole.java       #     PROJECT_ADMIN, PROJECT_MEMBER
│   │   │   │   │   ├── ProjectStatus.java     #     ACTIVE, ARCHIVED
│   │   │   │   │   └── TaskPriority.java      #     LOW, MEDIUM, HIGH, URGENT
│   │   │   │   ├── exception/                 #   Excepciones personalizadas
│   │   │   │   │   ├── DomainException.java
│   │   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   │   ├── DuplicateResourceException.java
│   │   │   │   │   ├── ForbiddenException.java
│   │   │   │   │   └── UnauthorizedException.java
│   │   │   │   └── port/                      #   Puertos (interfaces/contratos)
│   │   │   │       ├── in/                    #     Input ports (use cases)
│   │   │   │       │   ├── AuthUseCase.java
│   │   │   │       │   ├── ProjectUseCase.java
│   │   │   │       │   ├── TaskUseCase.java
│   │   │   │       │   ├── BoardColumnUseCase.java
│   │   │   │       │   └── LabelUseCase.java
│   │   │   │       └── out/                   #     Output ports (repositorios)
│   │   │   │           ├── UserRepositoryPort.java
│   │   │   │           ├── ProjectRepositoryPort.java
│   │   │   │           ├── TaskRepositoryPort.java
│   │   │   │           ├── BoardColumnRepositoryPort.java
│   │   │   │           ├── LabelRepositoryPort.java
│   │   │   │           ├── ProjectMemberRepositoryPort.java
│   │   │   │           └── RefreshTokenRepositoryPort.java
│   │   │   │
│   │   │   ├── application/                   # 🔷 APLICACIÓN (lógica de negocio)
│   │   │   │   ├── service/                   #   Implementación de use cases
│   │   │   │   │   ├── AuthService.java
│   │   │   │   │   ├── ProjectService.java
│   │   │   │   │   ├── TaskService.java
│   │   │   │   │   ├── ColumnService.java
│   │   │   │   │   └── LabelService.java
│   │   │   │   ├── dto/                       #   Data Transfer Objects
│   │   │   │   │   ├── request/               #     DTOs de entrada
│   │   │   │   │   └── response/              #     DTOs de salida
│   │   │   │   └── mapper/                    #   Conversores Domain ↔ DTO
│   │   │   │
│   │   │   └── infrastructure/                # 🔶 INFRAESTRUCTURA (adaptadores)
│   │   │       ├── adapter/
│   │   │       │   ├── in/rest/               #   Controllers REST
│   │   │       │   │   ├── AuthController.java
│   │   │       │   │   ├── ProjectController.java
│   │   │       │   │   ├── TaskController.java
│   │   │       │   │   ├── BoardColumnController.java
│   │   │       │   │   ├── LabelController.java
│   │   │       │   │   └── AdminController.java
│   │   │       │   └── out/persistence/       #   JPA Repositories + Entities
│   │   │       │       ├── entity/            #     Entidades JPA (@Entity)
│   │   │       │       ├── repository/        #     Spring Data JPA Repos
│   │   │       │       ├── mapper/            #     Entity ↔ Domain mappers
│   │   │       │       └── adapter/           #     Port implementations
│   │   │       ├── config/                    #   Configuraciones Spring
│   │   │       │   ├── SecurityConfig.java
│   │   │       │   ├── CorsConfig.java
│   │   │       │   ├── OpenApiConfig.java
│   │   │       │   └── ApplicationConfig.java
│   │   │       ├── security/                  #   JWT y autenticación
│   │   │       │   ├── JwtService.java
│   │   │       │   ├── JwtAuthenticationFilter.java
│   │   │       │   └── CustomUserDetailsService.java
│   │   │       └── exception/                 #   Manejo global de errores
│   │   │           ├── GlobalExceptionHandler.java
│   │   │           └── ErrorResponse.java
│   │   │
│   │   └── resources/
│   │       └── application.yml                #   Configuración de la app
│   │
│   └── test/java/com/davivienda/taskflow/
│       └── application/service/               #   Tests unitarios
│           ├── AuthServiceTest.java           #     18 tests
│           ├── ProjectServiceTest.java        #     20 tests
│           └── TaskServiceTest.java           #     21 tests
│
├── Dockerfile                                 #   Multi-stage build
├── pom.xml                                    #   Dependencias Maven
└── README.md                                  #   Este archivo
```

---

## 🗄️ Modelo de Datos

### Entidades y Relaciones

```
┌──────────────┐         ┌─────────────────┐         ┌──────────────┐
│     User     │         │  ProjectMember  │         │   Project    │
├──────────────┤         ├─────────────────┤         ├──────────────┤
│ id (PK,UUID) │────┐    │ id (PK,UUID)    │    ┌────│ id (PK,UUID) │
│ email (UQ)   │    └───>│ userId (FK)     │    │    │ name         │
│ password     │         │ projectId (FK)  │<───┘    │ description  │
│ firstName    │         │ role (ENUM)     │         │ status(ENUM) │
│ lastName     │         │ joinedAt        │         │ ownerId (FK) │
│ role (ENUM)  │         └─────────────────┘         │ createdAt    │
│ active       │                                     │ updatedAt    │
│ createdAt    │                                     └──────┬───────┘
└──────────────┘                                            │
       │                                              ┌─────┴──────┐
       │                                              │            │
┌──────┴───────┐    ┌──────────────┐          ┌───────┴──────┐ ┌───┴────────┐
│ RefreshToken │    │  TaskLabel   │          │ BoardColumn  │ │   Label    │
├──────────────┤    ├──────────────┤          ├──────────────┤ ├────────────┤
│ id (PK,UUID) │    │ taskId (FK)  │          │ id (PK,UUID) │ │ id (PK)    │
│ token (UQ)   │    │ labelId (FK) │          │ projectId FK │ │ projectId  │
│ userId (FK)  │    └──────────────┘          │ name         │ │ name       │
│ expiresAt    │           │                  │ position     │ │ color      │
│ revoked      │           │                  │ color        │ │ createdAt  │
│ createdAt    │    ┌──────┴───────┐          └──────┬───────┘ └────────────┘
└──────────────┘    │     Task     │                 │
                    ├──────────────┤                 │
                    │ id (PK,UUID) │<────────────────┘
                    │ title        │
                    │ description  │
                    │ priority     │
                    │ columnId(FK) │
                    │ position     │
                    │ dueDate      │
                    │ assigneeId   │
                    │ reporterId   │
                    │ projectId FK │
                    │ createdAt    │
                    │ updatedAt    │
                    └──────────────┘
```

### Enums

| Enum | Valores | Uso |
|------|---------|-----|
| `GlobalRole` | ADMIN, MEMBER | Rol global del usuario |
| `ProjectRole` | PROJECT_ADMIN, PROJECT_MEMBER | Rol dentro de un proyecto |
| `ProjectStatus` | ACTIVE, ARCHIVED | Estado del proyecto |
| `TaskPriority` | LOW, MEDIUM, HIGH, URGENT | Prioridad de la tarea |

---

## ⚙️ Configuración

### Variables de Entorno

| Variable | Descripción | Default | Requerido |
|----------|-------------|---------|-----------|
| `DB_HOST` | Host de PostgreSQL | `localhost` | ✅ |
| `DB_PORT` | Puerto de PostgreSQL | `5432` | ✅ |
| `DB_NAME` | Nombre de la base de datos | `taskflow` | ✅ |
| `DB_USER` | Usuario de la base de datos | `taskflow_user` | ✅ |
| `DB_PASSWORD` | Contraseña de la base de datos | - | ✅ |
| `JWT_SECRET` | Clave secreta para JWT (256+ bits) | - | ✅ |
| `JWT_ACCESS_EXPIRATION` | Expiración del access token (ms) | `86400000` (24h) | ❌ |
| `JWT_REFRESH_EXPIRATION` | Expiración del refresh token (ms) | `604800000` (7d) | ❌ |
| `SHOW_SQL` | Mostrar queries SQL en consola | `false` | ❌ |
| `LOG_LEVEL` | Nivel de logging | `INFO` | ❌ |

### Configuración (application.yml)

```yaml
spring:
  datasource:
    url: jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/${DB_NAME:taskflow}
    username: ${DB_USER:taskflow_user}
    password: ${DB_PASSWORD:taskflow_pass}
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: ${SHOW_SQL:false}

jwt:
  secret: ${JWT_SECRET:default-secret-key}
  access-expiration: ${JWT_ACCESS_EXPIRATION:86400000}
  refresh-expiration: ${JWT_REFRESH_EXPIRATION:604800000}
```

---

## 🏃 Ejecución

### Opción 1: Docker Compose (Recomendado)

```bash
# Desde la raíz del proyecto
docker-compose up -d

# Ver logs
docker-compose logs -f backend

# Detener
docker-compose down
```

Backend disponible en: **http://localhost:8080**

### Opción 2: Maven Local

```bash
# Requisitos: Java 17+, Maven 3.8+, PostgreSQL 16 corriendo

# Instalar dependencias y compilar
mvn clean install -DskipTests

# Ejecutar
mvn spring-boot:run

# O compilar y ejecutar JAR
mvn clean package -DskipTests
java -jar target/taskflow-backend-1.0.0.jar
```

### Opción 3: IDE (IntelliJ IDEA / VS Code)

1. Importar como proyecto Maven
2. Configurar variables de entorno
3. Ejecutar `TaskflowApplication.java`

---

## 🧪 Pruebas

### Pruebas Unitarias

**59 pruebas unitarias** con **100% de cobertura** en la capa de servicios (Application Layer).

#### Estadísticas

| Servicio | Tests | Categorías | Cobertura |
|----------|-------|------------|-----------|
| **AuthService** | 18 | Registration, Login, RefreshToken, Logout, Integration | 100% |
| **ProjectService** | 20 | Create, GetById, GetList, Update, Archive, AddMember, RemoveMember | 100% |
| **TaskService** | 21 | Create, Get, Update, Delete, Move, Assign, Filter | 100% |
| **TOTAL** | **59** | **15 categorías** | **100%** |

#### Tecnologías de Testing

| Tecnología | Propósito |
|-----------|-----------|
| **JUnit 5** | Framework de testing |
| **Mockito** | Mocking de dependencias (puertos/repositorios) |
| **AssertJ** | Aserciones fluidas y expresivas |
| **@Nested** | Organización jerárquica de tests por funcionalidad |
| **@DisplayName** | Nombres descriptivos en español/inglés |

#### Ejecutar Tests

```bash
# Todos los tests
mvn test

# Por servicio
mvn test -Dtest="AuthServiceTest"
mvn test -Dtest="ProjectServiceTest"
mvn test -Dtest="TaskServiceTest"

# Con reporte de cobertura
mvn test jacoco:report
# Ver reporte: target/site/jacoco/index.html
```

#### Enfoque de Testing

Los tests siguen el patrón **AAA (Arrange-Act-Assert)** y validan:

- **Flujos exitosos**: registro, login, CRUD, drag & drop
- **Validaciones de negocio**: permisos, roles, duplicados
- **Casos de error**: recursos no encontrados, acceso denegado, tokens inválidos
- **Casos límite**: listas vacías, posiciones extremas, expiración de tokens

### Pruebas de Integración (Postman)

**34 endpoints** con **68 aserciones** automáticas. Ver [`/postman/README.md`](../postman/README.md).

---

## 📡 API Endpoints

### Base URL: `http://localhost:8080`

### Authentication (`/api/auth`)

| Método | Endpoint | Descripción | Auth |
|--------|----------|-------------|------|
| POST | `/api/auth/register` | Registro de usuario | ❌ |
| POST | `/api/auth/login` | Inicio de sesión | ❌ |
| POST | `/api/auth/refresh` | Renovar access token | ❌ (Refresh Token) |
| POST | `/api/auth/logout` | Cerrar sesión | ✅ |
| GET | `/api/auth/me` | Datos del usuario actual | ✅ |

### Projects (`/api/projects`)

| Método | Endpoint | Descripción | Acceso |
|--------|----------|-------------|--------|
| POST | `/api/projects` | Crear proyecto | Autenticado |
| GET | `/api/projects` | Listar proyectos del usuario | Autenticado |
| GET | `/api/projects/{id}` | Detalle del proyecto | Miembro |
| PUT | `/api/projects/{id}` | Actualizar proyecto | PROJECT_ADMIN |
| DELETE | `/api/projects/{id}/archive` | Archivar proyecto | PROJECT_ADMIN |

### Project Members (`/api/projects/{id}/members`)

| Método | Endpoint | Descripción | Acceso |
|--------|----------|-------------|--------|
| POST | `/api/projects/{id}/members` | Agregar miembro | PROJECT_ADMIN |
| GET | `/api/projects/{id}/members` | Listar miembros | Miembro |
| PUT | `/api/projects/{id}/members/{userId}` | Cambiar rol | PROJECT_ADMIN |
| DELETE | `/api/projects/{id}/members/{userId}` | Remover miembro | PROJECT_ADMIN |

### Board Columns (`/api/projects/{id}/columns`)

| Método | Endpoint | Descripción | Acceso |
|--------|----------|-------------|--------|
| POST | `/api/projects/{id}/columns` | Crear columna | PROJECT_ADMIN |
| GET | `/api/projects/{id}/columns` | Listar columnas con tareas | Miembro |
| PUT | `/api/columns/{id}` | Editar columna | PROJECT_ADMIN |
| DELETE | `/api/columns/{id}` | Eliminar columna | PROJECT_ADMIN |

### Tasks (`/api/projects/{id}/tasks`)

| Método | Endpoint | Descripción | Acceso |
|--------|----------|-------------|--------|
| POST | `/api/projects/{id}/tasks` | Crear tarea | Miembro |
| GET | `/api/projects/{id}/tasks` | Listar tareas (filtros + paginación) | Miembro |
| GET | `/api/projects/{id}/tasks/{taskId}` | Detalle de tarea | Miembro |
| PUT | `/api/projects/{id}/tasks/{taskId}` | Editar tarea | Miembro |
| DELETE | `/api/projects/{id}/tasks/{taskId}` | Eliminar tarea | PROJECT_ADMIN / Reporter |
| POST | `/api/projects/{id}/tasks/{taskId}/move` | Mover tarea (drag & drop) | Miembro |

### Labels (`/api/projects/{id}/labels`)

| Método | Endpoint | Descripción | Acceso |
|--------|----------|-------------|--------|
| POST | `/api/projects/{id}/labels` | Crear etiqueta | Miembro |
| GET | `/api/projects/{id}/labels` | Listar etiquetas | Miembro |
| PUT | `/api/labels/{id}` | Editar etiqueta | PROJECT_ADMIN |
| DELETE | `/api/labels/{id}` | Eliminar etiqueta | PROJECT_ADMIN |

### Formato de Respuestas

**Éxito:**
```json
{
  "id": "uuid",
  "name": "Nombre",
  "createdAt": "2026-02-10T10:00:00"
}
```

**Error:**
```json
{
  "timestamp": "2026-02-10T10:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Resource not found",
  "path": "/api/projects/123"
}
```

### Documentación Interactiva

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs

---

## 🔒 Seguridad

### Autenticación JWT (Stateless)

```
1. Usuario → POST /api/auth/login (email + password)
2. Backend valida credenciales (BCrypt)
3. Backend genera Access Token (24h) + Refresh Token (7d)
4. Cliente almacena tokens (Expo Secure Store — cifrado)
5. Cliente envía en cada request: Authorization: Bearer {accessToken}
6. Cuando expira el Access Token:
   → POST /api/auth/refresh con Refresh Token
   → Backend rota el Refresh Token (seguridad)
   → Retorna nuevos tokens
```

### Mecanismos de Seguridad

| Mecanismo | Implementación |
|-----------|----------------|
| **Cifrado de contraseñas** | BCrypt (factor 10) |
| **Firma de tokens** | HMAC-SHA256 (256+ bits) |
| **Sesiones** | Stateless (sin estado en servidor) |
| **Rotación de tokens** | Refresh token se invalida al renovar |
| **Validación de inputs** | Bean Validation (`@Valid`, `@NotBlank`, etc.) |
| **CORS** | Configurado para orígenes permitidos |
| **Manejo de errores** | GlobalExceptionHandler (sin stack traces expuestos) |

### Sistema de Roles (RBAC)

#### Roles Globales
- **ADMIN**: Gestión total del sistema (usuarios, todos los proyectos)
- **MEMBER**: Acceso solo a sus proyectos

#### Roles por Proyecto
- **PROJECT_ADMIN**: Gestiona proyecto, miembros, columnas
- **PROJECT_MEMBER**: Ve y edita tareas

#### Matriz de Permisos

| Acción | ADMIN | PROJECT_ADMIN | PROJECT_MEMBER |
|--------|-------|---------------|----------------|
| Ver todos los proyectos | ✅ | ❌ | ❌ |
| Ver sus proyectos | ✅ | ✅ | ✅ |
| Crear proyecto | ✅ | N/A | N/A |
| Editar proyecto | ✅ | ✅ | ❌ |
| Archivar proyecto | ✅ | ✅ | ❌ |
| Gestionar miembros | ✅ | ✅ | ❌ |
| Crear/editar tareas | ✅ | ✅ | ✅ |
| Eliminar tareas | ✅ | ✅ | Solo propias |
| Mover tareas (drag & drop) | ✅ | ✅ | ✅ |

---

## 📝 Patrones de Diseño

| Patrón | Dónde se aplica | Beneficio |
|--------|----------------|-----------|
| **Hexagonal (Ports & Adapters)** | Toda la arquitectura | Dominio aislado de infraestructura |
| **Repository** | Output ports + JPA adapters | Abstracción de persistencia |
| **DTO** | Request/Response objetos | Desacoplamiento API/dominio |
| **Mapper** | Domain ↔ Entity ↔ DTO | Conversión limpia entre capas |
| **Strategy (Specification)** | Filtrado dinámico de tareas | Queries flexibles y componibles |
| **Factory** | Creación de proyectos + columnas default | Encapsulación de creación compleja |
| **Builder** | Tokens JWT, respuestas complejas | Construcción paso a paso |
| **Template Method** | Base operations en servicios CRUD | Reutilización de lógica común |

---

## 📋 Reglas de Negocio Clave

1. **Solo los miembros** del proyecto pueden ver y manipular sus tareas
2. **Al crear un proyecto**, se crean automáticamente 4 columnas Kanban: TO_DO, IN_PROGRESS, IN_REVIEW, DONE
3. **Al mover una tarea**, se recalculan las posiciones de todas las tareas en las columnas afectadas
4. **Un ADMIN no puede eliminarse a sí mismo**
5. **Al archivar un proyecto**, las tareas se mantienen pero no se pueden modificar
6. **El Refresh Token se rota** en cada renovación para prevenir reutilización
7. **Las etiquetas son únicas por nombre** dentro de un proyecto
8. **La posición de las tareas** se gestiona con valores numéricos para facilitar el reordenamiento
9. **El creador** de un proyecto se convierte automáticamente en PROJECT_ADMIN

---

## 🐛 Troubleshooting

### Puerto 8080 en uso
```bash
# Cambiar puerto en docker-compose.yml
ports:
  - "8081:8080"
```

### PostgreSQL no conecta
```bash
docker-compose ps                    # Verificar estado
docker-compose logs postgres         # Ver logs
docker-compose restart postgres      # Reiniciar
```

### Limpiar y reconstruir
```bash
docker-compose down -v               # Eliminar todo
docker-compose build --no-cache backend  # Reconstruir
docker-compose up -d                 # Levantar
```

---

## 📦 Build y Deploy

### Dockerfile (Multi-stage)

El Dockerfile usa **multi-stage build**:
- **Stage 1**: JDK 17 — compilación con Maven
- **Stage 2**: JRE 17 — solo runtime, usuario no-root
- **Resultado**: imagen de ~200MB

### Checklist para Producción

- [ ] Cambiar `JWT_SECRET` a valor seguro (256+ bits)
- [ ] Cambiar `ddl-auto` a `validate`
- [ ] Configurar CORS para dominio de producción
- [ ] Habilitar HTTPS
- [ ] Reducir expiración de tokens (Access: 1h, Refresh: 7d)
- [ ] Configurar backup de base de datos
- [ ] Habilitar rate limiting
- [ ] Configurar monitoreo (Actuator + Prometheus)

---

## 👤 Autor

Prueba técnica desarrollada para **Davivienda**.
