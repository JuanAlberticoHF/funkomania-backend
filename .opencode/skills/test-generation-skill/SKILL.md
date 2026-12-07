---
name: test-generation-skill
description: Generate and verify unit tests in JUnit 5 and Mockito for backend services based on a specification plan.
---

# Test Generation Skill

Use this skill to generate unit tests for the backend. It translates Spanish `docs/qa/` specifications into strict Given/When/Then JUnit 5 tests using Mockito, and verifies them with Maven before finishing.

## Stack & Technologies
- **JUnit 5**: `org.junit.jupiter.api.*` (use `Assertions.*` exclusively; do not mix with AssertJ)
- **Mockito**: `org.mockito.*`
- **Quick Execution Command**: `./mvnw test -Dtest=ClassNameTest`

## General Rules
- **Immutability of Production Code**: NEVER modify files in `src/main/java/`. Fixes must only be applied to the test file.
- **Grouping & Naming Convention**: Group scenarios by service method using `@Nested` inner classes annotated with `@DisplayName("<NombreMetodo>")`. Inside each `@Nested` class, name test methods using `deberiaHacerAlgo_CuandoCondicion()` (or `escenarioX_Descripcion()`).
- **Context**: Use `@DisplayName` to provide context for the class, methods, and different scenarios.
- **Strict Pattern**: Strictly follow the pattern:
  - `// Given`
  - `// When`
  - `// Then`
- **Combined Execution**: For tests that combine execution and result, use:
  - `// Given`
  - `// When & Then`
- **Planning**: A test developed based on a plan must not generate additional new tests.
- **Edit Tool Context**: When using the `edit` tool, you must provide at least 3-5 lines of surrounding context in `oldString` to ensure it uniquely identifies the location. If multiple identical code blocks exist, use `replaceAll: true` or provide more specific context.
- **Consolidation**: Consolidate all scenarios from multiple specification files into a single coherent test plan BEFORE beginning the `Creation` step. This ensures that the resulting test class has a unique method name for every scenario and follows a consistent structure.
- **Source Code Truth Over QA Specs**: Treat the `GIVEN/WHEN/THEN` snippets in `docs/qa/` as behavioral pseudocode, not literal Java code. ALWAYS verify actual method signatures, return types (e.g., `Entity` vs `Optional<Entity>` vs `DTO`), and execution order in `src/main/java/` before writing mocks or assertions. IF there is a discrepancy between the types in `docs/qa/` and the actual production code, the production code's types MUST be used.

## Layer-Specific Rules (Services)
- **Prohibition**: It is strictly forbidden to use `@SpringBootTest` for the service layer.
- **Configuration**: Annotate the test class with `@ExtendWith(MockitoExtension.class)`.
- **Injection**:
  - Annotate dependencies (repositories, helpers) with `@Mock`.
  - Annotate the concrete implementation class (`*Impl`, NOT the interface) with `@InjectMocks`.
- **Security Isolation**: If the service reads `SecurityContextHolder`, mock `SecurityContext` and `Authentication` in `// Given` and call `SecurityContextHolder.clearContext()` in `@AfterEach`.
- **DTOs & Entities**: Inspect the actual fields, Lombok annotations, constructors, or `record` components of the involved DTOs/entities. Verify that every argument passed to a constructor or method in the `// Given` block matches the exact type (e.g. `Long`, `String`, `Enum`) defined in the production code.
- **Specification Handling**: Si el código utiliza una clase de utilidad (como `ServiceUtils`) con métodos estáticos para generar objetos `Specification`, NO intentes mockear el método estático ni la instancia de la especificación. En su lugar, mockea el repositorio resultante utilizando `any(Specification.class)` para asegurar que el flujo del servicio sea validado correctamente.
- **Repository Interaction**: Use `verify(...)` to ensure repositories are queried the expected number of times and `verifyNoInteractions(...)` for early error cases. 
    - **Identidades y Claves Compuestas**: Si el test utiliza clases que actúan como identificadores (ej. `DetalleCarritoId`) o cualquier objeto que no sea un primitivo/String, y no se tiene la certeza de que implementen `equals/hashCode` correctamente, usa **siempre** matchers como `any(DetalleCarritoId.class)` en el stubbing del `findById` y en las verificaciones para evitar `PotentialStubbingProblem`.
    - **Mutación de Objetos**: Para métodos como `save()`, `update()` o `delete()`, usa **siempre** `any(Entity.class)` en el `verify(...)`. Nunca uses la instancia creada en el `// Given` para verificar el `save()`, ya que el servicio podría haber modificado el objeto o devuelto una nueva instancia.
    - **Flujo de Control**: Asegúrate de que las llamadas a `verify` solo incluyan interacciones que ocurran **antes** de cualquier excepción lanzada. Si el test es de error (Exception), no debe haber `verify` de métodos que se ejecuten después del punto de fallo.
- **Private Helper Methods (`AUX`)**: Never modify `private` visibility in `src/main/java/` or use reflection. If a QA specification plans a `private` helper method (e.g., `obtenerUsuarioAutenticado()`), create its dedicated `@Nested` group as planned, but in the `// When` step invoke the simplest public method of the service that triggers it (e.g., `obtenerPedidosUsuario()`), mocking the helper's internal dependencies (`SecurityContext`, `UsuarioRepository`) as defined in the `AUX` spec.
- **Private Helper Methods (`AUX`)**: Never modify `private` visibility in `src/main/java/` or use reflection. If a QA specification plans a `private` helper method (e.g., `obtenerUsuarioAutenticado()`), create its dedicated `@Nested` group as planned, but in the `// When` step invoke the simplest public method of the service that triggers it (e.g., `obtenerPedidosUsuario()`), mocking the helper's internal dependencies (`SecurityContext`, `UsuarioRepository`) as defined in the `AUX` spec.

