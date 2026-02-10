# TaskFlow - Sistema de Gestión de Proyectos y Tareas Colaborativas

## 1. Descripción General

**TaskFlow** es una aplicación full-stack de gestión de proyectos y tareas orientada a equipos colaborativos, que permite organizar tareas en proyectos mediante una interfaz tipo Kanban (drag & drop), incentivando la comunicación y la productividad.

**Stack tecnológico:**
- **Mobile:** React Native + Expo + TypeScript
- **Backend:** Java 17+ / Spring Boot 3.x
- **Base de datos:** PostgreSQL (JPA/Hibernate auto-DDL)
- **Autenticación:** JWT + Refresh Token
- **Arquitectura:** Hexagonal (Ports & Adapters)

---

## 2. Actores del Sistema

| Actor | Descripción |
|---|---|
| **Usuario No Autenticado** | Persona que aún no ha iniciado sesión. Solo puede registrarse o autenticarse. |
| **Miembro (MEMBER)** | Usuario autenticado con permisos básicos: ver proyectos asignados, gestionar sus tareas. |
| **Admin de Proyecto (PROJECT_ADMIN)** | Miembro que administra un proyecto: gestiona miembros, columnas (estados) y configuración del proyecto. |
| **Administrador (ADMIN)** | Rol global del sistema. Gestión completa de usuarios, roles y todos los proyectos. |

---

## 3. Requisitos Funcionales

### RF-01: Registro de Usuarios
- El sistema debe permitir el registro de nuevos usuarios mediante email y contraseña.
- La contraseña debe almacenarse cifrada (BCrypt).
- El email debe ser único en el sistema.
- Al registrarse, se asigna el rol **MEMBER** por defecto.
- Campos requeridos: `firstName`, `lastName`, `email`, `password`.

### RF-02: Autenticación JWT
- El sistema debe autenticar usuarios mediante email y contraseña.
- Al autenticarse, se genera un **Access Token** (JWT, expiración 24h) y un **Refresh Token** (expiración 7 días).
- El Access Token se envía en el header `Authorization: Bearer <token>`.
- El Refresh Token se almacena en base de datos con estado (activo/revocado).

### RF-03: Refresh Token
- El sistema debe permitir renovar el Access Token mediante un Refresh Token válido.
- Al renovar, se genera un nuevo Access Token y opcionalmente un nuevo Refresh Token (rotación).
- Los Refresh Tokens revocados o expirados deben rechazarse.

### RF-04: Logout
- El sistema debe permitir cerrar sesión revocando el Refresh Token actual.
- Opcionalmente revocar todos los tokens del usuario.

### RF-05: Gestión de Roles y Permisos
- Roles globales: `ADMIN`, `MEMBER`.
- Roles a nivel de proyecto: `PROJECT_ADMIN`, `PROJECT_MEMBER`.
- El ADMIN puede asignar/revocar roles globales.
- El PROJECT_ADMIN puede asignar/revocar roles dentro de su proyecto.
- Los endpoints deben estar protegidos por rol usando `@PreAuthorize`.

### RF-06: Gestión de Perfil de Usuario
- El usuario puede ver y actualizar su perfil (nombre, apellido, avatar).
- El usuario puede cambiar su contraseña (requiere contraseña actual).
- El ADMIN puede listar, buscar y desactivar usuarios.

### RF-07: CRUD de Proyectos
- Cualquier usuario autenticado puede **crear** un proyecto.
- El creador de un proyecto se convierte en **PROJECT_ADMIN** automáticamente.
- Un proyecto tiene: `name`, `description`, `status` (ACTIVE, ARCHIVED), `createdAt`, `updatedAt`.
- El PROJECT_ADMIN puede **editar** y **archivar** un proyecto.
- Los miembros del proyecto pueden **ver** sus proyectos asignados.
- El ADMIN puede ver todos los proyectos.

