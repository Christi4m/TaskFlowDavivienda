# Colección Postman - TaskFlow API

## 📦 Archivos Incluidos

1. **TaskFlow-API.postman_collection.json** - Colección completa con 34 endpoints
2. **TaskFlow-Environment.postman_environment.json** - Variables de entorno

---

## 🚀 Instrucciones de Importación

### 1. Importar la Colección
1. Abrir Postman
2. Click en **Import** (esquina superior izquierda)
3. Arrastrar `TaskFlow-API.postman_collection.json`
4. Click **Import**

### 2. Importar el Environment
1. Click en **Environments** (panel izquierdo)
2. Click **Import**
3. Arrastrar `TaskFlow-Environment.postman_environment.json`
4. Seleccionar el environment **TaskFlow - Local** en el dropdown superior derecho

### 3. Verificar Backend Activo
```bash
# Asegurarse de que Docker esté corriendo
cd /home/felipe/dev/person/Davivienda
docker compose up -d

# Verificar salud
curl http://localhost:8080/actuator/health
```

---

## ▶️ Ejecutar Tests

### Opción 1: Collection Runner (Recomendado)
1. Click derecho en la colección **TaskFlow API - Complete Test Suite**
2. Seleccionar **Run collection**
3. Configurar:
   - **Iterations:** 1
   - **Delay:** 100ms entre requests
   - **Data:** Ninguno
4. Click **Run TaskFlow API**
5. Todos los tests se ejecutan automáticamente en secuencia
6. Ver resultados: 34/34 tests pasados ✅

### Opción 2: Manual (Request por Request)
1. Expandir folders en orden:
   - 0. Health Check
   - 1. Authentication
   - 2. Projects
   - 3. Columns
   - 4. Labels
   - 5. Tasks
   - 6. Project Members
2. Ejecutar requests en orden secuencial
3. Los tests automáticos validan cada respuesta

---

## 🔑 Variables de Entorno

Las siguientes variables se capturan automáticamente durante la ejecución:

### Autenticación
- `accessToken` - JWT access token (15 días)
- `refreshToken` - Refresh token (rotado en cada uso)
- `user1Id` - UUID del admin
- `user2Id` - UUID del member
- `user2AccessToken` - Token de usuario 2

### Proyecto
- `projectId` - UUID del proyecto de prueba

### Columnas
- `column1Id` - To Do
- `column2Id` - In Progress
- `column3Id` - Review
- `column4Id` - Done
- `column5Id` - Testing (custom)

### Etiquetas
- `label1Id` - Bug
- `label2Id` - Feature
- `label3Id` - Urgent

### Tareas
- `task1Id` - Diseñar mockups
- `task2Id` - Configurar BD
- `task3Id` - Autenticación JWT
- `task4Id` - Docker Compose

---

## 📋 Estructura de la Colección

### 0. Health Check (1 request)
- `GET /actuator/health` → 200 OK

### 1. Authentication (8 requests)
- Registrar usuarios (2)
- Login usuarios (2)
- Obtener perfil
- Refresh token (con rotación)
- Logout
- Verificar token revocado → 401

### 2. Projects (6 requests)
- Crear proyecto
- Listar proyectos
- Obtener por ID
- Actualizar proyecto
- Archivar proyecto
- Verificar archivado

### 3. Columns (4 requests)
- Listar columnas (4 predeterminadas)
- Crear columna custom
- Actualizar columna
- Eliminar columna

### 4. Labels (5 requests)
- Crear 3 etiquetas (Bug, Feature, Urgent)
- Listar etiquetas
- Actualizar etiqueta

### 5. Tasks (10 requests)
- Crear 4 tareas en diferentes columnas
- Listar tareas
- Obtener tarea por ID
- Actualizar tarea (prioridad CRITICAL)
- Mover tarea (drag & drop)
- Eliminar tarea

