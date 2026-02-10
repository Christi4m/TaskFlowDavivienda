# TaskFlow Backend

API REST para gestión de proyectos estilo Kanban construida con **Spring Boot 3** y arquitectura hexagonal.

---

## 📋 Tabla de Contenidos

- [Arquitectura](#-arquitectura)
- [Tecnologías](#-tecnologías)
- [Estructura del Proyecto](#-estructura-del-proyecto)
- [Configuración](#-configuración)
- [Ejecución](#-ejecución)
- [Pruebas](#-pruebas)
- [API Endpoints](#-api-endpoints)
- [Base de Datos](#-base-de-datos)
- [Seguridad](#-seguridad)

---

## 🏗️ Arquitectura

### Arquitectura Hexagonal (Ports & Adapters)

El proyecto implementa **arquitectura hexagonal** para lograr:
- ✅ Independencia de frameworks
- ✅ Testabilidad completa
- ✅ Separación de responsabilidades
- ✅ Fácil mantenimiento y escalabilidad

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
    │  ┌───────────┐  │              │                 │
    │  │  Entities │  │              │  ┌───────────┐  │
    │  │  (Models) │  │              │  │PostgreSQL │  │
    │  └───────────┘  │              │  │  (JPA)    │  │
    │  ┌───────────┐  │              │  └───────────┘  │
    │  │   Enums   │  │              │  ┌───────────┐  │
    │  │  (Types)  │  │              │  │   REST    │  │
    │  └───────────┘  │              │  │Controllers│  │
    │  ┌───────────┐  │              │  └───────────┘  │
    │  │Exceptions │  │              │  ┌───────────┐  │
    │  │ (Custom)  │  │              │  │    JWT    │  │
    │  └───────────┘  │              │  │  Security │  │
    │  ┌───────────┐  │              │  └───────────┘  │
    │  │   Ports   │  │              │                 │
    │  │(Input/Out)│  │              │                 │
    │  └───────────┘  │              │                 │
    └─────────────────┘              └─────────────────┘
```

### Capas del Sistema

#### 1. **Domain Layer** (`domain/`)
Núcleo de la aplicación, independiente de frameworks.

- **Models:** Entidades de negocio (User, Project, Task, etc.)
- **Enums:** Tipos constantes (GlobalRole, ProjectRole, TaskPriority)
- **Exceptions:** Excepciones personalizadas (ResourceNotFoundException, ForbiddenException)
- **Ports:** Interfaces que definen contratos
  - **Input Ports:** Casos de uso (interfaces de servicios)
  - **Output Ports:** Repositorios (interfaces para persistencia)

#### 2. **Application Layer** (`application/`)
Lógica de negocio y casos de uso.

- **Services:** Implementación de la lógica de negocio
  - `AuthService` - Autenticación y autorización
  - `ProjectService` - Gestión de proyectos
  - `TaskService` - Gestión de tareas
  - `ColumnService` - Gestión de columnas Kanban
  - `LabelService` - Gestión de etiquetas
- **DTOs:** Objetos de transferencia de datos
  - Request: Entrada desde clientes
  - Response: Salida hacia clientes
- **Mappers:** Conversión entre entidades y DTOs

#### 3. **Infrastructure Layer** (`infrastructure/`)
Adaptadores para tecnologías externas.

- **Adapters:**
  - **In (REST):** Controladores HTTP
  - **Out (Persistence):** Implementaciones JPA de repositorios
- **Config:** Configuración de Spring (Security, CORS, etc.)
- **Security:** JWT, filtros, autenticación

---

## 🚀 Tecnologías

### Core Framework
- **Java 17** - Lenguaje de programación
- **Spring Boot 3.2.x** - Framework principal
- **Maven** - Gestión de dependencias

### Spring Ecosystem
- **Spring Web** - REST API
- **Spring Data JPA** - Persistencia
- **Spring Security 6** - Autenticación y autorización
- **Spring Validation** - Validación de datos

### Base de Datos
- **PostgreSQL 16** - Base de datos relacional
- **Flyway** - Migraciones de BD (opcional)

### Seguridad
- **JWT (JSON Web Tokens)** - Autenticación stateless
- **BCrypt** - Hash de contraseñas
- **JJWT 0.12.x** - Librería JWT

### Testing
- **JUnit 5** - Framework de testing
- **Mockito** - Mocking de dependencias
- **AssertJ** - Aserciones fluidas
- **Spring Test** - Utilidades de testing

### Utilidades
- **Lombok** - Reducción de boilerplate
- **Jackson** - Serialización JSON

### Containerización
- **Docker** - Contenedores
- **Docker Compose** - Orquestación

---

## 📁 Estructura del Proyecto

```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/davivienda/taskflow/
│   │   │   ├── application/              # Capa de aplicación
│   │   │   │   ├── dto/
│   │   │   │   │   ├── request/          # DTOs de entrada
│   │   │   │   │   └── response/         # DTOs de salida
│   │   │   │   ├── mapper/               # Conversores
│   │   │   │   └── service/              # Servicios (lógica de negocio)
│   │   │   │       ├── AuthService.java
│   │   │   │       ├── ProjectService.java
│   │   │   │       ├── TaskService.java
│   │   │   │       ├── ColumnService.java
│   │   │   │       └── LabelService.java
│   │   │   │
│   │   │   ├── domain/                   # Capa de dominio
│   │   │   │   ├── enums/                # Enumeraciones
│   │   │   │   │   ├── GlobalRole.java
│   │   │   │   │   ├── ProjectRole.java
│   │   │   │   │   ├── ProjectStatus.java
│   │   │   │   │   └── TaskPriority.java
│   │   │   │   ├── exception/            # Excepciones personalizadas
│   │   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   │   ├── ForbiddenException.java
│   │   │   │   │   └── DuplicateResourceException.java
│   │   │   │   ├── model/                # Entidades de dominio
│   │   │   │   │   ├── User.java
│   │   │   │   │   ├── Project.java
│   │   │   │   │   ├── Task.java
│   │   │   │   │   ├── BoardColumn.java
│   │   │   │   │   ├── Label.java
│   │   │   │   │   ├── ProjectMember.java
│   │   │   │   │   └── RefreshToken.java
│   │   │   │   └── port/                 # Interfaces (contratos)
│   │   │   │       ├── in/               # Input ports (casos de uso)
│   │   │   │       └── out/              # Output ports (repositorios)
│   │   │   │           ├── UserRepositoryPort.java
│   │   │   │           ├── ProjectRepositoryPort.java
│   │   │   │           ├── TaskRepositoryPort.java
│   │   │   │           └── ...
│   │   │   │
│   │   │   └── infrastructure/           # Capa de infraestructura
│   │   │       ├── adapter/
│   │   │       │   ├── in/               # Adaptadores de entrada
│   │   │       │   │   └── rest/         # Controladores REST
│   │   │       │   │       ├── AuthController.java
│   │   │       │   │       ├── ProjectController.java
│   │   │       │   │       ├── TaskController.java
│   │   │       │   │       └── ...
│   │   │       │   └── out/              # Adaptadores de salida
│   │   │       │       └── persistence/  # JPA Repositories
│   │   │       │           ├── JpaUserRepository.java
│   │   │       │           ├── UserRepositoryAdapter.java
│   │   │       │           └── ...
│   │   │       ├── config/               # Configuración
│   │   │       │   ├── SecurityConfig.java
│   │   │       │   ├── CorsConfig.java
│   │   │       │   └── ApplicationConfig.java
│   │   │       └── security/             # Seguridad JWT
│   │   │           ├── JwtService.java
│   │   │           ├── JwtAuthFilter.java
│   │   │           └── CustomUserDetailsService.java
│   │   │
│   │   └── resources/
│   │       └── application.properties    # Configuración de la app
│   │
│   └── test/
│       └── java/com/davivienda/taskflow/
│           └── application/service/      # Tests unitarios
│               ├── AuthServiceTest.java
│               ├── ProjectServiceTest.java
│               └── TaskServiceTest.java
│
├── Dockerfile                            # Imagen Docker
├── pom.xml                              # Dependencias Maven
└── README.md                            # Este archivo
```

---

## ⚙️ Configuración

### Variables de Entorno

El backend utiliza las siguientes variables de entorno:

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
| `SHOW_SQL` | Mostrar queries SQL | `false` | ❌ |
| `LOG_LEVEL` | Nivel de logging | `INFO` | ❌ |

### application.properties

```properties
# Database
spring.datasource.url=jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/${DB_NAME:taskflow}
spring.datasource.username=${DB_USER:taskflow_user}
spring.datasource.password=${DB_PASSWORD:taskflow_pass}

# JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=${SHOW_SQL:false}
spring.jpa.properties.hibernate.format_sql=true

# JWT
jwt.secret=${JWT_SECRET:default-secret-key}
jwt.access-expiration=${JWT_ACCESS_EXPIRATION:86400000}
jwt.refresh-expiration=${JWT_REFRESH_EXPIRATION:604800000}

# Logging
logging.level.com.davivienda=${LOG_LEVEL:INFO}
```

---

## 🏃 Ejecución

### Opción 1: Docker Compose (Recomendado)

```bash
# Desde la raíz del proyecto
docker compose up -d

# Ver logs
docker compose logs -f backend

# Detener
docker compose down
```

El backend estará disponible en: **http://localhost:8080**

### Opción 2: Maven Local

**Requisitos:**
- Java 17+
- Maven 3.8+
- PostgreSQL 16

```bash
# 1. Instalar dependencias
mvn clean install -DskipTests

# 2. Ejecutar con perfil de desarrollo
mvn spring-boot:run

# 3. O compilar y ejecutar el JAR
mvn clean package -DskipTests
java -jar target/taskflow-backend-1.0.0.jar
```

### Opción 3: IDE (IntelliJ IDEA / Eclipse)

1. Importar como proyecto Maven
2. Configurar variables de entorno
3. Ejecutar la clase `TaskflowApplication.java`

---

## 🧪 Pruebas

### Pruebas Unitarias

El proyecto cuenta con **59 pruebas unitarias** con **100% de cobertura** en la capa de servicios.

#### Ejecutar Tests

```bash
# Todos los tests unitarios
mvn test -Dtest="*ServiceTest"

# Una clase específica
mvn test -Dtest="AuthServiceTest"
mvn test -Dtest="ProjectServiceTest"
mvn test -Dtest="TaskServiceTest"

# Con reporte de cobertura (si JaCoCo está configurado)
mvn test jacoco:report
```

#### Estadísticas de Tests

| Servicio | Tests | Cobertura |
|----------|-------|-----------|
| AuthService | 18 | 100% |
| ProjectService | 20 | 100% |
| TaskService | 21 | 100% |
| **TOTAL** | **59** | **100%** |

#### Tecnologías de Testing

- **JUnit 5** - Framework de testing
- **Mockito** - Mocking de dependencias
- **AssertJ** - Aserciones BDD-style
- **@Nested** - Organización de tests
- **@DisplayName** - Nombres descriptivos

Ver documentación completa: [`/docs/PRUEBAS_UNITARIAS.md`](../docs/PRUEBAS_UNITARIAS.md)

### Pruebas de Integración (Postman)

Colección Postman con **34 endpoints** y **68 aserciones automáticas**.

#### Ubicación
```
📁 postman/
├── TaskFlow-API.postman_collection.json    # Colección completa
├── TaskFlow-Environment.postman_environment.json  # Variables
└── README.md                               # Guía de uso
```

#### Ejecutar con Postman
1. Importar la colección y el entorno
2. Ejecutar con **Collection Runner**
3. Resultado esperado: **34/34 tests passed** ✅

#### Ejecutar con Newman (CLI)
```bash
npm install -g newman
newman run postman/TaskFlow-API.postman_collection.json \
  -e postman/TaskFlow-Environment.postman_environment.json
```

Ver documentación completa: [`/postman/README.md`](../postman/README.md)

---

## 📡 API Endpoints

### Base URL
```
http://localhost:8080
```

### Health Check
```http
GET /actuator/health
```

### Authentication

| Método | Endpoint | Descripción | Auth |
|--------|----------|-------------|------|
| POST | `/api/auth/register` | Registro de usuario | ❌ |
| POST | `/api/auth/login` | Inicio de sesión | ❌ |
| POST | `/api/auth/refresh` | Renovar access token | ❌ |
| POST | `/api/auth/logout` | Cerrar sesión | ✅ |
| GET | `/api/auth/me` | Datos del usuario actual | ✅ |

### Projects

| Método | Endpoint | Descripción | Auth |
|--------|----------|-------------|------|
| POST | `/api/projects` | Crear proyecto | ✅ |
| GET | `/api/projects` | Listar proyectos | ✅ |
| GET | `/api/projects/{id}` | Obtener proyecto | ✅ |
| PUT | `/api/projects/{id}` | Actualizar proyecto | ✅ |
| DELETE | `/api/projects/{id}/archive` | Archivar proyecto | ✅ |

### Board Columns

| Método | Endpoint | Descripción | Auth |
|--------|----------|-------------|------|
| POST | `/api/projects/{id}/columns` | Crear columna | ✅ |
| GET | `/api/projects/{id}/columns` | Listar columnas | ✅ |
| PUT | `/api/columns/{id}` | Actualizar columna | ✅ |
| DELETE | `/api/columns/{id}` | Eliminar columna | ✅ |

### Tasks

| Método | Endpoint | Descripción | Auth |
|--------|----------|-------------|------|
| POST | `/api/projects/{id}/tasks` | Crear tarea | ✅ |
| GET | `/api/projects/{id}/tasks` | Listar tareas | ✅ |
| GET | `/api/projects/{id}/tasks/{taskId}` | Obtener tarea | ✅ |
| PUT | `/api/projects/{id}/tasks/{taskId}` | Actualizar tarea | ✅ |
| DELETE | `/api/projects/{id}/tasks/{taskId}` | Eliminar tarea | ✅ |
| POST | `/api/projects/{id}/tasks/{taskId}/move` | Mover tarea (drag & drop) | ✅ |
| POST | `/api/projects/{id}/tasks/{taskId}/labels` | Asignar label a tarea | ✅ |

### Labels

| Método | Endpoint | Descripción | Auth |
|--------|----------|-------------|------|
| POST | `/api/projects/{id}/labels` | Crear label | ✅ |
| GET | `/api/projects/{id}/labels` | Listar labels | ✅ |
| GET | `/api/labels/{id}` | Obtener label | ✅ |
| PUT | `/api/labels/{id}` | Actualizar label | ✅ |
| DELETE | `/api/labels/{id}` | Eliminar label | ✅ |

### Project Members

| Método | Endpoint | Descripción | Auth |
|--------|----------|-------------|------|
| POST | `/api/projects/{id}/members` | Agregar miembro | ✅ |
| GET | `/api/projects/{id}/members` | Listar miembros | ✅ |
| GET | `/api/projects/{id}/members/{userId}` | Obtener miembro | ✅ |
| PUT | `/api/projects/{id}/members/{userId}` | Actualizar rol | ✅ |
| DELETE | `/api/projects/{id}/members/{userId}` | Remover miembro | ✅ |

### Formato de Respuesta

#### Éxito
```json
{
  "id": "uuid",
  "name": "Project Name",
  "description": "Description",
  "createdAt": "2026-02-10T10:00:00",
  "updatedAt": "2026-02-10T10:00:00"
}
```

#### Error
```json
{
  "timestamp": "2026-02-10T10:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Resource not found",
  "path": "/api/projects/123"
}
```

---

## 🗄️ Base de Datos

### Modelo de Datos

```
┌──────────────┐         ┌─────────────────┐         ┌──────────────┐
│     User     │         │     Project     │         │     Task     │
├──────────────┤         ├─────────────────┤         ├──────────────┤
│ id (PK)      │────┐    │ id (PK)         │────┐    │ id (PK)      │
│ email        │    │    │ name            │    │    │ title        │
│ password     │    │    │ description     │    │    │ description  │
│ firstName    │    │    │ status          │    │    │ priority     │
│ lastName     │    │    │ ownerId (FK)    │────┘    │ projectId(FK)│
│ role         │    │    │ createdAt       │         │ columnId(FK) │
│ active       │    │    │ updatedAt       │         │ assigneeId   │
│ createdAt    │    │    └─────────────────┘         │ reporterId   │
└──────────────┘    │              │                 │ position     │
                    │              │                 │ dueDate      │
                    │    ┌─────────▼──────────┐      │ createdAt    │
                    │    │  ProjectMember     │      │ updatedAt    │
                    │    ├────────────────────┤      └──────────────┘
                    │    │ id (PK)            │             │
                    │    │ projectId (FK)     │             │
                    └────┤ userId (FK)        │     ┌───────▼──────┐
                         │ role               │     │ BoardColumn  │
                         │ joinedAt           │     ├──────────────┤
                         └────────────────────┘     │ id (PK)      │
                                                    │ projectId(FK)│
┌──────────────┐                                   │ name         │
│ RefreshToken │                                   │ color        │
├──────────────┤                                   │ position     │
│ id (PK)      │                                   │ createdAt    │
│ token        │                                   └──────────────┘
│ userId (FK)  │
│ expiresAt    │         ┌──────────────┐
│ revoked      │         │    Label     │
│ createdAt    │         ├──────────────┤
└──────────────┘         │ id (PK)      │
                         │ projectId(FK)│
                         │ name         │
                         │ color        │
                         │ createdAt    │
                         └──────────────┘
```

### Entidades Principales

#### User
- Usuarios del sistema
- Roles: `ADMIN`, `MEMBER`
- BCrypt para contraseñas

#### Project
- Proyectos de los usuarios
- Estados: `ACTIVE`, `ARCHIVED`
- Columnas Kanban por defecto

#### Task
- Tareas dentro de proyectos
- Prioridades: `LOW`, `MEDIUM`, `HIGH`, `URGENT`
- Sistema de posiciones para drag & drop

#### ProjectMember
- Relación many-to-many entre User y Project
- Roles de proyecto: `PROJECT_ADMIN`, `PROJECT_MEMBER`

#### BoardColumn
- Columnas del tablero Kanban
- Orden personalizable por posición

#### Label
- Etiquetas para organizar tareas
- Colores personalizables (hex)

#### RefreshToken
- Tokens de refresh para JWT
- Sistema de rotación automática
- Revocación de tokens

### Migraciones

El proyecto usa **JPA/Hibernate** con `ddl-auto=update` en desarrollo.

Para producción, se recomienda:
- Usar **Flyway** o **Liquibase**
- Cambiar a `ddl-auto=validate`
- Versionar scripts SQL

---

## 🔒 Seguridad

### Autenticación JWT

El sistema implementa autenticación **stateless** con JWT.

#### Flujo de Autenticación

```
1. Usuario → POST /api/auth/login
2. Backend valida credenciales
3. Backend genera:
   - Access Token (24h)
   - Refresh Token (7d)
4. Cliente almacena tokens
5. Cliente envía Access Token en cada request:
   Authorization: Bearer {token}
6. Cuando expira Access Token:
   - POST /api/auth/refresh con Refresh Token
   - Backend rota Refresh Token (seguridad)
   - Retorna nuevo Access Token
```

#### Ejemplo de Uso

```bash
# 1. Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@taskflow.com",
    "password": "Admin123"
  }'

# Respuesta:
{
  "accessToken": "eyJhbGciOiJIUzI1NiIs...",
  "refreshToken": "dXVpZC1yZWZyZXNo...",
  "tokenType": "Bearer",
  "expiresIn": 86400000
}

# 2. Request autenticado
curl http://localhost:8080/api/projects \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIs..."
```

### Configuración de Seguridad

#### CORS
- Configurado para permitir `http://localhost:3000` (frontend)
- Métodos: GET, POST, PUT, DELETE, OPTIONS
- Headers: Authorization, Content-Type

#### Endpoints Públicos
- `/api/auth/register`
- `/api/auth/login`
- `/api/auth/refresh`
- `/actuator/health`

#### Endpoints Protegidos
- Todo lo demás requiere `Authorization: Bearer {token}`

### Roles y Permisos

#### Roles Globales
- **ADMIN**: Acceso total al sistema
- **MEMBER**: Acceso solo a sus proyectos

#### Roles de Proyecto
- **PROJECT_ADMIN**: Puede gestionar proyecto y miembros
- **PROJECT_MEMBER**: Solo puede ver y editar tareas

#### Matriz de Permisos

| Acción | ADMIN | MEMBER | PROJECT_ADMIN | PROJECT_MEMBER |
|--------|-------|--------|---------------|----------------|
| Ver todos los proyectos | ✅ | ❌ | ❌ | ❌ |
| Ver sus proyectos | ✅ | ✅ | ✅ | ✅ |
| Crear proyecto | ✅ | ✅ | N/A | N/A |
| Editar proyecto | ✅ | ❌ | ✅ | ❌ |
| Archivar proyecto | ✅ | ❌ | ✅ | ❌ |
| Agregar miembros | ✅ | ❌ | ✅ | ❌ |
| Remover miembros | ✅ | ❌ | ✅ | ❌ |
| Crear tarea | ✅ | ✅ | ✅ | ✅ |
| Editar tarea | ✅ | ✅ | ✅ | ✅ |
| Eliminar tarea | ✅ | Solo propias | ✅ | Solo propias |
| Mover tarea | ✅ | ✅ | ✅ | ✅ |

---

## 🐛 Debug y Logs

### Niveles de Log

```properties
# application.properties
logging.level.com.davivienda.taskflow=DEBUG
logging.level.org.springframework.security=DEBUG
logging.level.org.hibernate.SQL=DEBUG
```

### Ver Logs en Docker

```bash
# Logs en tiempo real
docker compose logs -f backend

# Últimas 100 líneas
docker compose logs --tail=100 backend

# Logs de PostgreSQL
docker compose logs postgres
```

### Activar SQL Logging

```bash
# Variable de entorno
export SHOW_SQL=true

# O en docker-compose.yml
environment:
  SHOW_SQL: true
```

---

## 📦 Build y Deploy

### Build Docker Image

```bash
docker build -t taskflow-backend:latest .
```

### Multi-stage Build

El Dockerfile usa **multi-stage build** para:
- ✅ Reducir tamaño de imagen (JRE vs JDK)
- ✅ Separar build de runtime
- ✅ Usar usuario no-root para seguridad

**Tamaño final:** ~200MB

### Deploy a Producción

#### Checklist Pre-Deploy

- [ ] Cambiar `JWT_SECRET` a valor seguro (256+ bits)
- [ ] Configurar `ddl-auto=validate`
- [ ] Configurar backup de base de datos
- [ ] Revisar y ajustar timeouts de JWT
- [ ] Configurar CORS para dominio de producción
- [ ] Habilitar HTTPS
- [ ] Configurar límites de rate limiting
- [ ] Revisar logs y monitoreo

#### Variables de Entorno Producción

```bash
DB_HOST=prod-postgres.example.com
DB_PORT=5432
DB_NAME=taskflow_prod
DB_USER=taskflow_prod_user
DB_PASSWORD=<strong-password>
JWT_SECRET=<256-bit-secret-key>
JWT_ACCESS_EXPIRATION=3600000  # 1 hora
JWT_REFRESH_EXPIRATION=604800000  # 7 días
SHOW_SQL=false
LOG_LEVEL=WARN
```

---

## 🤝 Contribución

### Convenciones de Código

- **Java:** Google Java Style Guide
- **Naming:** camelCase para métodos, PascalCase para clases
- **Tests:** `should{ExpectedBehavior}When{Condition}`
- **Commits:** Conventional Commits

### Agregar Nueva Funcionalidad

1. **Domain Layer:**
   - Crear modelo en `domain/model/`
   - Crear enum si es necesario
   - Crear ports en `domain/port/in` y `out`

2. **Application Layer:**
   - Crear DTOs en `application/dto/`
   - Crear Service en `application/service/`
   - Implementar lógica de negocio

3. **Infrastructure Layer:**
   - Crear Controller en `infrastructure/adapter/in/rest/`
   - Crear Repository en `infrastructure/adapter/out/persistence/`

4. **Tests:**
   - Crear test unitario en `src/test/`
   - Seguir patrón AAA (Arrange-Act-Assert)
   - Usar `@Nested` para organizar

5. **Documentación:**
   - Actualizar este README
   - Agregar endpoint a colección Postman
