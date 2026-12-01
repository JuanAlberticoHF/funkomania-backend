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
- **Naming Convention**: Name test methods using the pattern `deberiaHacerAlgo_CuandoCondicion()`.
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

## Layer-Specific Rules (Services)
- **Prohibition**: It is strictly forbidden to use `@SpringBootTest` for the service layer.
- **Configuration**: Annotate the test class with `@ExtendWith(MockitoExtension.class)`.
- **Injection**:
  - Annotate dependencies (repositories, helpers) with `@Mock`.
  - Annotate the concrete implementation class (`*Impl`, NOT the interface) with `@InjectMocks`.
- **Security Isolation**: If the service reads `SecurityContextHolder`, mock `SecurityContext` and `Authentication` in `// Given` and call `SecurityContextHolder.clearContext()` in `@AfterEach`.
- **DTOs & Entities**: Inspect the actual fields, Lombok annotations, constructors, or `record` components of the involved DTOs/entities before instantiating them in `// Given`.
- **Repository Interaction**: Use `verify(...)` to ensure repositories are queried the expected number of times and `verifyNoInteractions(...)` for early error cases. Use `any(Entity.class)` for `save()` or `update()` methods in `verify()` calls, especially when the service modifies the object or returns a different instance than the one created in the `// Given` block. This avoids 'Wanted but not invoked' errors caused by object identity mismatches.

## Mandatory Workflow
1. **Analysis**: Read the production class and its corresponding DTOs before writing any test code. If the class is a service, the production class has "Impl" suffix in the name. If multiple specification files are analyzed for the same service, consolidate all scenarios into a single test class, ensuring each test method has a unique name based on the service method and the scenario. Before generating test code, explicitly extract and validate the allowed values of Enums and the structures of the involved DTOs/Entities to ensure that test data is strictly valid according to the current implementation.
2. **Creation**: Generate the file in `src/test/java/tfg/funkomania/funkomania_api/` respecting the exact same package as the original class.
3. **Verification**: Execute `./mvnw test -Dtest=ClassNameTest`.
4. **Correction**: Fix any compilation errors or test failures in the test file before completing the task. If an inconsistency is detected between the production code's behavior and the specification defined in `docs/qa/` (e.g., different exceptions, incorrect returns, or missing validations) during test generation or verification, the agent must stop immediately and ask the user for confirmation on how to proceed (fix the production code or adjust the specification). If tests still fail due to other reasons after 3 attempts, stop and explain the root cause. The task is not considered complete until the test passes.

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

    @BeforeEach
    void setUp() {
        SecurityContextHolder.setContext(securityContext);
        lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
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
- **Mockito Usage**: Use of `lenient()` when a mock is not used in all tests and `argThat()` for complex validations of objects passed to repositories.

