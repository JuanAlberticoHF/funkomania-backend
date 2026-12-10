---
name: controller-test-generation-skill
description: Generate and verify unit tests in JUnit 5, Mockito, and MockMvc for Spring Boot 4 REST controllers directly from production source code.
---

# Controller Test Generation Skill

Use this skill to generate unit tests for the REST web layer (`*Controller.java`) in Spring Boot 4 and Java 21. It inspects the controller, all its Request/Response DTOs (including nested structures), all services/beans injected in its constructor, `RoleEnum`, `SecurityConfig`, and `@RestControllerAdvice` directly—without requiring prior planning documents in `docs/qa/`—to generate strict Given/When/Then MockMvc tests and verify them with Maven.

## Stack & Technologies
- **JUnit 5**: `org.junit.jupiter.api.*` (use `Assertions.*` exclusively; do not mix with AssertJ)
- **Mockito**: `org.mockito.*`
- **Spring Boot 4 Web Test**: `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest`
- **Spring Boot 4 Bean Mocking**: `org.springframework.test.context.bean.override.mockito.MockitoBean` (NEVER use legacy `@MockBean`)
- **Spring Security Test**: `org.springframework.security.test.context.support.WithMockUser`
- **Quick Execution Command**: `./mvnw test -Dtest=ClassNameTest`

## General Rules
- **Immutability of Production Code**: NEVER modify files in `src/main/java/`. Fixes must only be applied to the test file.
- **No Prior Planning Needed**: Do NOT generate or wait for specification files in `docs/qa/`. Derive all test cases deterministically by reading the controller, DTOs, service exceptions, `RoleEnum`, and `SecurityConfig`.
- **Grouping & Naming Convention**: Group scenarios by controller endpoint method using `@Nested` inner classes annotated with `@DisplayName("<NombreMetodoController>")`. If a controller has overloaded methods (same method name with different parameters), append the parameter or route distinction to the `@Nested` class name (e.g., `ObtenerPedidosUsuario` and `ObtenerPedidoUsuarioPorId`). Inside each `@Nested` class, name test methods using `<metodoController>_<Escenario>()` (e.g., `getAllCategorias_Success()`, `createCategoria_Forbidden()`).
- **Mandatory `@DisplayName` Format**: Every `@Test` method MUST start its `@DisplayName` with the exact format:
  `<METODO> <ENDPOINT> - <AUTH>: <DESCRIPCION>`
  - `<METODO>`: HTTP verb (`GET`, `POST`, `PUT`, `DELETE`, `PATCH`).
  - `<ENDPOINT>`: Full path combining class-level `@RequestMapping` and method-level mapping (e.g., `/categorias/`, `/admin/productos/{idProducto}`, `/usuario/perfil`).
  - `<AUTH>`: Authorization level (`Publico`, `Anónimo`, `Autenticado`, `Rol CLIENTE`, `Rol ADMIN`).
  - Example: `@DisplayName("GET /categorias/ - Publico: Debería retornar 200 OK y la lista de categorías cuando el servicio devuelve datos")`
- **Strict Pattern**: Strictly follow the pattern:
  - `// Given`
  - `// When`
  - `// Then`
  - Or `// Given` followed by `// When & Then` when combining `mockMvc.perform(...)` and `.andExpect(...)`.
- **Edit Tool Context**: When using the `edit` tool, provide at least 3-5 lines of surrounding context in `oldString` to uniquely identify the location.

## Layer-Specific Rules (Controllers & Spring Security)
- **Prohibitions**:
  - Strictly forbidden to use `@SpringBootTest`, `@ExtendWith(MockitoExtension.class)`, `@Mock`, `@InjectMocks`, or deprecated `@MockBean`.
  - Do NOT redeclare `@Autowired private MockMvc mockMvc;` or `@Import(SecurityConfig.class)` in the child test class, as both are already inherited from `AbstractFunkomaniaControllerTest`.
- **Mandatory Class Configuration**:
  - Annotate the test class with `@WebMvcTest([ControllerName].class)` using `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest`.
  - The test class MUST extend `tfg.funkomania.funkomania_api.AbstractFunkomaniaControllerTest` (which already provides `protected MockMvc mockMvc`, `@Import(SecurityConfig.class)`, and all `@MockitoBean` dependencies required by `JwtAuthorizationFilter` and `SecurityConfig`).
