# Pruebas Unitarias - TaskFlow API

## ✅ Estado Actual

**59 pruebas unitarias** implementadas y **todas pasando** correctamente.

```
Tests ejecutados: 59
Exitosos: 59
Fallidos: 0
Omitidos: 0
```

---

## 📂 Estructura de Tests

### AuthServiceTest (18 tests)

**Ubicación:** `backend/src/test/java/.../service/AuthServiceTest.java`

#### Registration Tests (4)
- ✅ `shouldRegisterUserSuccessfully` - Registro exitoso de usuario
- ✅ `shouldThrowExceptionWhenEmailDuplicated` - Validación de email duplicado
- ✅ `shouldEncodePasswordWhenRegistering` - Encriptación de contraseña
- ✅ `shouldAssignMemberRoleByDefault` - Rol MEMBER asignado por defecto

#### Login Tests (4)
- ✅ `shouldLoginSuccessfully` - Login exitoso
- ✅ `shouldDeleteOldRefreshTokensOnLogin` - Eliminación de tokens antiguos
- ✅ `shouldThrowExceptionWhenUserNotFound` - Usuario no encontrado
- ✅ `shouldThrowExceptionWhenAccountInactive` - Cuenta inactiva

#### Refresh Token Tests (6)
- ✅ `shouldRefreshTokenSuccessfully` - Refresh exitoso
- ✅ `shouldRotateRefreshToken` - Rotación de token
- ✅ `shouldThrowExceptionWhenRefreshTokenNotFound` - Token no encontrado
- ✅ `shouldThrowExceptionWhenRefreshTokenRevoked` - Token revocado
- ✅ `shouldThrowExceptionWhenRefreshTokenExpired` - Token expirado
- ✅ `shouldThrowExceptionWhenUserNotFoundForRefresh` - Usuario no encontrado

#### Logout Tests (2)
- ✅ `shouldLogoutSuccessfully` - Logout exitoso
- ✅ `shouldThrowExceptionWhenTokenNotFoundOnLogout` - Token inválido

#### Integration Scenarios (2)
- ✅ `shouldCompleteRegistrationAndLoginFlow` - Flujo completo registro + login
- ✅ `shouldRotateTokenCorrectly` - Verificación de rotación de tokens

---

### ProjectServiceTest (20 tests)

**Ubicación:** `backend/src/test/java/.../service/ProjectServiceTest.java`

#### Create Project Tests (4)
- ✅ `shouldCreateProjectSuccessfully` - Creación exitosa de proyecto
- ✅ `shouldThrowExceptionWhenUserNotFound` - Usuario no encontrado
- ✅ `shouldCreateFourDefaultColumns` - Creación de columnas por defecto (To Do, In Progress, In Review, Done)
- ✅ `shouldSetOwnerAsCreator` - Propietario asignado como creador

#### Get Projects Tests (3)
- ✅ `shouldReturnAllProjectsForAdmin` - ADMINs ven todos los proyectos
- ✅ `shouldReturnUserProjectsForMember` - MEMBERs ven solo sus proyectos
- ✅ `shouldReturnEmptyListWhenNoProjects` - Lista vacía cuando no hay proyectos

#### Get Project By ID Tests (4)
- ✅ `shouldReturnProjectWhenUserIsMember` - Acceso permitido para miembros
- ✅ `shouldReturnProjectWhenUserIsAdmin` - Acceso permitido para ADMIN
- ✅ `shouldThrowExceptionWhenProjectNotFound` - Proyecto no encontrado
- ✅ `shouldThrowExceptionWhenUserNotMember` - Acceso denegado (403)

#### Update Project Tests (2)
- ✅ `shouldUpdateProjectAsAdmin` - Actualización como PROJECT_ADMIN
- ✅ `shouldThrowExceptionWhenNotProjectAdmin` - Permisos insuficientes (403)

#### Archive Project Tests (2)
- ✅ `shouldArchiveProjectSuccessfully` - Archivado exitoso
- ✅ `shouldThrowExceptionWhenNonAdminTriesToArchive` - Solo admins pueden archivar

#### Add Member Tests (3)
- ✅ `shouldAddMemberAsProjectAdmin` - Agregar miembro como admin
- ✅ `shouldThrowExceptionWhenNonAdminTriesToAddMember` - Permisos insuficientes
- ✅ `shouldThrowExceptionWhenUserAlreadyMember` - Usuario ya es miembro (409)