### RF-08: Gestión de Miembros del Proyecto
- El PROJECT_ADMIN puede **invitar miembros** al proyecto (por email o ID de usuario).
- El PROJECT_ADMIN puede **remover miembros** del proyecto.
- El PROJECT_ADMIN puede **cambiar el rol** de un miembro dentro del proyecto.
- Cada miembro puede **ver** la lista de miembros del proyecto.

### RF-09: Gestión de Columnas (Board States)
- Cada proyecto tiene columnas tipo Kanban por defecto: `TO_DO`, `IN_PROGRESS`, `IN_REVIEW`, `DONE`.
- El PROJECT_ADMIN puede **crear**, **editar**, **eliminar** y **reordenar** columnas.
- Cada columna tiene: `name`, `position` (orden), `color`.

### RF-10: CRUD de Tareas
- Los miembros del proyecto pueden **crear** tareas dentro de un proyecto.
- Una tarea tiene: `title`, `description`, `priority` (LOW, MEDIUM, HIGH, URGENT), `status` (columna Kanban), `dueDate`, `assignee`, `reporter`, `position` (orden dentro de la columna).
- Los miembros pueden **editar** tareas (título, descripción, prioridad, fecha).
- Los miembros pueden **asignar/reasignar** tareas a otros miembros del proyecto.
- El PROJECT_ADMIN y el reporter pueden **eliminar** tareas.

### RF-11: Drag & Drop de Tareas (Board Kanban)
- El sistema debe exponer un endpoint para **mover una tarea** entre columnas y/o cambiar su posición dentro de una columna.
- El endpoint recibe: `taskId`, `targetColumnId`, `newPosition`.
- El backend debe recalcular las posiciones de las tareas afectadas.
- Este endpoint es consumido por la interfaz Kanban con drag & drop en el mobile.

### RF-12: CRUD de Etiquetas (Labels/Tags)
- Los miembros pueden **crear etiquetas** dentro de un proyecto.
- Cada etiqueta tiene: `name`, `color`.
- Las etiquetas se pueden **asignar** y **desasignar** de tareas (relación N:N).
- El PROJECT_ADMIN puede **editar** y **eliminar** etiquetas.

### RF-13: Filtrado y Búsqueda de Tareas
- Los miembros pueden filtrar tareas por: `assignee`, `priority`, `label`, `dueDate`, `status`.
- Los miembros pueden buscar tareas por `title` o `description` (búsqueda parcial).
- La API debe soportar paginación y ordenamiento.

### RF-14: Documentación de API (Swagger/OpenAPI)
- Todos los endpoints deben estar documentados con OpenAPI/Swagger.
- La documentación debe estar accesible en `/swagger-ui.html` y `/v3/api-docs`.

---

## 4. Requisitos No Funcionales

### RNF-01: Arquitectura Hexagonal
- El backend debe seguir arquitectura hexagonal (Ports & Adapters).
- El dominio NO depende de frameworks ni infraestructura.
- Separación clara: `domain`, `application` (use cases), `infrastructure` (adapters).