## Mandatory Workflow
1. **Type & Signature Mapping**: Before analyzing scenarios, identify and map the exact types of all fields in DTOs and all method signatures (including return types) in Repositories/Services. This is the "Source of Truth".
2. **Analysis**: Read the production class and its corresponding DTOs before writing any test code. If the class is a service, the production class has "Impl" suffix in the name. If multiple specification files are analyzed for the same service, consolidate all scenarios into a single test class, ensuring each test method has a unique name based on the service method and the scenario. Before generating test code, explicitly extract and validate the allowed values of Enums and the structures of the involved DTOs/Entities to ensure that test data is strictly valid according to the current implementation. CRITICAL: Identify classes used as identifiers (e.g., `DetalleCarritoId`). Check if they have `@EqualsAndHashCode`. If they do not, you MUST use `any(ClassName.class)` for mocking and verification of methods involving these IDs to avoid Mockito's `PotentialStubbingProblem`.
3. **Scaffold Creation**: Create the base test class in `src/test/java/tfg/funkomania/funkomania_api/` (matching the exact package of the `*Impl` class) with `@ExtendWith(MockitoExtension.class)`, mocks, `@InjectMocks`, `@BeforeEach` / `@AfterEach`, and empty `@Nested` classes for each method—without test methods yet.
4. **Iterative Generation & Verification**: Implement all scenarios for ONE `@Nested` method class at a time, run `./mvnw test -Dtest=ClassNameTest`, and fix any errors before moving to the next method.
5. **Correction**: Fix any compilation errors or test failures in the test file before completing the task. If an inconsistency is detected between the production code's behavior and the specification defined in `docs/qa/` (e.g., different exceptions, incorrect returns, or missing validations) during test generation or verification, the agent must stop immediately and ask the user for confirmation on how to proceed (fix the production code or adjust the specification). If tests still fail due to other reasons after 3 attempts, stop and explain the root cause. The task is not considered complete until the test passes.

## Example of a Test Class
```java
@ExtendWith(MockitoExtension.class)
@DisplayName("Unit tests for the [ServiceName]Test class")
class [ServiceName]Test {

    @Mock
    private [Type]Repository [repositoryName];

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private [ServiceName]Impl [serviceName];

    @Mock
    private EntityManager entityManager;

  @BeforeEach
    void setUp() {
        SecurityContextHolder.setContext(securityContext);
        lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Escenario 1: [Success Case Description]")
    void [methodName]_Success() {
        // Given
        // - Input data configuration and dependency mocks
        String email = "user@example.com";
        when(authentication.getName()).thenReturn(email);
        
        [Entity] entity = [Entity].builder()
                .id([Field])([Value])
                .build();
        
        when([repositoryName].findBy[Criteria](eq(email))).thenReturn(Optional.of(entity));

        // When
        [Type] result = [serviceName].[methodName]();

        // Then
        // - Verification of results and mock calls
        assertNotNull(result);
        verify([repositoryName], times(1)).findBy[Criteria](eq(email));
    }

    @Test
    @DisplayName("Escenario 2: [Error/Exception Case Description]")
    void [methodName]_Error() {
        // Given
        // - Configuration to simulate a repository failure or lack of data
        when(authentication.getName()).thenReturn("user@example.com");
        when([repositoryName].findBy[Criteria](any())).thenReturn(Optional.empty());

        // When & Then
        // - Verification that the expected exception is thrown
        assertThrows([ExceptionName].class, () -> [serviceName].[methodName]());
        verifyNoInteractions([repositoryName]);
    }

    @Test
    @DisplayName("Escenario 3: [Database Error Case Description]")
    void [methodName]_DatabaseError() {
        // Given
        when(authentication.getName()).thenReturn("user@example.com");
        when([repositoryName].findBy[Criteria](any())).thenThrow(new RuntimeException("DB Error"));

        // When & Then
        // - Verifying that the expected RuntimeException is thrown
        assertThrows(RuntimeException.class, () -> [serviceName].[methodName]());
    }
}
```

### Key generation aspects:
- **Block Structure**: Mandatory use of `// Given`, `// When`, `// Then` (or `// When & Then`) to clearly separate preparation, execution, and assertion.
- **Security Handling**: Mocking of `SecurityContext` and `Authentication` via `SecurityContextHolder` to isolate business logic from security infrastructure.
- **Interaction Verification**: Use of `verify(...)` to ensure repositories were queried the expected number of times and `verifyNoInteractions(...)` for early error cases.
- **Edge Cases**: Generation must cover multiple scenarios: success with data, success with empty list, business exceptions (e.g., `UsuarioNotFoundException`), and technical failures (e.g., `RuntimeException` due to DB error).
- **Mockito Usage**: Use of `lenient()` when a mock is not used in all tests and `argThat()` for complex validations of objects passed to repositories. CRITICAL: If the method being mocked is of type `void` (e.g., `repository.save()` or `repository.crearPedidoDesdeCarrito()`), you MUST use the syntax `doNothing().when(mock).method()` or `doThrow(...).when(mock).method()`. NEVER use `when(...).thenReturn(null)` for `void` methods.

