# TaskFlow Frontend — App Móvil con React Native + Expo

> Aplicación móvil cross-platform (Android/iOS) para gestión de proyectos tipo Kanban, construida con **React Native 0.81**, **Expo SDK 54** y **TypeScript 5.9**.

---

## 📑 Tabla de Contenidos

- [Stack Tecnológico](#-stack-tecnológico)
- [Arquitectura del Proyecto](#-arquitectura-del-proyecto)
- [Navegación](#-navegación)
- [Gestión de Estado](#-gestión-de-estado)
- [Autenticación y Seguridad](#-autenticación-y-seguridad)
- [Consumo de API](#-consumo-de-api)
- [Componentes Reutilizables](#-componentes-reutilizables)
- [Sistema de Diseño](#-sistema-de-diseño)
- [Pantallas Principales](#-pantallas-principales)
- [Patrones de Diseño](#-patrones-de-diseño)
- [Ejecución](#-ejecución)

---

## 🚀 Stack Tecnológico

| Tecnología | Versión | Propósito |
|-----------|---------|-----------|
| **React Native** | 0.81.5 | Framework mobile cross-platform |
| **Expo** | SDK 54 | Toolchain, build system y módulos nativos |
| **TypeScript** | 5.9 | Tipado estático y seguridad en tiempo de desarrollo |
| **Expo Router** | 6.x | Navegación file-based (similar a Next.js) |
| **TanStack React Query** | 5.x | Cache, estado del servidor y sincronización |
| **Axios** | 1.7 | Cliente HTTP con interceptores |
| **Zustand** | 5.x | Estado global ligero |
| **Expo Secure Store** | 15.x | Almacenamiento cifrado (tokens JWT) |
| **React Native Reanimated** | 4.1 | Animaciones de alto rendimiento en UI thread |
| **React Native Gesture Handler** | 2.28 | Gestos avanzados (drag & drop del Kanban) |
| **dayjs** | 1.11 | Manejo de fechas |
| **jwt-decode** | 4.x | Decodificación de JWT sin verificación |

### ¿Por qué estas tecnologías?

- **React Native + Expo**: Un solo código para Android e iOS. Expo simplifica el acceso a módulos nativos sin configurar Xcode/Android Studio.
- **TypeScript**: Detecta errores en tiempo de escritura, no en ejecución. Mejora la mantenibilidad.
- **Expo Router**: Navegación basada en archivos — crear un archivo crea automáticamente una ruta.
- **React Query**: Elimina la necesidad de gestionar manualmente loading/error/cache para peticiones HTTP.
- **Expo Secure Store**: Almacena tokens con cifrado nativo (Keychain iOS / KeyStore Android).

### New Architecture (habilitada)

La app usa la **New Architecture** de React Native (`"newArchEnabled": true`):
- **JSI (JavaScript Interface)**: Comunicación síncrona con módulos nativos, sin bridge asíncrono
- **Fabric**: Nuevo renderer nativo más rápido
- **TurboModules**: Carga lazy de módulos nativos

---

## 🏗️ Arquitectura del Proyecto

### Estructura de Carpetas

```
front/
├── app/                              # 🧭 Rutas (Expo Router — file-based)
│   ├── _layout.tsx                   # Layout raíz: providers globales
│   ├── index.tsx                     # Redirect raíz (verifica auth)
│   │
│   ├── (auth)/                       # 🔓 Grupo PÚBLICO (no requiere auth)
│   │   ├── _layout.tsx               #   Layout con AuthLayout
│   │   ├── login.tsx                 #   Pantalla de login
│   │   └── register.tsx              #   Pantalla de registro
│   │
│   └── (app)/                        # 🔒 Grupo PROTEGIDO (requiere auth)
│       ├── _layout.tsx               #   AuthGuard + AppLayout
│       ├── (tabs)/                   #   Navegación por tabs
│       │   ├── _layout.tsx           #   Configuración del tab bar
│       │   ├── projects.tsx          #   Lista de proyectos
│       │   └── profile.tsx           #   Perfil del usuario
│       └── project/
│           └── [id]/                 #   Ruta dinámica por proyecto
│               ├── _layout.tsx       #   Layout del proyecto
│               ├── index.tsx         #   Detalle del proyecto
│               └── kanban.tsx        #   Tablero Kanban (drag & drop)
│
├── src/
│   ├── services/                     # 🌐 Servicios API (Axios)
│   │   ├── config/
│   │   │   └── axios.config.ts       #   Base URL, interceptores, refresh automático
│   │   ├── auth.service.ts           #   Login, registro, logout, refresh
│   │   ├── project.service.ts        #   CRUD de proyectos + miembros
│   │   ├── task.service.ts           #   CRUD de tareas + move + assign
│   │   ├── user.service.ts           #   Perfil de usuario
│   │   └── index.ts                  #   Barrel export
│   │
│   ├── hooks/                        # 🪝 Custom Hooks
│   │   ├── useAuth.ts                #   Acceso al contexto de autenticación
│   │   ├── useLoading.ts             #   Acceso al estado de carga global
│   │   └── index.ts
│   │
│   ├── contexts/                     # 🔄 React Context + Providers
│   │   └── providers/
│   │       ├── AuthProvider.tsx       #   Estado de auth (user, tokens, login/logout)
│   │       └── LoadingProvider.tsx    #   Estado de carga global
│   │
│   ├── guards/                       # 🛡️ Guards de Navegación
│   │   ├── AuthGuard.tsx             #   Redirige a login si no autenticado
│   │   ├── PermissionsGuard.tsx      #   Controla acceso por rol
│   │   └── index.ts
│   │
│   ├── components/                   # 🧩 Componentes Reutilizables
│   │   ├── Button/Button.tsx         #   Botón personalizado
│   │   ├── Input/Input.tsx           #   Campo de entrada con validación
│   │   ├── Dialog/Dialog.tsx         #   Modal/diálogo
│   │   ├── Toast/Toast.tsx           #   Notificaciones emergentes
│   │   ├── Loader/
│   │   │   ├── Loader.tsx            #   Spinner de carga
│   │   │   └── LoadingHandler.tsx    #   Overlay de carga global
│   │   ├── SearchField/SearchField.tsx  # Barra de búsqueda
│   │   └── index.ts
│   │
│   ├── models/                       # 📦 Tipos TypeScript
│   │   ├── auth.model.ts             #   LoginRequest, AuthResponse, etc.
│   │   ├── project.model.ts          #   Project, CreateProjectRequest, etc.
│   │   ├── task.model.ts             #   Task, MoveTaskRequest, etc.
│   │   ├── user.model.ts             #   User, UpdateProfileRequest, etc.
│   │   ├── ui.model.ts               #   LoadingState, ToastConfig, etc.
│   │   └── index.ts
│   │
│   ├── theme/                        # 🎨 Sistema de Diseño
│   │   ├── colors.ts                 #   Paleta de colores
│   │   ├── typography.ts             #   Fuentes y tamaños
│   │   └── index.ts
│   │
│   ├── config/                       # ⚙️ Configuración
│   │   ├── env.ts                    #   Variables de entorno (API URL)
│   │   └── menu.config.ts            #   Configuración del menú/tabs
│   │
│   ├── layouts/                      # 📐 Layouts Compartidos
│   │   ├── AppLayout.tsx             #   Layout para usuario autenticado
│   │   ├── AuthLayout.tsx            #   Layout para pantallas de auth
│   │   └── index.ts
│   │
│   └── utils/                        # 🔧 Utilidades
│       ├── storage.ts                #   Abstracción de SecureStore
│       ├── session.handler.ts        #   Persistencia y restauración de sesión
│       ├── loading.util.ts           #   Utilidades de loading
│       └── index.ts
│
├── assets/                           # 🖼️ Recursos estáticos
├── app.json                          # Configuración de Expo
├── package.json                      # Dependencias (yarn)
└── tsconfig.json                     # Configuración de TypeScript
```

### Principios Arquitectónicos

| Principio | Implementación |
|-----------|----------------|
| **Separación de responsabilidades** | `app/` solo rutas, `src/` toda la lógica |
| **Feature-oriented** | Servicios, modelos y hooks separados por dominio |
| **Barrel exports** | `index.ts` en cada carpeta para imports limpios |
| **Tipo seguro** | TypeScript estricto en todo el proyecto |
| **Composición** | Providers, guards y layouts componibles |

---

## 🧭 Navegación

### Expo Router (File-Based Routing)

La estructura de archivos en `app/` define automáticamente las rutas:

```
app/
├── index.tsx          →  /              (redirect)
├── (auth)/
│   ├── login.tsx      →  /login
│   └── register.tsx   →  /register
└── (app)/
    ├── (tabs)/
    │   ├── projects.tsx →  /projects   (tab)
    │   └── profile.tsx  →  /profile    (tab)
    └── project/
        └── [id]/
            ├── index.tsx →  /project/:id
            └── kanban.tsx → /project/:id/kanban
```

### Grupos de Rutas

| Grupo | Prefijo | Auth | Descripción |
|-------|---------|------|-------------|
| `(auth)` | — | ❌ | Login y registro (público) |
| `(app)` | — | ✅ | Todo el contenido protegido |
| `(tabs)` | — | ✅ | Navegación principal por tabs |

### Flujo de Navegación

```
App inicia
    │
    ▼
index.tsx (verifica token)
    │
    ├── Token válido → (app)/(tabs)/projects
    │
    └── Sin token   → (auth)/login
                          │
                          ├── Login exitoso → (app)/(tabs)/projects
                          └── Ir a registro → (auth)/register
                                                  │
                                                  └── Registro exitoso → (app)/(tabs)/projects
```

---

## 🔄 Gestión de Estado

### Capas de Estado

| Capa | Tecnología | Qué gestiona |
|------|-----------|-------------|
| **Estado del servidor** | React Query | Proyectos, tareas, etiquetas (cache + sync) |
| **Estado de autenticación** | React Context (AuthProvider) | User, tokens, isAuthenticated |
| **Estado global UI** | React Context (LoadingProvider) | Loading overlay, toasts |
| **Estado local** | React `useState` | Forms, modals, inputs |
| **Estado global** | Zustand (disponible) | Estado compartido complejo si necesario |

### React Query — Estado del Servidor

```typescript
// Ejemplo: listar proyectos con cache automático
const { data, isLoading, error } = useQuery({
  queryKey: ['projects'],
  queryFn: () => projectService.getProjects()
});

// Ejemplo: crear proyecto con invalidación de cache
const mutation = useMutation({
  mutationFn: projectService.createProject,
  onSuccess: () => queryClient.invalidateQueries({ queryKey: ['projects'] })
});
```

**Ventajas**:
- Cache automático (evita peticiones repetidas)
- Background refetching (datos siempre actualizados)
- Optimistic updates (UI responde inmediatamente)
- Retry automático en fallos de red

### AuthProvider — Estado de Autenticación

```typescript
// Acceso al estado de auth desde cualquier componente
const { user, isAuthenticated, login, logout } = useAuth();
```

El AuthProvider gestiona:
- Login/Logout/Register
- Almacenamiento seguro de tokens (SecureStore)
- Restauración de sesión al abrir la app
- Decodificación de JWT para obtener datos del usuario

---

## 🔐 Autenticación y Seguridad

### Flujo Completo

```
1. Login → auth.service.login(email, password)
2. Backend retorna { accessToken, refreshToken }
3. Tokens se guardan en Expo Secure Store (cifrado nativo)
4. Axios interceptor agrega "Authorization: Bearer {token}" automáticamente
5. Si recibe 401 → interceptor intenta refresh automáticamente
6. Si refresh falla → logout + redirect a login
```

### Almacenamiento Seguro

| Método | Plataforma | Seguridad |
|--------|-----------|-----------|
| **Expo Secure Store** | iOS | Keychain (cifrado hardware) |
| | Android | KeyStore (cifrado hardware) |
| **AsyncStorage** | ❌ No usado | Texto plano sin cifrar |

### Guards de Navegación

| Guard | Ubicación | Función |
|-------|-----------|---------|
| **AuthGuard** | `(app)/_layout.tsx` | Redirige a `/login` si no autenticado |
| **PermissionsGuard** | Componentes específicos | Oculta/muestra según rol del usuario |

### Interceptor de Axios

El interceptor en `axios.config.ts`:
1. Inyecta el `Authorization: Bearer` header en cada request
2. Captura respuestas 401 (token expirado)
3. Intenta renovar el token automáticamente con refresh
4. Re-ejecuta la petición original
5. Si falla el refresh → cierra sesión

---

## 🌐 Consumo de API

### Servicios

| Servicio | Archivo | Endpoints |
|----------|---------|-----------|
| **AuthService** | `auth.service.ts` | register, login, refresh, logout, getMe |
| **ProjectService** | `project.service.ts` | CRUD proyectos + miembros + columnas |
| **TaskService** | `task.service.ts` | CRUD tareas + move + assign + labels |
| **UserService** | `user.service.ts` | Perfil, actualizar datos |

### Configuración de Axios

```typescript
// axios.config.ts
const api = axios.create({
  baseURL: ENV.API_URL,  // http://localhost:8080
  timeout: 10000,
  headers: { 'Content-Type': 'application/json' }
});

// Interceptor: inyectar token
api.interceptors.request.use(async (config) => {
  const token = await SecureStore.getItemAsync('accessToken');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

// Interceptor: refresh automático en 401
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    if (error.response?.status === 401) {
      // Intentar refresh...
    }
    return Promise.reject(error);
  }
);
```

---

## 🧩 Componentes Reutilizables

| Componente | Descripción | Props principales |
|-----------|-------------|-------------------|
| **Button** | Botón con variantes (primary, secondary, outline) | `title`, `variant`, `onPress`, `loading`, `disabled` |
| **Input** | Campo de texto con label, error y validación | `label`, `value`, `onChangeText`, `error`, `secureTextEntry` |
| **Dialog** | Modal con título, contenido y acciones | `visible`, `title`, `onClose`, `onConfirm` |
| **Toast** | Notificación emergente temporal | `message`, `type` (success, error, warning) |
| **Loader** | Spinner de carga animado | `size`, `color` |
| **LoadingHandler** | Overlay de carga global (cubre toda la pantalla) | Conectado a LoadingProvider |
| **SearchField** | Barra de búsqueda con debounce | `value`, `onChangeText`, `placeholder` |

Todos los componentes:
- Tienen **tipado TypeScript** estricto
- Usan la **paleta de colores** del theme
- Son **accesibles** (props de accesibilidad)
- Se exportan desde `index.ts` (barrel export)

---

## 🎨 Sistema de Diseño

### Paleta de Colores

Definida en `theme/colors.ts`, con colores para:
- **Primarios**: Azul oscuro (marca Davivienda)
- **Semánticos**: Success (verde), Error (rojo), Warning (amarillo)
- **Neutrales**: Grises para texto, bordes, fondos
- **Prioridades**: Colores por nivel de prioridad de tarea

### Tipografía

Definida en `theme/typography.ts`:
- Tamaños: xs, sm, md, lg, xl, 2xl
- Pesos: regular, medium, semibold, bold
- Line heights consistentes

### Layouts

| Layout | Uso | Características |
|--------|-----|----------------|
| **AuthLayout** | Login, Register | Centrado, logo, fondo limpio |
| **AppLayout** | Todo el contenido autenticado | Header, safe area, scroll |

---

## 📱 Pantallas Principales

### 1. Login (`(auth)/login.tsx`)
- Formulario con email y contraseña
- Validación de campos
- Indicador de carga durante autenticación
- Link a registro

### 2. Registro (`(auth)/register.tsx`)
- Formulario completo (nombre, apellido, email, contraseña)
- Validación en tiempo real
- Auto-login tras registro exitoso

### 3. Lista de Proyectos (`(tabs)/projects.tsx`)
- Lista de proyectos del usuario
- Búsqueda y filtrado
- Botón de crear nuevo proyecto
- Pull-to-refresh

### 4. Perfil (`(tabs)/profile.tsx`)
- Datos del usuario actual
- Edición de perfil
- Botón de cerrar sesión

### 5. Detalle del Proyecto (`project/[id]/index.tsx`)
- Información del proyecto
- Lista de miembros
- Gestión de miembros (PROJECT_ADMIN)
- Acceso al tablero Kanban

### 6. Tablero Kanban (`project/[id]/kanban.tsx`)
- Columnas horizontales (TO_DO, IN_PROGRESS, IN_REVIEW, DONE)
- Tarjetas de tareas con prioridad visual
- Drag & drop de tareas entre columnas (Gesture Handler + Reanimated)
- Crear nueva tarea
- Filtrar tareas

---

## 📐 Patrones de Diseño

| Patrón | Dónde se aplica | Beneficio |
|--------|----------------|-----------|
| **Provider Pattern** | AuthProvider, LoadingProvider | Estado global sin prop drilling |
| **Custom Hooks** | useAuth, useLoading | Lógica reutilizable encapsulada |
| **Guard Pattern** | AuthGuard, PermissionsGuard | Protección declarativa de rutas |
| **Interceptor Pattern** | Axios interceptors | Token injection y refresh transparente |
| **Barrel Exports** | index.ts en cada carpeta | Imports limpios y organizados |
| **Service Layer** | services/*.service.ts | Abstracción del consumo de API |
| **Model Layer** | models/*.model.ts | Tipos centralizados del dominio |
| **Layout Pattern** | AppLayout, AuthLayout | Estructura visual consistente |
| **Composition** | Providers anidados en _layout.tsx | Funcionalidad componible |
| **File-based Routing** | app/ directory | Rutas automáticas desde estructura de archivos |

---

## 🏃 Ejecución

### Requisitos

- Node.js 18+
- Yarn o npm
- Expo CLI (`npx expo`)
- Android Studio + Emulador o dispositivo físico con Expo Go

### Instalar y Ejecutar

```bash
cd front

# Instalar dependencias
yarn install

# Iniciar Expo Dev Server
npx expo start

# Directamente para Android
npx expo start --android

# Con tunnel (para dispositivo físico en otra red)
npx expo start --android --tunnel
```

### Variables de Entorno

Configuradas en `src/config/env.ts`:

```typescript
export const ENV = {
  API_URL: 'http://localhost:8080',  // URL del backend
};
```

> **Nota**: Para dispositivo físico/emulador, la URL debe apuntar a la IP de la máquina o usar tunnel.

### Scripts Disponibles

| Script | Comando | Descripción |
|--------|---------|-------------|
| `start` | `npx expo start` | Inicia dev server |
| `android` | `npx expo start --android` | Abre en emulador Android |
| `ios` | `npx expo start --ios` | Abre en simulador iOS |
| `lint` | `tsc --noEmit` | Verifica tipos TypeScript |

---

## 🔗 Relación Frontend — Backend

```
Frontend (React Native)              Backend (Spring Boot)
─────────────────────               ──────────────────────
auth.service.ts        ──────────>  AuthController.java
project.service.ts     ──────────>  ProjectController.java
task.service.ts        ──────────>  TaskController.java
user.service.ts        ──────────>  UserController.java

models/auth.model.ts   ≈ mirrors ≈  dto/request/LoginRequest.java
models/project.model.ts ≈ mirrors ≈ dto/response/ProjectResponse.java
models/task.model.ts   ≈ mirrors ≈  dto/response/TaskResponse.java

AuthGuard.tsx          ←──────────  JwtAuthenticationFilter.java
PermissionsGuard.tsx   ←──────────  @PreAuthorize annotations
SecureStore (tokens)   ←──────────  JwtService.java
```

Los **modelos TypeScript** del frontend reflejan los **DTOs Java** del backend, garantizando consistencia en el contrato API.

---

## 👤 Autor

Prueba técnica desarrollada para **Davivienda**.
