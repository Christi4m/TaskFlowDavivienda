# TaskFlow - Sistema de Gestión de Proyectos y Tareas

Prueba técnica Davivienda - Sistema colaborativo de gestión de proyectos tipo Kanban (Trello/Jira).

## 🏗️ Arquitectura

- **Frontend**: React Native + Expo + TypeScript (mobile)
- **Backend**: Java 17 + Spring Boot 3.x (arquitectura hexagonal)
- **Base de datos**: PostgreSQL
- **Autenticación**: JWT + Refresh Token
- **Contenedores**: Docker + Docker Compose

## 📋 Requisitos Previos

- Docker 20.x+
- Docker Compose 2.x+
- Java 17+ (para desarrollo local)
- Maven 3.8+ (para desarrollo local)

## 🚀 Inicio Rápido

### Opción 1: Con Docker Compose (Recomendado)

```bash
# Clonar el repositorio
git clone <repo-url>
cd Davivienda

# Iniciar todos los servicios
docker-compose up -d

# Ver logs
docker-compose logs -f backend

# Detener servicios
docker-compose down

# Detener y eliminar volúmenes (limpieza completa)
docker-compose down -v
```

El backend estará disponible en: `http://localhost:8080`

### Opción 2: Desarrollo Local (Backend)

```bash
cd backend

# Instalar dependencias
mvn clean install

# Ejecutar (requiere PostgreSQL corriendo)
mvn spring-boot:run

# O ejecutar con variables de entorno personalizadas
DB_HOST=localhost DB_USER=postgres DB_PASSWORD=password mvn spring-boot:run
```

## 📚 Documentación de API

Una vez iniciado el backend, accede a:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs

## 🧪 Endpoints Principales

### Autenticación

```bash
# Registro
POST /api/v1/auth/register
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "password": "password123"
}

# Login
POST /api/v1/auth/login
{
  "email": "john@example.com",
  "password": "password123"
}

# Refresh Token
POST /api/v1/auth/refresh
{
  "refreshToken": "<refresh-token>"
}

# Logout
POST /api/v1/auth/logout
Authorization: Bearer <access-token>
```

## 🏛️ Estructura del Proyecto

```
backend/
├── src/main/java/com/davivienda/taskflow/
│   ├── domain/                   # 🔶 Capa de dominio (sin dependencias)
│   │   ├── model/               # Modelos de dominio
│   │   ├── enums/               # Enumeraciones
│   │   ├── exception/           # Excepciones de dominio
│   │   └── port/                # Puertos (interfaces)
│   │       ├── in/             # Use cases (entrada)
│   │       └── out/            # Repositorios (salida)
│   ├── application/             # 🔷 Lógica de aplicación
│   │   ├── service/            # Servicios (implementan use cases)
│   │   └── dto/                # DTOs request/response
│   └── infrastructure/          # 🔶 Infraestructura
│       ├── adapter/
│       │   ├── in/web/         # Controllers REST
│       │   └── out/persistence/# Adaptadores JPA
│       ├── config/             # Configuraciones
│       ├── security/           # JWT & Security
│       └── exception/          # Manejo global de errores
```

## 🗄️ Modelo de Datos

### Entidades Principales

- **User**: Usuarios del sistema (ADMIN, MEMBER)
- **Project**: Proyectos colaborativos
- **ProjectMember**: Membresías de usuarios en proyectos (PROJECT_ADMIN, PROJECT_MEMBER)
- **BoardColumn**: Columnas del tablero Kanban (TO_DO, IN_PROGRESS, IN_REVIEW, DONE)
- **Task**: Tareas con prioridad, asignación y posición
- **Label**: Etiquetas para categorizar tareas
- **RefreshToken**: Tokens de refresco JWT

## 🔐 Seguridad

- Contraseñas cifradas con BCrypt
- JWT firmado con HMAC-SHA256
- Refresh Token con rotación
- Roles y permisos (RBAC)
- CORS configurado
- Sesiones stateless

## 🧪 Testing

```bash
# Ejecutar tests unitarios
mvn test

# Ejecutar con cobertura
mvn clean test jacoco:report

# Ver reporte en: target/site/jacoco/index.html
```

## 🔧 Variables de Entorno

| Variable | Descripción | Default |
|---|---|---|
| `DB_HOST` | Host de PostgreSQL | localhost |
| `DB_PORT` | Puerto de PostgreSQL | 5432 |
| `DB_NAME` | Nombre de la BD | taskflow |
| `DB_USER` | Usuario de la BD | taskflow_user |
| `DB_PASSWORD` | Contraseña de la BD | taskflow_pass |
| `JWT_SECRET` | Clave secreta JWT (mín 256 bits) | - |
| `JWT_ACCESS_EXPIRATION` | Expiración access token (ms) | 86400000 (24h) |
| `JWT_REFRESH_EXPIRATION` | Expiración refresh token (ms) | 604800000 (7d) |
| `PORT` | Puerto del backend | 8080 |
| `LOG_LEVEL` | Nivel de logging | INFO |

## 📝 Patrones Implementados

- ✅ Arquitectura Hexagonal (Ports & Adapters)
- ✅ Repository Pattern
- ✅ DTO Pattern
- ✅ Builder Pattern
- ✅ Strategy Pattern (Specification para filtros)
- ✅ Factory Pattern (creación de proyectos)
- ✅ SOLID Principles
- ✅ Clean Code

## 🎯 Funcionalidades Implementadas

### Autenticación y Autorización
- ✅ Registro de usuarios
- ✅ Login con JWT
- ✅ Refresh Token con rotación
- ✅ Logout (revocación de tokens)
- ✅ Roles globales (ADMIN, MEMBER)
- ✅ Roles por proyecto (PROJECT_ADMIN, PROJECT_MEMBER)

### Gestión de Proyectos
- ⏳ CRUD de proyectos
- ⏳ Gestión de miembros
- ⏳ Columnas Kanban personalizables

### Gestión de Tareas
- ⏳ CRUD de tareas
- ⏳ Drag & drop (mover entre columnas)
- ⏳ Asignación de tareas
- ⏳ Prioridades y fechas
- ⏳ Filtrado y búsqueda

### Gestión de Etiquetas
- ⏳ CRUD de etiquetas
- ⏳ Asignación a tareas

## 🐛 Troubleshooting

### Puerto 8080 ya en uso

```bash
# Cambiar puerto en docker-compose.yml
ports:
  - "8081:8080"  # Puerto externo:interno
```

### PostgreSQL no conecta

```bash
# Verificar que el contenedor esté corriendo
docker-compose ps

# Ver logs de PostgreSQL
docker-compose logs postgres

# Reiniciar servicios
docker-compose restart postgres backend
```

### Error de permisos en Maven

```bash
# Limpiar caché de Maven
mvn dependency:purge-local-repository

# Reconstruir imagen Docker
docker-compose build --no-cache backend
```

## 📦 Comandos Útiles

```bash
# Ver todos los contenedores
docker-compose ps

# Acceder a PostgreSQL
docker-compose exec postgres psql -U taskflow_user -d taskflow

# Reconstruir solo el backend
docker-compose up -d --build backend

# Ver logs en tiempo real
docker-compose logs -f

# Limpiar todo (contenedores + volúmenes + redes)
docker-compose down -v --remove-orphans
```

## 👤 Autor

Prueba técnica desarrollada para Davivienda

## 📄 Licencia

Este proyecto es privado y confidencial.