### RNF-02: Código Limpio
- Principios SOLID.
- DRY (Don't Repeat Yourself).
- Nombres descriptivos en inglés.
- Manejo consistente de excepciones con GlobalExceptionHandler.

### RNF-03: Seguridad
- Contraseñas cifradas con BCrypt.
- JWT firmado con HMAC-SHA256.
- CORS configurado.
- Validación de inputs con Bean Validation (`@Valid`).
- Protección contra mass assignment.

### RNF-04: Testing
- Pruebas unitarias de servicios/use cases con JUnit 5 + Mockito.
- Pruebas de integración de controladores con MockMvc.
- Cobertura mínima del dominio y application layer.

### RNF-05: Base de Datos
- PostgreSQL con JPA/Hibernate.
- Estrategia DDL: `hibernate.ddl-auto=update` (o Flyway para producción).
- Índices en campos frecuentes de búsqueda.

### RNF-06: Rendimiento
- Paginación en listados (Page/Pageable).
- Lazy loading por defecto en relaciones JPA.
- Evitar N+1 queries con `@EntityGraph` o `JOIN FETCH`.

---

## 5. Casos de Uso

### CU-01: Registrar Usuario
| Campo | Detalle |
|---|---|
| **Actor** | Usuario No Autenticado |
| **Precondición** | El email no está registrado |
| **Flujo principal** | 1. El usuario envía `POST /api/v1/auth/register` con datos. 2. El sistema valida los campos. 3. El sistema cifra la contraseña. 4. Se crea el usuario con rol MEMBER. 5. Se genera Access Token + Refresh Token. 6. Se retorna la respuesta con tokens. |
| **Flujo alternativo** | Si el email ya existe → Error 409 Conflict. Si los datos son inválidos → Error 400 Bad Request. |
| **Postcondición** | Usuario creado y autenticado. |

### CU-02: Iniciar Sesión
| Campo | Detalle |
|---|---|
| **Actor** | Usuario No Autenticado |
| **Precondición** | El usuario está registrado y activo |
| **Flujo principal** | 1. El usuario envía `POST /api/v1/auth/login` con email y password. 2. El sistema valida credenciales. 3. Se genera Access Token + Refresh Token. 4. Se retorna la respuesta. |
| **Flujo alternativo** | Credenciales inválidas → Error 401 Unauthorized. Usuario inactivo → Error 403 Forbidden. |
| **Postcondición** | Usuario autenticado con tokens válidos. |

### CU-03: Renovar Token
| Campo | Detalle |
|---|---|
| **Actor** | Usuario Autenticado |
| **Precondición** | Refresh Token válido y no revocado |
| **Flujo principal** | 1. El usuario envía `POST /api/v1/auth/refresh` con refresh token. 2. El sistema valida el token. 3. Se genera nuevo Access Token. 4. Se retorna la respuesta. |
| **Flujo alternativo** | Token inválido/expirado/revocado → Error 401 Unauthorized. |
| **Postcondición** | Nuevo Access Token generado. |

### CU-04: Cerrar Sesión
| Campo | Detalle |
|---|---|
| **Actor** | Usuario Autenticado |
| **Precondición** | Sesión activa |
| **Flujo principal** | 1. El usuario envía `POST /api/v1/auth/logout`. 2. Se revoca el Refresh Token. 3. Se confirma con 200 OK. |
| **Postcondición** | Refresh Token revocado, sesión cerrada. |

### CU-05: Crear Proyecto
| Campo | Detalle |
|---|---|
| **Actor** | Miembro (MEMBER+) |
| **Precondición** | Usuario autenticado |
| **Flujo principal** | 1. El usuario envía `POST /api/v1/projects` con nombre y descripción. 2. Se crea el proyecto con estado ACTIVE. 3. Se crea membresía automática con rol PROJECT_ADMIN. 4. Se crean columnas Kanban por defecto (TO_DO, IN_PROGRESS, IN_REVIEW, DONE). 5. Se retorna el proyecto creado. |
| **Postcondición** | Proyecto creado con columnas por defecto y creador como admin. |

### CU-06: Listar Proyectos del Usuario
| Campo | Detalle |
|---|---|
| **Actor** | Miembro (MEMBER+) |
| **Precondición** | Usuario autenticado |
| **Flujo principal** | 1. El usuario envía `GET /api/v1/projects`. 2. Se retornan los proyectos donde el usuario es miembro. 3. Para ADMIN, se retornan todos los proyectos. |
| **Postcondición** | Lista de proyectos paginada. |

### CU-07: Invitar Miembro al Proyecto
| Campo | Detalle |
|---|---|
| **Actor** | PROJECT_ADMIN |
| **Precondición** | El usuario a invitar existe y no es miembro del proyecto |
| **Flujo principal** | 1. Envía `POST /api/v1/projects/{id}/members` con userId y rol. 2. Se crea la membresía. 3. Se retorna confirmación. |
| **Flujo alternativo** | Usuario ya es miembro → Error 409. No es PROJECT_ADMIN → Error 403. |
| **Postcondición** | Nuevo miembro agregado al proyecto. |

### CU-08: Crear Tarea
| Campo | Detalle |
|---|---|
| **Actor** | Miembro del Proyecto |
| **Precondición** | Usuario es miembro del proyecto |
| **Flujo principal** | 1. Envía `POST /api/v1/projects/{projectId}/tasks` con datos de la tarea. 2. Se crea la tarea en la primera columna (TO_DO) por defecto. 3. Se calcula la posición (última de la columna). 4. Se retorna la tarea creada. |
| **Postcondición** | Tarea creada en la columna TO_DO. |

### CU-09: Mover Tarea (Drag & Drop)
| Campo | Detalle |
|---|---|
| **Actor** | Miembro del Proyecto |
| **Precondición** | La tarea y la columna destino existen en el mismo proyecto |
| **Flujo principal** | 1. Envía `PATCH /api/v1/projects/{projectId}/tasks/{taskId}/move` con `targetColumnId` y `newPosition`. 2. El sistema mueve la tarea a la nueva columna. 3. Se recalculan las posiciones de las tareas afectadas. 4. Se retorna la tarea actualizada con su nueva posición. |
| **Postcondición** | Tarea movida y posiciones recalculadas. |

### CU-10: Gestionar Etiquetas
| Campo | Detalle |
|---|---|
| **Actor** | Miembro del Proyecto (crear/asignar), PROJECT_ADMIN (editar/eliminar) |
| **Precondición** | Usuario es miembro del proyecto |
| **Flujo principal** | 1. CRUD de etiquetas: `POST/GET/PUT/DELETE /api/v1/projects/{projectId}/labels`. 2. Asignar etiqueta a tarea: `POST /api/v1/projects/{projectId}/tasks/{taskId}/labels/{labelId}`. 3. Desasignar: `DELETE /api/v1/projects/{projectId}/tasks/{taskId}/labels/{labelId}`. |
| **Postcondición** | Etiqueta creada/modificada/asignada. |

### CU-11: Filtrar y Buscar Tareas
| Campo | Detalle |
|---|---|
| **Actor** | Miembro del Proyecto |
| **Precondición** | Usuario es miembro del proyecto |
| **Flujo principal** | 1. Envía `GET /api/v1/projects/{projectId}/tasks?assigneeId=X&priority=HIGH&labelId=Y&search=texto&page=0&size=20&sort=dueDate,asc`. 2. El sistema aplica filtros y retorna resultados paginados. |
| **Postcondición** | Lista filtrada y paginada de tareas. |

### CU-12: Gestionar Roles de Usuario (Admin)
| Campo | Detalle |
|---|---|
| **Actor** | ADMIN |
| **Precondición** | Usuario autenticado con rol ADMIN |
| **Flujo principal** | 1. Listar usuarios: `GET /api/v1/admin/users`. 2. Cambiar rol: `PATCH /api/v1/admin/users/{id}/role`. 3. Desactivar usuario: `DELETE /api/v1/admin/users/{id}`. |
| **Postcondición** | Rol actualizado o usuario desactivado. |

---

## 6. Modelo de Datos (Entidades JPA)

```
┌───────────────┐     ┌──────────────────┐     ┌───────────────┐
│     User      │     │  ProjectMember   │     │    Project    │
├───────────────┤     ├──────────────────┤     ├───────────────┤
│ id (UUID)     │────<│ userId           │>────│ id (UUID)     │
│ firstName     │     │ projectId        │     │ name          │
│ lastName      │     │ role (ENUM)      │     │ description   │
│ email (UQ)    │     │ joinedAt         │     │ status (ENUM) │
│ password      │     └──────────────────┘     │ createdAt     │
│ role (ENUM)   │                               │ updatedAt     │
│ active        │                               └───────┬───────┘
│ createdAt     │                                       │
│ updatedAt     │                                       │
└───────────────┘                                       │
                                                        │
┌───────────────┐     ┌──────────────────┐     ┌───────┴───────┐
│ RefreshToken  │     │    TaskLabel     │     │  BoardColumn  │
├───────────────┤     ├──────────────────┤     ├───────────────┤
│ id (UUID)     │     │ taskId           │     │ id (UUID)     │
│ token (UQ)    │     │ labelId          │     │ projectId     │
│ userId        │     └──────────────────┘     │ name          │
│ expiresAt     │                               │ position      │
│ revoked       │            ┌──────────────┐  │ color         │
│ createdAt     │            │    Label     │  └───────┬───────┘
└───────────────┘            ├──────────────┤          │
                             │ id (UUID)    │          │
                             │ projectId    │  ┌───────┴───────┐
                             │ name         │  │     Task      │
                             │ color        │  ├───────────────┤
                             └──────────────┘  │ id (UUID)     │
                                               │ title         │
                                               │ description   │
                                               │ priority(ENUM)│
                                               │ columnId      │
                                               │ position      │
                                               │ dueDate       │
                                               │ assigneeId    │
                                               │ reporterId    │
                                               │ projectId     │
                                               │ createdAt     │
                                               │ updatedAt     │
                                               └───────────────┘
```

### Enums
- **GlobalRole**: `ADMIN`, `MEMBER`
- **ProjectRole**: `PROJECT_ADMIN`, `PROJECT_MEMBER`
- **ProjectStatus**: `ACTIVE`, `ARCHIVED`
- **TaskPriority**: `LOW`, `MEDIUM`, `HIGH`, `URGENT`

---

## 7. Estructura del Backend (Hexagonal)

```
src/main/java/com/taskflow/
├── domain/                          # 🔶 DOMINIO (sin dependencias externas)
│   ├── model/                       # Entidades de dominio
│   │   ├── User.java
│   │   ├── Project.java
│   │   ├── Task.java
│   │   ├── BoardColumn.java
│   │   ├── Label.java
│   │   ├── ProjectMember.java
│   │   └── RefreshToken.java
│   ├── enums/
│   │   ├── GlobalRole.java
│   │   ├── ProjectRole.java
│   │   ├── ProjectStatus.java
│   │   └── TaskPriority.java
│   ├── exception/                   # Excepciones de dominio
│   │   ├── DomainException.java
│   │   ├── ResourceNotFoundException.java
│   │   ├── DuplicateResourceException.java
│   │   ├── UnauthorizedException.java
│   │   └── ForbiddenException.java
│   └── port/                        # 🔌 PUERTOS (interfaces)
│       ├── in/                      # Puertos de entrada (use cases)
│       │   ├── AuthUseCase.java
│       │   ├── UserUseCase.java
│       │   ├── ProjectUseCase.java
│       │   ├── TaskUseCase.java
│       │   ├── BoardColumnUseCase.java
│       │   └── LabelUseCase.java
│       └── out/                     # Puertos de salida (repositorios)
│           ├── UserRepositoryPort.java
│           ├── ProjectRepositoryPort.java
│           ├── TaskRepositoryPort.java
│           ├── BoardColumnRepositoryPort.java
│           ├── LabelRepositoryPort.java
│           ├── ProjectMemberRepositoryPort.java
│           └── RefreshTokenRepositoryPort.java
│
├── application/                     # 🔷 APLICACIÓN (use cases impl)
│   ├── service/
│   │   ├── AuthService.java
│   │   ├── UserService.java
│   │   ├── ProjectService.java
│   │   ├── TaskService.java
│   │   ├── BoardColumnService.java
│   │   └── LabelService.java
│   └── dto/
│       ├── request/
│       │   ├── RegisterRequest.java
│       │   ├── LoginRequest.java
│       │   ├── CreateProjectRequest.java
│       │   ├── CreateTaskRequest.java
│       │   ├── MoveTaskRequest.java
│       │   └── ...
│       └── response/
│           ├── AuthResponse.java
│           ├── UserResponse.java
│           ├── ProjectResponse.java
│           ├── TaskResponse.java
│           └── ...
│
└── infrastructure/                  # 🔶 INFRAESTRUCTURA (adapters)
    ├── adapter/
    │   ├── in/                      # Adaptadores de entrada
    │   │   └── web/                 # REST Controllers
    │   │       ├── AuthController.java
    │   │       ├── UserController.java
    │   │       ├── ProjectController.java
    │   │       ├── TaskController.java
    │   │       ├── BoardColumnController.java
    │   │       ├── LabelController.java
    │   │       └── AdminController.java
    │   └── out/                     # Adaptadores de salida
    │       └── persistence/         # JPA Repositories
    │           ├── entity/          # Entidades JPA (@Entity)
    │           │   ├── UserEntity.java
    │           │   ├── ProjectEntity.java
    │           │   ├── TaskEntity.java
    │           │   ├── BoardColumnEntity.java
    │           │   ├── LabelEntity.java
    │           │   ├── ProjectMemberEntity.java
    │           │   └── RefreshTokenEntity.java
    │           ├── repository/      # Spring Data JPA Repos
    │           │   ├── JpaUserRepository.java
    │           │   ├── JpaProjectRepository.java
    │           │   ├── JpaTaskRepository.java
    │           │   └── ...
    │           ├── mapper/          # Entity <-> Domain mappers
    │           │   ├── UserMapper.java
    │           │   ├── ProjectMapper.java
    │           │   └── ...
    │           └── adapter/         # Port implementations
    │               ├── UserRepositoryAdapter.java
    │               ├── ProjectRepositoryAdapter.java
    │               └── ...
    ├── config/                      # Configuraciones
    │   ├── SecurityConfig.java
    │   ├── JwtConfig.java
    │   ├── CorsConfig.java
    │   ├── OpenApiConfig.java
    │   └── ApplicationConfig.java
    ├── security/                    # Seguridad JWT
    │   ├── JwtService.java
    │   ├── JwtAuthenticationFilter.java
    │   └── CustomUserDetailsService.java
    └── exception/                   # Manejo global de errores
        ├── GlobalExceptionHandler.java
        └── ErrorResponse.java
```

---

## 8. Endpoints API REST

### Auth (`/api/v1/auth`)
| Método | Endpoint | Descripción | Acceso |
|---|---|---|---|
| POST | `/register` | Registro de usuario | Público |
| POST | `/login` | Iniciar sesión | Público |
| POST | `/refresh` | Renovar Access Token | Público (con Refresh Token) |
| POST | `/logout` | Cerrar sesión | Autenticado |

### Users (`/api/v1/users`)
| Método | Endpoint | Descripción | Acceso |
|---|---|---|---|
| GET | `/me` | Perfil del usuario actual | Autenticado |
| PUT | `/me` | Actualizar perfil | Autenticado |
| PATCH | `/me/password` | Cambiar contraseña | Autenticado |

### Admin (`/api/v1/admin`)
| Método | Endpoint | Descripción | Acceso |
|---|---|---|---|
| GET | `/users` | Listar usuarios | ADMIN |
| PATCH | `/users/{id}/role` | Cambiar rol global | ADMIN |
| DELETE | `/users/{id}` | Desactivar usuario | ADMIN |

### Projects (`/api/v1/projects`)
| Método | Endpoint | Descripción | Acceso |
|---|---|---|---|
| POST | `/` | Crear proyecto | Autenticado |
| GET | `/` | Listar proyectos del usuario | Autenticado |
| GET | `/{id}` | Detalle del proyecto | Miembro |
| PUT | `/{id}` | Editar proyecto | PROJECT_ADMIN |
| DELETE | `/{id}` | Archivar proyecto | PROJECT_ADMIN |

### Project Members (`/api/v1/projects/{projectId}/members`)
| Método | Endpoint | Descripción | Acceso |
|---|---|---|---|
| POST | `/` | Agregar miembro | PROJECT_ADMIN |
| GET | `/` | Listar miembros | Miembro |
| PATCH | `/{memberId}/role` | Cambiar rol en proyecto | PROJECT_ADMIN |
| DELETE | `/{memberId}` | Remover miembro | PROJECT_ADMIN |

### Board Columns (`/api/v1/projects/{projectId}/columns`)
| Método | Endpoint | Descripción | Acceso |
|---|---|---|---|
| POST | `/` | Crear columna | PROJECT_ADMIN |
| GET | `/` | Listar columnas con tareas | Miembro |
| PUT | `/{id}` | Editar columna | PROJECT_ADMIN |
| DELETE | `/{id}` | Eliminar columna | PROJECT_ADMIN |
| PATCH | `/reorder` | Reordenar columnas | PROJECT_ADMIN |

### Tasks (`/api/v1/projects/{projectId}/tasks`)
| Método | Endpoint | Descripción | Acceso |
|---|---|---|---|
| POST | `/` | Crear tarea | Miembro |
| GET | `/` | Listar tareas (filtros + paginación) | Miembro |
| GET | `/{id}` | Detalle de tarea | Miembro |
| PUT | `/{id}` | Editar tarea | Miembro |
| DELETE | `/{id}` | Eliminar tarea | PROJECT_ADMIN / Reporter |
| PATCH | `/{id}/move` | Mover tarea (drag & drop) | Miembro |
| PATCH | `/{id}/assign` | Asignar tarea | Miembro |

### Labels (`/api/v1/projects/{projectId}/labels`)
| Método | Endpoint | Descripción | Acceso |
|---|---|---|---|
| POST | `/` | Crear etiqueta | Miembro |
| GET | `/` | Listar etiquetas | Miembro |
| PUT | `/{id}` | Editar etiqueta | PROJECT_ADMIN |
| DELETE | `/{id}` | Eliminar etiqueta | PROJECT_ADMIN |
| POST | `/tasks/{taskId}/labels/{labelId}` | Asignar etiqueta a tarea | Miembro |
| DELETE | `/tasks/{taskId}/labels/{labelId}` | Desasignar etiqueta | Miembro |

---

## 9. Patrones de Diseño Aplicados

| Patrón | Dónde se aplica |
|---|---|
| **Ports & Adapters (Hexagonal)** | Toda la arquitectura. Dominio aislado de infraestructura. |
| **Repository** | Puertos de salida (`*RepositoryPort`) con adaptadores JPA. |
| **DTO (Data Transfer Object)** | Request/Response DTOs separados de entidades de dominio. |
| **Mapper** | Conversión entre entidades de dominio ↔ entidades JPA ↔ DTOs. |
| **Strategy** | Filtrado dinámico de tareas con Specification pattern (JPA). |
| **Factory** | Creación de proyectos con columnas por defecto. |
| **Builder** | Construcción de tokens JWT y respuestas complejas. |
| **Observer/Event** | Eventos de dominio para acciones derivadas (ej: notificar al mover tarea). |
| **Template Method** | Base service con operaciones CRUD comunes. |

---

## 10. Reglas de Negocio Clave

1. **Solo los miembros del proyecto** pueden ver y manipular tareas del proyecto.
2. **Al crear un proyecto**, se crean 4 columnas Kanban por defecto.
3. **Al mover una tarea**, se recalculan las posiciones de todas las tareas en las columnas afectadas.
4. **Un usuario no puede eliminarse a sí mismo** como ADMIN.
5. **Al archivar un proyecto**, las tareas se mantienen pero no se pueden modificar.
6. **El Refresh Token se rota** en cada renovación para prevenir reutilización.
7. **Las etiquetas son únicas por nombre** dentro de un proyecto.
8. **La posición de las tareas** se gestiona con valores numéricos para facilitar reordenamiento.