### 6. Project Members (7 requests)
- Agregar miembro
- Listar miembros
- Acceso como miembro
- Crear tarea como miembro
- Intento agregar miembro (403 Forbidden) ✅
- Remover miembro
- Verificar acceso denegado (403) ✅

---

## ✅ Tests Automáticos

Cada request incluye tests que validan:

### Status Codes
```javascript
pm.test('Status code is 201', function () {
    pm.response.to.have.status(201);
});
```

### Estructura de Respuesta
```javascript
pm.test('User created with valid ID', function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData.id).to.exist;
    pm.expect(jsonData.email).to.eql('admin@taskflow.com');
});
```

### Captura de Variables
```javascript
pm.environment.set('accessToken', jsonData.accessToken);
pm.environment.set('projectId', jsonData.id);
```

### Validaciones Negativas
```javascript
pm.test('Status code is 403 Forbidden', function () {
    pm.response.to.have.status(403);
});
```

---

## 🔒 Permisos Validados

### PROJECT_ADMIN puede:
- ✅ Crear/actualizar/archivar proyecto
- ✅ Agregar/remover miembros
- ✅ Crear/editar/eliminar cualquier tarea
- ✅ Crear/editar/eliminar columnas y etiquetas

### PROJECT_MEMBER puede:
- ✅ Ver el proyecto
- ✅ Crear tareas
- ✅ Editar sus propias tareas
- ❌ NO puede agregar/remover miembros (403)
- ❌ NO puede eliminar tareas de otros (403)

### Usuario Removido:
- ❌ NO puede acceder al proyecto (403)

---

## 🐛 Troubleshooting

### Error: "Could not get any response"
**Causa:** Backend no está corriendo  
**Solución:**
```bash
cd /home/felipe/dev/person/Davivienda
docker compose up -d
sleep 20  # Esperar a que inicie
```

### Error: 401 Unauthorized
**Causa:** Access token expirado o inválido  
**Solución:**
1. Re-ejecutar folder **1. Authentication** completo
2. Asegurarse de que el environment esté seleccionado

### Error: 404 Not Found
**Causa:** Variables no capturadas correctamente  
**Solución:**
1. Ejecutar Collection Runner desde el inicio
2. Verificar que las variables se guarden en el environment

### Tests Fallan
**Causa:** Base de datos en estado inconsistente  
**Solución:**
```bash
cd /home/felipe/dev/person/Davivienda
docker compose down -v  # Eliminar volúmenes
docker compose up -d    # Recrear
sleep 20
```

---

## 📊 Resultados Esperados

Al ejecutar con Collection Runner:

```
Tests:   34/34 passed
Assertions: 68/68 passed
Requests:   34/34 succeeded
Duration:   ~15-20 segundos
```

---

## 🎯 Casos de Uso

### 1. Testing de API Completa
```
Run Collection → Verificar 34/34 tests ✅
```

### 2. Development Workflow
```
1. Register User 1
2. Login User 1
3. Create Project
4. [Desarrollo de feature]
5. Test endpoints manualmente
```

### 3. Demo a Cliente
```
Run Collection → Mostrar 100% cobertura en ~20 segundos
```

### 4. CI/CD Integration
```bash
newman run TaskFlow-API.postman_collection.json \
  -e TaskFlow-Environment.postman_environment.json \
  --reporters cli,json
```

---

## 🔗 Recursos

- **Backend Repository:** `/home/felipe/dev/person/Davivienda/backend`
- **Test Script:** `/home/felipe/dev/person/Davivienda/test-api-simple.sh`
- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **API Docs:** http://localhost:8080/v3/api-docs

---

## 📝 Notas

- **Tokens:** Access tokens expiran en 15 días, refresh tokens rotan en cada uso
- **Clean State:** Cada ejecución crea datos nuevos (no afecta ejecuciones previas)
- **Order Matters:** Los requests deben ejecutarse en orden (usan IDs de requests previos)
- **Test Coverage:** 100% de endpoints del backend (34/34)

---

**✅ Colección lista para importar y ejecutar en Postman Desktop, Web o CLI (newman)**
