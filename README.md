# TaskFlow — Sistema de Gestión de Proyectos y Tareas

> **Prueba técnica Davivienda** — Plataforma colaborativa tipo Kanban (estilo Trello/Jira) que permite a equipos organizar proyectos, gestionar tareas con drag & drop, y colaborar en tiempo real desde dispositivos móviles.

---

## 📑 Tabla de Contenidos

- [Descripción del Proyecto](#-descripción-del-proyecto)
- [Arquitectura General](#-arquitectura-general)
- [Stack Tecnológico](#-stack-tecnológico)
- [Modelo de Datos](#-modelo-de-datos)
- [Funcionalidades Implementadas](#-funcionalidades-implementadas)
- [Requisitos Previos](#-requisitos-previos)
- [Inicio Rápido](#-inicio-rápido)
- [Estructura del Repositorio](#-estructura-del-repositorio)
- [Documentación de API](#-documentación-de-api)
- [Pruebas](#-pruebas)
- [Decisiones Técnicas](#-decisiones-técnicas)
- [Documentación Adicional](#-documentación-adicional)

---

## 📋 Descripción del Proyecto

**TaskFlow** es una aplicación full-stack compuesta por:

| Componente | Tecnología | Descripción |
|------------|-----------|-------------|
| **Backend** | Java 17 + Spring Boot 3 | API REST con arquitectura hexagonal |
| **Frontend** | React Native + Expo + TypeScript | App móvil cross-platform (Android/iOS) |
| **Base de Datos** | PostgreSQL 16 | Persistencia relacional |
| **Infraestructura** | Docker + Docker Compose | Orquestación de servicios |

### Actores del Sistema

| Actor | Descripción |
|-------|-------------|
| **Usuario No Autenticado** | Solo puede registrarse o iniciar sesión |
| **Miembro (MEMBER)** | Gestiona tareas en proyectos asignados |
| **Admin de Proyecto (PROJECT_ADMIN)** | Administra miembros, columnas y configuración del proyecto |
| **Administrador (ADMIN)** | Gestión global de usuarios y todos los proyectos |

---

## 🏗️ Arquitectura General

```
┌─────────────────────────────────────────────────────────────────┐
│                       CLIENTE MÓVIL                              │
│            React Native + Expo + TypeScript                      │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌───────────────────┐  │
│  │  Login   │ │ Projects │ │  Kanban  │ │   Profile/Tasks   │  │
│  └──────────┘ └──────────┘ └──────────┘ └───────────────────┘  │
│         │           │            │               │               │
│         └───────────┴────────────┴───────────────┘               │
│                          Axios + React Query                     │
│                   (JWT Bearer Authentication)                    │
└──────────────────────────────┬──────────────────────────────────┘
                               │ HTTPS / REST
                               ▼
┌──────────────────────────────────────────────────────────────────┐
│                        BACKEND API                               │
│                 Java 17 + Spring Boot 3.x                        │
│  ┌────────────────────────────────────────────────────────────┐  │
│  │  Infrastructure Layer (Controllers, Security, JPA)         │  │
│  ├────────────────────────────────────────────────────────────┤  │
│  │  Application Layer (Services, DTOs, Mappers)               │  │
│  ├────────────────────────────────────────────────────────────┤  │
│  │  Domain Layer (Models, Enums, Ports, Exceptions)           │  │
│  └────────────────────────────────────────────────────────────┘  │
│              Arquitectura Hexagonal (Ports & Adapters)            │
└──────────────────────────────┬──────────────────────────────────┘
                               │ JDBC
                               ▼
┌──────────────────────────────────────────────────────────────────┐
│                      BASE DE DATOS                               │
│               PostgreSQL 16 (Docker)                             │
│     Users | Projects | Tasks | Columns | Labels | Tokens        │
└──────────────────────────────────────────────────────────────────┘
```

---

## 🚀 Stack Tecnológico

### Backend
| Tecnología | Versión | Propósito |
|-----------|---------|-----------|
| Java | 17 | Lenguaje de programación |
| Spring Boot | 3.2.x | Framework principal |
| Spring Security 6 | 6.x | Autenticación y autorización |
| Spring Data JPA | 3.x | Persistencia ORM |
| JWT (JJWT) | 0.12.x | Tokens de autenticación stateless |
| PostgreSQL | 16 | Base de datos relacional |
| Lombok | - | Reducción de boilerplate |
| JUnit 5 + Mockito | - | Testing unitario |
| Docker | Multi-stage | Contenedorización optimizada |

### Frontend
| Tecnología | Versión | Propósito |
|-----------|---------|-----------|
| React Native | 0.81.5 | Framework mobile cross-platform |
| Expo SDK | 54 | Toolchain y módulos nativos |
| TypeScript | 5.9 | Tipado estático |
| Expo Router | 6.x | Navegación file-based |
| TanStack React Query | 5.x | Cache y estado del servidor |
| Axios | 1.7 | Cliente HTTP con interceptores |
| Expo Secure Store | 15.x | Almacenamiento cifrado de tokens |
| React Native Reanimated | 4.1 | Animaciones de alto rendimiento |
| React Native Gesture Handler | 2.28 | Gestos para drag & drop |
| Zustand | 5.x | Estado global ligero |

### Infraestructura
| Tecnología | Propósito |
|-----------|-----------|
| Docker + Docker Compose | Orquestación de servicios |
| PostgreSQL 16 Alpine | Base de datos con healthcheck |
| Multi-stage Dockerfile | Imagen optimizada (~200MB) |

---

## 🗄️ Modelo de Datos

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
└───────────────┘            │    Label     │  └───────┬───────┘
                             ├──────────────┤          │
                             │ id (UUID)    │  ┌───────┴───────┐
                             │ projectId    │  │     Task      │
                             │ name         │  ├───────────────┤
                             │ color        │  │ id (UUID)     │
                             └──────────────┘  │ title         │
                                               │ description   │
                                               │ priority(ENUM)│
                                               │ columnId      │
                                               │ position      │
                                               │ dueDate       │
                                               │ assigneeId    │
                                               │ reporterId    │
                                               │ projectId     │
                                               └───────────────┘
```

**7 entidades** — User, Project, ProjectMember, BoardColumn, Task, Label, RefreshToken
**4 enums** — GlobalRole, ProjectRole, ProjectStatus, TaskPriority

---

## ✅ Funcionalidades Implementadas

### Autenticación y Seguridad
- ✅ Registro de usuarios con validación y BCrypt
- ✅ Login con JWT (Access Token 24h + Refresh Token 7d)
- ✅ Refresh token con rotación automática
- ✅ Logout con revocación de tokens
- ✅ Roles globales (ADMIN, MEMBER) y por proyecto (PROJECT_ADMIN, PROJECT_MEMBER)
- ✅ Guards de ruta en el frontend (AuthGuard, PermissionsGuard)
- ✅ Almacenamiento cifrado de tokens (Expo Secure Store)

### Gestión de Proyectos
- ✅ CRUD completo de proyectos
- ✅ Gestión de miembros (invitar, remover, cambiar rol)
- ✅ Archivado de proyectos
- ✅ Creación automática de 4 columnas Kanban (TO_DO, IN_PROGRESS, IN_REVIEW, DONE)

### Tablero Kanban
- ✅ Columnas personalizables (crear, editar, eliminar, reordenar)
- ✅ Tareas con prioridad (LOW, MEDIUM, HIGH, URGENT)
- ✅ Drag & drop de tareas entre columnas
- ✅ Recálculo automático de posiciones
- ✅ Asignación de tareas a miembros

### Etiquetas y Filtros
- ✅ CRUD de etiquetas con colores personalizados
- ✅ Asignación de etiquetas a tareas (N:N)
- ✅ Filtrado por asignado, prioridad, etiqueta, fecha
- ✅ Búsqueda por título/descripción
- ✅ Paginación y ordenamiento

### Frontend Mobile
- ✅ App nativa cross-platform (Android/iOS)
- ✅ Navegación file-based con Expo Router (tabs + stack)
- ✅ Sistema de diseño propio (theme, colores, tipografía)
- ✅ Componentes reutilizables (Button, Input, Dialog, Toast, Loader, SearchField)
- ✅ Interceptores HTTP con renovación automática de tokens
- ✅ New Architecture habilitada (JSI + Fabric + TurboModules)

---

## 📋 Requisitos Previos

| Requisito | Para qué |
|-----------|----------|
| Docker 20.x+ y Docker Compose 2.x+ | Backend + PostgreSQL |
| Node.js 18+ y Yarn/npm | Frontend React Native |
| Expo CLI (`npx expo`) | Ejecutar la app mobile |
| Android Studio / Emulador o dispositivo físico | Probar la app |
| Java 17+ y Maven 3.8+ | Desarrollo local del backend (opcional) |

---

## 🚀 Inicio Rápido

### 1. Clonar el repositorio

```bash
git clone <repo-url>
cd Davivienda
```

### 2. Levantar el Backend + PostgreSQL

```bash
# Iniciar todos los servicios con Docker
docker-compose up -d

# Verificar que estén corriendo
docker-compose ps

# Ver logs del backend
docker-compose logs -f backend
```

El backend estará en: **http://localhost:8080**
Swagger UI: **http://localhost:8080/swagger-ui.html**

### 3. Levantar el Frontend

```bash
cd front

# Instalar dependencias
yarn install

# Iniciar Expo
npx expo start

# O directamente para Android
npx expo start --android
```

### 4. Verificar el sistema

```bash
# Health check del backend
curl http://localhost:8080/actuator/health

# Probar registro
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Test",
    "lastName": "User",
    "email": "test@taskflow.com",
    "password": "password123"
  }'
```

### Comandos útiles

```bash
# Detener todos los servicios
docker-compose down

# Detener y limpiar volúmenes (reset BD)
docker-compose down -v

# Reconstruir el backend
docker-compose up -d --build backend

# Acceder a PostgreSQL directamente
docker-compose exec postgres psql -U taskflow_user -d taskflow

# Ejecutar tests del backend
cd backend && mvn test
```

---

## 📁 Estructura del Repositorio

```
Davivienda/
├── backend/                          # 🔧 API REST (Spring Boot 3)
│   ├── src/main/java/.../taskflow/
│   │   ├── domain/                   #    Modelos, Enums, Ports, Excepciones
│   │   ├── application/              #    Servicios, DTOs, Mappers
│   │   └── infrastructure/           #    Controllers, JPA, Security, Config
│   ├── src/test/                     #    59 pruebas unitarias
│   ├── Dockerfile                    #    Multi-stage build
│   ├── pom.xml                       #    Dependencias Maven
│   └── README.md                     #    Documentación del backend
│
├── front/                            # 📱 App Móvil (React Native + Expo)
│   ├── app/                          #    Pantallas (Expo Router file-based)
│   │   ├── (auth)/                   #    Login, Register
│   │   └── (app)/                    #    Projects, Kanban, Profile
│   ├── src/
│   │   ├── services/                 #    Servicios API (Axios)
│   │   ├── hooks/                    #    Custom hooks (useAuth, useLoading)
│   │   ├── contexts/                 #    Providers (Auth, Loading)
│   │   ├── guards/                   #    AuthGuard, PermissionsGuard
│   │   ├── components/               #    UI reutilizable
│   │   ├── models/                   #    Tipos TypeScript
│   │   ├── theme/                    #    Colores, tipografía
│   │   └── utils/                    #    Storage, session handler
│   ├── package.json
│   └── README.md                     #    Documentación del frontend
│
├── postman/                          # 📬 Colección Postman
│   ├── TaskFlow-API.postman_collection.json
│   ├── TaskFlow-Environment.postman_environment.json
│   └── README.md
│
├── docs/                             # 📚 Documentación
│   ├── REQUIREMENTS.md               #    Requisitos funcionales y no funcionales
│   └── PRUEBAS_UNITARIAS.md          #    Documentación de pruebas
│
├── sustentacion/                     # 🎓 Material de sustentación
│   ├── FRONTEND.md                   #    Guía de sustentación del frontend
│   └── README.md                     #    Índice de sustentación
│
├── docker-compose.yml                # 🐳 Orquestación de servicios
└── README.md                         # 📖 Este archivo
```

---

## 📡 Documentación de API

### Swagger / OpenAPI

Con el backend corriendo:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs

### Endpoints Principales (34 endpoints)

| Módulo | Método | Endpoint | Descripción |
|--------|--------|----------|-------------|
| **Auth** | POST | `/api/auth/register` | Registro de usuario |
| | POST | `/api/auth/login` | Inicio de sesión |
| | POST | `/api/auth/refresh` | Renovar access token |
| | POST | `/api/auth/logout` | Cerrar sesión |
| | GET | `/api/auth/me` | Perfil del usuario actual |
| **Projects** | POST | `/api/projects` | Crear proyecto |
| | GET | `/api/projects` | Listar proyectos del usuario |
| | GET | `/api/projects/{id}` | Detalle del proyecto |
| | PUT | `/api/projects/{id}` | Actualizar proyecto |
| | DELETE | `/api/projects/{id}/archive` | Archivar proyecto |
| **Members** | POST | `/api/projects/{id}/members` | Agregar miembro |
| | GET | `/api/projects/{id}/members` | Listar miembros |
| | PUT | `/api/projects/{id}/members/{userId}` | Cambiar rol |
| | DELETE | `/api/projects/{id}/members/{userId}` | Remover miembro |
| **Columns** | POST | `/api/projects/{id}/columns` | Crear columna |
| | GET | `/api/projects/{id}/columns` | Listar columnas con tareas |
| | PUT | `/api/columns/{id}` | Editar columna |
| | DELETE | `/api/columns/{id}` | Eliminar columna |
| **Tasks** | POST | `/api/projects/{id}/tasks` | Crear tarea |
| | GET | `/api/projects/{id}/tasks` | Listar tareas (filtros + paginación) |
| | GET | `/api/projects/{id}/tasks/{taskId}` | Detalle de tarea |
| | PUT | `/api/projects/{id}/tasks/{taskId}` | Editar tarea |
| | DELETE | `/api/projects/{id}/tasks/{taskId}` | Eliminar tarea |
| | POST | `/api/projects/{id}/tasks/{taskId}/move` | Mover tarea (drag & drop) |
| **Labels** | POST | `/api/projects/{id}/labels` | Crear etiqueta |
| | GET | `/api/projects/{id}/labels` | Listar etiquetas |
| | PUT | `/api/labels/{id}` | Editar etiqueta |
| | DELETE | `/api/labels/{id}` | Eliminar etiqueta |

### Colección Postman

34 endpoints documentados con 68 aserciones automáticas.

```bash
# Importar en Postman: Archivo → Import → postman/TaskFlow-API.postman_collection.json

# Ejecutar con Newman (CLI)
npm install -g newman
newman run postman/TaskFlow-API.postman_collection.json \
  -e postman/TaskFlow-Environment.postman_environment.json
```

---

## 🧪 Pruebas

### Pruebas Unitarias (Backend)

**59 tests** con **100% de cobertura** en la capa de servicios.

| Servicio | Tests | Cobertura |
|----------|-------|-----------|
| AuthService | 18 | 100% |
| ProjectService | 20 | 100% |
| TaskService | 21 | 100% |
| **TOTAL** | **59** | **100%** |

**Tecnologías**: JUnit 5, Mockito, AssertJ, `@Nested`, `@DisplayName`

```bash
cd backend

# Ejecutar todos los tests
mvn test

# Test específico
mvn test -Dtest="AuthServiceTest"

# Con reporte de cobertura
mvn test jacoco:report
```

### Pruebas de Integración (Postman)

**34 endpoints** con **68 aserciones** automáticas ejecutables con Collection Runner o Newman.

---

## 💡 Decisiones Técnicas

### ¿Por qué Arquitectura Hexagonal?

La arquitectura hexagonal (Ports & Adapters) se eligió para:
- **Independencia de frameworks**: el dominio no conoce Spring, JPA ni ningún framework
- **Testabilidad**: los servicios se prueban con mocks sin necesidad de levantar infraestructura
- **Mantenibilidad**: cambiar de PostgreSQL a MongoDB requiere solo implementar nuevos adaptadores
- **Separación de responsabilidades**: cada capa tiene una responsabilidad clara

### ¿Por qué React Native + Expo?

- **Un solo código** para Android e iOS, reduciendo costo y tiempo de desarrollo
- **Expo SDK 54** proporciona módulos nativos preconfigurados (SecureStore, SplashScreen)
- **Expo Router** ofrece navegación file-based (similar a Next.js para mobile)
- **New Architecture** habilitada para máximo rendimiento (JSI, Fabric, TurboModules)
- Ecosistema maduro con React Query, Reanimated, Gesture Handler

### ¿Por qué JWT con Refresh Token?

- **Stateless**: no se almacena sesión en el servidor, escalable horizontalmente
- **Refresh Token con rotación**: seguridad contra reutilización de tokens robados
- **Almacenamiento cifrado**: tokens guardados con Expo Secure Store (Keychain iOS / KeyStore Android)

### ¿Por qué Docker Compose?

- **Reproducibilidad**: `docker-compose up -d` levanta todo el entorno consistentemente
- **Aislamiento**: cada servicio en su contenedor
- **Healthchecks**: el backend espera a que PostgreSQL esté listo antes de arrancar
- **Multi-stage build**: imagen del backend optimizada (~200MB)

---

## 📝 Patrones de Diseño Aplicados

| Patrón | Dónde se aplica |
|--------|----------------|
| **Hexagonal (Ports & Adapters)** | Toda la arquitectura backend |
| **Repository** | Puertos de salida (`*RepositoryPort`) con adaptadores JPA |
| **DTO (Data Transfer Object)** | Request/Response separados de entidades de dominio |
| **Mapper** | Conversión Domain ↔ JPA Entity ↔ DTO |
| **Strategy (Specification)** | Filtrado dinámico de tareas con JPA Specifications |
| **Factory** | Creación de proyectos con columnas por defecto |
| **Builder** | Construcción de tokens JWT y respuestas complejas |
| **Provider Pattern** | React Context para Auth y Loading global |
| **Custom Hooks** | Encapsulación de lógica reutilizable en el frontend |
| **Guard Pattern** | Protección de rutas con AuthGuard y PermissionsGuard |
| **Interceptor** | Renovación automática de tokens en Axios |
| **Barrel Exports** | index.ts para importaciones limpias |

---

## 📚 Documentación Adicional

| Documento | Descripción |
|-----------|-------------|
| [backend/README.md](backend/README.md) | Arquitectura, endpoints, configuración y testing del backend |
| [front/README.md](front/README.md) | Arquitectura, pantallas, navegación y componentes del frontend |
| [docs/REQUIREMENTS.md](docs/REQUIREMENTS.md) | Requisitos funcionales y no funcionales completos |
| [docs/PRUEBAS_UNITARIAS.md](docs/PRUEBAS_UNITARIAS.md) | Documentación detallada de las 59 pruebas unitarias |
| [postman/README.md](postman/README.md) | Guía de uso de la colección Postman |
| [sustentacion/FRONTEND.md](sustentacion/FRONTEND.md) | Material de sustentación del frontend |

---

## 👤 Autor

Prueba técnica desarrollada para **Davivienda**.

## 📄 Licencia

Este proyecto es privado y confidencial.