- **Dependency Injection (All Constructor Parameters)**:
  - Inspect the controller's constructor and declare a `@MockitoBean` (`org.springframework.test.context.bean.override.mockito.MockitoBean`) for **EVERY** injected dependency (multiple `*ServiceImpl`, `AuthenticationManager`, mappers, or helpers), **EXCEPT** those already declared as `protected @MockitoBean` in `AbstractFunkomaniaControllerTest` (`JwtUtils`, `InMemoryTokenBlackListService`, `UserDetailServiceImpl`, `CustomAuthenticationEntryPoint`, `CustomAccessDeniedHandler`).
  - For `void` service methods (e.g., `addProducto`, `updateProducto`, `deleteProducto`, `cancelarPedido`), use `doNothing().when(service)...` (or rely on default mock behavior) for success cases and `doThrow(new CustomException(...)).when(service)...` for error cases. NEVER use `when(...).thenReturn(null)` on `void` methods.
- **Agent Responsibility — Service & Error Analysis**:
  - Before writing tests for an endpoint, inspect `@ApiResponses` on the controller method, the called method(s) in `*ServiceImpl`, and the global `@RestControllerAdvice` to identify all possible success outcomes and every custom/runtime exception the service can throw (`*NotFoundException` -> `404`, `*ConflictException` / `*EmptyCartException` -> `409`, `RuntimeException` -> `500`).
- **Security Matrix Enforcement (`RoleEnum`: `CLIENTE`, `ADMIN`)**:
  - Cross-reference every endpoint URL against `SecurityConfig.java`:
    - If `permitAll()` (such as `/auth/**`, `/productos/**`, `/categorias/**`, `/metodos-pago/**`): NEVER add `@WithMockUser` and always use `Publico` in `<AUTH>`.
    - If `authenticated()`: test both without user (`401 Unauthorized`, `<AUTH>` = `Anónimo`) and with `@WithMockUser` (`<AUTH>` = `Autenticado`).
    - If `hasRole("ADMIN")`: test anonymous (`401`, `<AUTH>` = `Anónimo`), `@WithMockUser(roles = "CLIENTE")` (`403 Forbidden`, `<AUTH>` = `Rol CLIENTE`), and `@WithMockUser(roles = "ADMIN")` (`<AUTH>` = `Rol ADMIN`).
    - If `hasRole("CLIENTE")`: test anonymous (`401`, `<AUTH>` = `Anónimo`), `@WithMockUser(roles = "ADMIN")` (`403 Forbidden`, `<AUTH>` = `Rol ADMIN`), and `@WithMockUser(roles = "CLIENTE")` (`<AUTH>` = `Rol CLIENTE`).
- **HTTP Requests, Payloads & Response Contracts**:
  - **DTO Inspection & Nested JSONs**: Before writing any request or response assertion, read the exact fields, types, and nested structures of the Request DTO and Response DTO classes (or Java `record`s). Build valid JSON Text Blocks (`""" ... """`) matching the exact field names and nested hierarchies (lists, child objects), and assert nested response fields accurately with `jsonPath(...)`.
  - **Optional `@RequestParam`**: When an endpoint has `@RequestParam(required = false)`, test both without the query param and with `.param("...", "...")`.
  - **Exact HTTP Status & Empty Body (`ResponseEntity<Void>`)**: ALWAYS check the actual `return` statement in the controller method rather than assuming REST defaults (e.g., a `@DeleteMapping` returning `ResponseEntity.ok().build()` must assert `status().isOk()`, NOT `isNoContent()`). When returning `ResponseEntity<Void>`, do NOT assert `content().contentType(...)` or `jsonPath(...)`.
  - **`Location` Header**: NEVER assert `Location` on `GET`, `PUT`, `PATCH`, or `DELETE`. On `POST` (`201 Created`), inspect the controller method body first: assert `header().string("Location", ...)` ONLY if the controller explicitly uses `ResponseEntity.created(...)` or `.header(HttpHeaders.LOCATION, ...)`. If it uses `ResponseEntity.status(HttpStatus.CREATED).body(...)` or `.build()`, do NOT assert `Location`.
  - **Input Validation (`400 Bad Request`)**:
    - Generate `@RequestBody` validation error tests (`400`) ONLY if the parameter is annotated with `@Valid` or `@Validated`. Inspect the Request DTO's Jakarta Validation annotations (`@NotBlank`, `@NotNull`, `@Positive`, `@Email`, `@Size`) and craft a JSON payload that deliberately violates one of those constraints.
    - Generate `@PathVariable` / `@RequestParam` constraint error tests (`400`, e.g., passing `-1` to `@Positive`) ONLY if the controller class itself is annotated with `@Validated`.
  - **Error Responses (`ProblemDetail` / RFC 9457)**:
    - All HTTP error responses (`400`, `404`, `409`, `500`) handled by `@RestControllerAdvice` return a Spring `ProblemDetail` object.
    - On error scenarios handled by `@RestControllerAdvice`, ALWAYS assert:
      - `.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))`
      - `.andExpect(jsonPath("$.status").value(<expected_status_code>))`
      - `.andExpect(jsonPath("$.title").exists())`
      - `.andExpect(jsonPath("$.detail").exists())`
    - **Exception for Security Filter Errors (`401` / `403`)**: Because `CustomAuthenticationEntryPoint` and `CustomAccessDeniedHandler` are mocked in `AbstractFunkomaniaControllerTest`, `401` and `403` responses return an empty body. Do NOT assert `APPLICATION_PROBLEM_JSON` or `jsonPath` on `401` or `403` tests unless those handlers are explicitly imported.
  - For `400 Bad Request`, `401 Unauthorized`, and `403 Forbidden` scenarios, ALWAYS assert `verifyNoInteractions(...)` on all mocked services.