#### Remove Member Tests (2)
- ✅ `shouldRemoveMemberAsProjectAdmin` - Remover miembro como admin
- ✅ `shouldThrowExceptionWhenNonAdminTriesToRemoveMember` - Permisos insuficientes

---

### TaskServiceTest (21 tests)

**Ubicación:** `backend/src/test/java/.../service/TaskServiceTest.java`

#### Create Task Tests (5)
- ✅ `shouldCreateTaskSuccessfully` - Creación exitosa con columna especificada
- ✅ `shouldUseFirstColumnWhenNotSpecified` - Usa primera columna si no se especifica
- ✅ `shouldThrowExceptionWhenProjectNotFound` - Proyecto no encontrado
- ✅ `shouldThrowExceptionWhenUserNotMember` - Usuario no es miembro (403)
- ✅ `shouldCalculateNextPosition` - Cálculo correcto de posición

#### Get Tasks Tests (3)
- ✅ `shouldReturnAllTasksForMember` - Listar tareas para miembro
- ✅ `shouldReturnTasksForAdmin` - ADMIN accede sin verificar membresía
- ✅ `shouldThrowExceptionWhenNonMemberTriesToGetTasks` - Acceso denegado (403)

#### Get Task By ID Tests (3)
- ✅ `shouldReturnTaskWhenUserIsMember` - Obtener tarea como miembro
- ✅ `shouldThrowExceptionWhenTaskNotFound` - Tarea no encontrada (404)
- ✅ `shouldThrowExceptionWhenTaskInDifferentProject` - Tarea en proyecto diferente

#### Update Task Tests (2)
- ✅ `shouldUpdateTaskSuccessfully` - Actualización exitosa
- ✅ `shouldThrowExceptionWhenNonMemberTriesToUpdate` - Permisos insuficientes

#### Delete Task Tests (4)
- ✅ `shouldDeleteTaskAsReporter` - Reporter puede eliminar
- ✅ `shouldDeleteTaskAsProjectAdmin` - PROJECT_ADMIN puede eliminar
- ✅ `shouldDeleteTaskAsGlobalAdmin` - ADMIN global puede eliminar
- ✅ `shouldThrowExceptionWhenUnauthorizedUserTriesToDelete` - Sin permisos (403)

#### Move Task Tests (4)
- ✅ `shouldMoveTaskToDifferentColumn` - Mover entre columnas (drag & drop)
- ✅ `shouldReorderTaskWithinSameColumn` - Reordenar en misma columna
- ✅ `shouldThrowExceptionWhenTargetColumnNotFound` - Columna destino no existe
- ✅ `shouldThrowExceptionWhenTargetColumnInDifferentProject` - Columna en proyecto diferente

---

## 🚀 Ejecución

### Con Maven

```bash
# Ejecutar todas las pruebas unitarias
cd backend
mvn test -Dtest="*ServiceTest"

# Ejecutar una clase específica
mvn test -Dtest="AuthServiceTest"
mvn test -Dtest="ProjectServiceTest"
mvn test -Dtest="TaskServiceTest"
```

### Durante el Build

Los tests se ejecutan automáticamente durante el build de Docker:

```bash
docker compose build backend
```

---

## 🛠️ Tecnologías y Patrones

### Frameworks
- **JUnit 5** - Framework de testing
- **Mockito** - Mocking de dependencias
- **AssertJ** - Aserciones fluidas (BDD-style)
- **Spring Test** - Utilidades de Spring

### Patrones Implementados

#### 1. Triple A (Arrange-Act-Assert)
```java
@Test
void shouldCreateProjectSuccessfully() {
    // Arrange (Given)
    when(repository.findById(id)).thenReturn(Optional.of(entity));

    // Act (When)
    Result result = service.method(params);

    // Assert (Then)
    assertThat(result).isNotNull();
    verify(repository).save(any());
}
```

#### 2. Nested Test Classes
```java
@Nested
@DisplayName("Create Project Tests")
class CreateProjectTests {
    @Test
    void shouldCreateSuccessfully() { }

    @Test
    void shouldThrowWhenInvalid() { }
}
```

#### 3. Descriptive Test Names
```java
@Test
@DisplayName("Should successfully create project with default columns")
void shouldCreateProjectSuccessfully() { }
```