## Mandatory Workflow
1. **Source Code, DTO & Security Analysis**:
   - Read `[ControllerName].java`, **ALL** Request/Response DTOs (including nested DTOs) and their validation annotations, **ALL** services/beans injected in the controller constructor, `RoleEnum.java`, `SecurityConfig.java`, and the global `@RestControllerAdvice`.
   - Map every endpoint's HTTP verb, full URL, required role in `SecurityConfig`, class-level `@Validated`, parameter-level `@Valid`, DTO field constraints, return HTTP status (`ResponseEntity<T>` vs `ResponseEntity<Void>`), and all exceptions thrown by the service(s).
2. **Scaffold Creation**:
   - Create `[ControllerName]Test.java` in `src/test/java/` matching the exact package of `[ControllerName].java` (e.g., `controllers` or `controllers.admin_controllers`), extending `AbstractFunkomaniaControllerTest`, annotated with `@WebMvcTest([ControllerName].class)`, declaring `@MockitoBean` for every constructor dependency not present in `AbstractFunkomaniaControllerTest`, and creating empty `@Nested` classes for each endpoint method.
3. **Iterative Generation & Verification**:
   - Implement all scenarios (happy paths, empty collections, optional params, input validation errors `400`, security checks `401`/`403`, and service exceptions `404`/`409`/`500`) for ONE `@Nested` endpoint class at a time.
   - Run `./mvnw test -Dtest=[ControllerName]Test` after completing each `@Nested` group and fix any compilation or assertion errors before moving to the next endpoint.
4. **Final Verification**:
   - Ensure the entire test suite for the controller passes with zero errors (`./mvnw test -Dtest=[ControllerName]Test`). If tests fail after 3 attempts due to a bug or inconsistency in `src/main/java/`, stop immediately and report the root cause to the user.

## Example of a Controller Test Class
```java
package tfg.funkomania.funkomania_api.controllers;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tfg.funkomania.funkomania_api.AbstractFunkomaniaControllerTest;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.CategoriaNotFoundException;
import tfg.funkomania.funkomania_api.persistence.entities.Categoria;
import tfg.funkomania.funkomania_api.services.CategoriaServiceImpl;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoriaController.class)
@DisplayName("Unit tests for CategoriaController")
class CategoriaControllerTest extends AbstractFunkomaniaControllerTest {

    @MockitoBean
    private CategoriaServiceImpl categoriaService;

    @Nested
    @DisplayName("getAllCategorias")
    class GetAllCategorias {

        @Test
        @DisplayName("GET /categorias/ - Publico: Debería retornar 200 OK y la lista de categorías cuando el servicio devuelve datos")
        void getAllCategorias_Success() throws Exception {
            // Given
            Categoria cat1 = Categoria.builder().id(1L).nombre("Accesorios").build();
            Categoria cat2 = Categoria.builder().id(2L).nombre("Figuras").categoriaPadre(cat1).build();
            when(categoriaService.getAllCategorias()).thenReturn(List.of(cat1, cat2));

            // When & Then
            mockMvc.perform(get("/categorias/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].id").value(1))
                    .andExpect(jsonPath("$[0].nombre").value("Accesorios"))
                    .andExpect(jsonPath("$[1].id").value(2))
                    .andExpect(jsonPath("$[1].categoriaPadre.nombre").value("Accesorios"));

            verify(categoriaService, times(1)).getAllCategorias();
        }

        @Test
        @DisplayName("GET /categorias/ - Publico: Debería retornar 200 OK y lista vacía cuando no hay categorías")
        void getAllCategorias_EmptyList() throws Exception {
            // Given
            when(categoriaService.getAllCategorias()).thenReturn(List.of());

            // When & Then
            mockMvc.perform(get("/categorias/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));

            verify(categoriaService, times(1)).getAllCategorias();
        }

        @Test
        @DisplayName("GET /categorias/ - Publico: Debería retornar 500 Internal Server Error con ProblemDetail cuando falla el servicio")
        void getAllCategorias_InternalServerError() throws Exception {
            // Given
            when(categoriaService.getAllCategorias())
                    .thenThrow(new RuntimeException("Error interno"));

            // When & Then
            mockMvc.perform(get("/categorias/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.title").value("Error interno del servidor"))
                    .andExpect(jsonPath("$.detail").value("Error interno"));

            verify(categoriaService, times(1)).getAllCategorias();
        }
    }

    @Nested
    @DisplayName("createCategoria")
    class CreateCategoria {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("POST /admin/categorias/ - Rol ADMIN: Debería retornar 201 Created y Location cuando el payload es válido")
        void createCategoria_Success() throws Exception {
            // Given
            String requestJson = """
                    {
                        "nombre": "Edición Limitada"
                    }
                    """;
            Categoria created = Categoria.builder().id(10L).nombre("Edición Limitada").build();
            when(categoriaService.createCategoria(any())).thenReturn(created);

            // When & Then
            mockMvc.perform(post("/admin/categorias/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isCreated())
                    .andExpect(header().string("Location", "/categorias/10"))
                    .andExpect(jsonPath("$.id").value(10))
                    .andExpect(jsonPath("$.nombre").value("Edición Limitada"));

            verify(categoriaService, times(1)).createCategoria(any());
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("POST /admin/categorias/ - Rol ADMIN: Debería retornar 400 Bad Request con ProblemDetail cuando el nombre está vacío")
        void createCategoria_ValidationError() throws Exception {
            // Given
            String invalidJson = """
                    {
                        "nombre": ""
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/admin/categorias/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").exists());

            verifyNoInteractions(categoriaService);
        }

        @Test
        @WithMockUser(roles = "CLIENTE")
        @DisplayName("POST /admin/categorias/ - Rol CLIENTE: Debería retornar 403 Forbidden")
        void createCategoria_Forbidden() throws Exception {
            // Given
            String requestJson = """
                    {
                        "nombre": "Edición Limitada"
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/admin/categorias/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isForbidden());

            verifyNoInteractions(categoriaService);
        }

        @Test
        @DisplayName("POST /admin/categorias/ - Anónimo: Debería retornar 401 Unauthorized")
        void createCategoria_Unauthorized() throws Exception {
            // Given
            String requestJson = """
                    {
                        "nombre": "Edición Limitada"
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/admin/categorias/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(categoriaService);
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("POST /admin/categorias/ - Rol ADMIN: Debería retornar 404 Not Found con ProblemDetail cuando la categoría padre no existe")
        void createCategoria_ParentNotFound() throws Exception {
            // Given
            String requestJson = """
                    {
                        "nombre": "Subcategoría",
                        "categoriaPadreId": 999
                    }
                    """;
            when(categoriaService.createCategoria(any()))
                    .thenThrow(new CategoriaNotFoundException("Categoría padre no encontrada"));

            // When & Then
            mockMvc.perform(post("/admin/categorias/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").value("Categoría padre no encontrada"));

            verify(categoriaService, times(1)).createCategoria(any());
        }
    }
}