#### 4. Mocking Completo
```java
@Mock
private ProjectRepositoryPort projectRepository;

@Mock
private ProjectMemberRepositoryPort memberRepository;

@InjectMocks
private ProjectService projectService;
```

---

## 📊 Cobertura

### Por Servicio

| Servicio | Tests | Métodos Cubiertos | Estado |
|----------|-------|-------------------|--------|
| AuthService | 18 | 5/5 (100%) | ✅ |
| ProjectService | 20 | 8/8 (100%) | ✅ |
| TaskService | 21 | 6/6 (100%) | ✅ |

### Por Tipo de Validación

| Tipo | Casos Cubiertos |
|------|-----------------|
| ✅ Casos exitosos | 28 tests |
| ❌ Excepciones de negocio | 31 tests |
| 🔒 Validación de permisos | 15 tests |
| 🔄 Flujos de integración | 2 tests |

---

## 🎯 Casos de Prueba

### Casos de Éxito
- Operaciones CRUD completas
- Asignación automática de valores por defecto
- Cálculo de posiciones y ordenamiento
- Rotación de tokens JWT
- Gestión de miembros de proyecto

### Excepciones de Negocio
- `ResourceNotFoundException` (404)
- `ForbiddenException` (403)
- `DuplicateResourceException` (409)
- Validación de tokens expirados/revocados

### Validación de Permisos
- Roles globales: `ADMIN` vs `MEMBER`
- Roles de proyecto: `PROJECT_ADMIN` vs `PROJECT_MEMBER`
- Relación reporter-tarea para eliminación
- Verificación de membresía en proyectos

---

## 📝 Convenciones

### Nomenclatura
- **Clases:** `{Service}Test`
- **Nested Classes:** `{Operation}{Entity}Tests`
- **Métodos:** `should{ExpectedBehavior}When{Condition}`

### Ejemplos
```java
// ✅ Bueno
@Test
void shouldCreateProjectSuccessfullyWhenUserExists() { }

@Test
void shouldThrowExceptionWhenProjectNotFound() { }

// ❌ Evitar
@Test
void test1() { }

@Test
void createProject() { }
```

### Organización
```
src/test/java
└── com.davivienda.taskflow.application.service
    ├── AuthServiceTest.java
    ├── ProjectServiceTest.java
    └── TaskServiceTest.java
```

---

## 🔍 Verificación de Calidad

### Strictness de Mockito
- ✅ Detecta stubbings innecesarios
- ✅ Valida que todos los mocks se usen
- ✅ Previene código de test muerto

### Validación Completa
- ✅ Verificación de llamadas a dependencias con `verify()`
- ✅ Validación de parámetros con `ArgumentCaptor`
- ✅ Aserciones sobre estado del objeto resultante
- ✅ Validación de excepciones con tipo y mensaje

---

## 📈 Métricas

```
Total de Líneas de Código de Test: ~1,500
Promedio de Tests por Servicio: 20
Duración Total de Ejecución: ~2 segundos
Cobertura de Métodos Públicos: 100%
```

---

## 🎓 Best Practices Aplicadas

1. ✅ **Independencia de Tests** - Cada test es independiente
2. ✅ **Setup Limpio** - `@BeforeEach` para inicialización
3. ✅ **Nomenclatura Clara** - Nombres descriptivos con `@DisplayName`
4. ✅ **Mocking Preciso** - Solo dependencias externas
5. ✅ **Aserciones Específicas** - Uso de AssertJ para claridad
6. ✅ **Verificación Completa** - `verify()` en interacciones importantes
7. ✅ **Cobertura de Edge Cases** - Casos límite y excepciones
8. ✅ **Tests Rápidos** - Ejecución en ~2 segundos
9. ✅ **Organización Lógica** - Tests agrupados con `@Nested`
10. ✅ **Sin Dependencias Externas** - Todo mockeado

---

## 🔗 Referencias

- [JUnit 5 Documentation](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)
- [AssertJ Documentation](https://assertj.github.io/doc/)
- [Testing Best Practices](https://martinfowler.com/articles/practical-test-pyramid.html)

---

**Última Actualización:** Febrero 10, 2026
**Autor:** TaskFlow Team
**Estado:** ✅ Todas las pruebas pasando
