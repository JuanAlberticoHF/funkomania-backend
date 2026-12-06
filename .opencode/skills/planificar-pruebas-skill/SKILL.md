---
name: planificar-pruebas-skill
description: Skill to analyze Java/Spring Boot services in the local repository and generate unit test planning (JUnit 5 + Mockito) in Markdown files under ./docs/qa/1-unit-services/, following the GIVEN/WHEN/THEN convention.
---
# Service Test Planning (Local Repository)

This skill analyzes a `ServiceImpl` implementation in Java/Spring Boot and generates its unit test planning (JUnit 5 + Mockito) in `./docs/qa/1-unit-services/[service]/[methodX.md]`.

## Paths and Scope

- **Planning Documents:** `./docs/qa/1-unit-services/[service]/[methodX.md]`
- **Source Code:** `src/main/java/tfg/funkomania/funkomania_api/services/` (interfaces and implementations are in the same directory).
- **DO MODIFY:** Only line 1 of the file (YAML Frontmatter `estado: pendiente de revisar`) and the content under `## Escenarios`.
- **DO NOT MODIFY:** `# Título`, `## DESCRIPCIÓN`, `## CODIGO` (`### Interfaz`, `### Implementación`), `### Contexto`, and `## OBJETIVO`. Never place the Frontmatter above `## Escenarios`.
- **Idempotency:** When processing a full folder, skip files with `estado: pendiente de revisar` or `estado: aprobado` unless explicitly requested.

## Analysis Rules (Mandatory Order)

1. **Main Flow (Success):**
   - **Scenario 1:** Complete happy path.
   - **Scenario 1b:** Mandatory if the method returns `List` or `Set`, testing the return of an empty collection.

2. **Null Parameters (Count Rule $N$):**
   - For each parameter in the signature ($N$), generate **exactly 1 scenario** by setting it to `null` in isolation.
   - If the `null` parameter goes directly to a repository (`findById(null)` or `existsById(null)`), Mockito returns `Optional.empty()` or `false` (not `NullPointerException`), triggering the business exception (`*NotFoundException`). Set this in the `GIVEN`.
   - Reserve `NullPointerException` only when a method/constructor is invoked on the null object, or when a null wrapper object (e.g., `Integer`, `Long`, `Double`) is used in an arithmetic operation or auto-unboxed (e.g., `stock >= quantity` where `quantity` is null).
   - **DO NOT** invent DTO format validations (`@Valid`).

3. **Business and Security Exceptions:**
   - Generate **1 failure scenario** for each `throw` and `.orElseThrow(` in the method.
   - If it uses `SecurityContextHolder.getContext().getAuthentication().getName()`, include a scenario with `getAuthentication()` returning `null` (`NullPointerException`) and another with `getName()` returning `null`.
   - If the method uses `serviceUtils.obtenerUsuarioAutenticado()`, include a scenario where it returns `null` (authentication failure), leading to a `NullPointerException` when accessing its properties.
   - **Prohibition:** Never mock `*NotFoundException` from a method that returns `Optional<T>`; use `Optional.empty()`.

4. **Persistence Failures:**
   - For each write operation (`save`, `delete`, `activar...`), generate **1 scenario** where the mock throws `RuntimeException`, verifying that subsequent operations are not executed (`verify(repo, never())`).

5. **Mock Traceability (GIVEN) and Assertions (THEN):**
   - **Strict Order in GIVEN:** Every scenario that fails at line $K$ of the method **MUST** declare the valid mocks from lines $1$ to $K-1$ in sequential order: (1) `SecurityContextHolder`, (2) `exists*`/`find*` queries, (3) `save()` with an assigned ID if there is a subsequent write.
   - **Exact Java Syntax:** Always use `Optional.of(entity)` or `Optional.empty()` for `Optional` returns. Never write conditionals (*"if the mock..."*) in the `THEN`.
   - **Value Returns:** Verify `assertNotNull(result)`, size (`size()` or `isEmpty()`), and attribute mapping (`assertEquals`).
   - **Void Methods and ArgumentCaptor:** Never use `assertNotNull` on internal local variables. If an entity is created or modified and `save()` is called, use `ArgumentCaptor` in `verify(repo, times(1)).save(captor.capture())`.
   - **Mandatory Dependency Verifications (Indispensable):**
     - **In all scenarios (Success or Failure):** You must verify **ALL** interactions with **every dependency** (repositories, helper services, utils, etc.) present in the method's source code. This includes the final call that returns the result.
     - **Identification:** Use the `### Context` section of the Markdown file to identify all dependencies. Every dependency mentioned there must be verified.
     - **If the interaction occurred:** Use `verify(mock, times(1)).method(...)`.
     - **If the interaction DID NOT occur (because it failed earlier or was skipped):**
       - If the dependency was never touched at all in that scenario, use `verifyNoInteractions(mock)`.
       - If the dependency was touched in previous steps but a subsequent action was not executed due to an exception, use `verify(mock, never()).finalMethod(...)` for the skipped action.
     - **Never** omit dependency verifications. A scenario without `verify` or `verifyNoInteractions` for the involved dependencies is considered incomplete.
   - **Exceptions:** Always include `assertThrows(Class.class, ...)` and `assertEquals("exact message", exception.getMessage())`.

## Pre-Saved Checklist (Single Pass)
Verify before writing the file:
1. Frontmatter `estado: pendiente de revisar` on **line 1** and upper sections intact.
2. Scenario 1b present if it returns `List`/`Set`.
3. $N$ null parameter scenarios present with the correct Mockito exception.
4. All mocks before the failure point (lines $1..K-1$) declared in the `GIVEN` with `Optional.of(...)` where applicable.
5. `ArgumentCaptor` used when an entity is instantiated/modified before `save()`.
6. All scenarios include `verify(..., times(1))` in success and `never()` / `verifyNoInteractions()` in failure, without contradictions.

## Mandatory Output Format

```yaml
---
estado: pendiente de revisar
---
```

Inside `## Escenarios`, use exclusively hyphens (`-`) and leave a line break before `GIVEN`, `WHEN`, and `THEN`. The scenario titles and descriptions must be written in Spanish.

### Escenario X: [Action] - [Condition or Result]
- **GIVEN**:
  - [Input data / real instances]
  - [Sequential mocks of lines 1..K-1 + mock that triggers the scenario]
- **WHEN**:
  - `nombreServicio.nombreMetodo(parametros)` is invoked.
- **THEN**:
  - [Main assertion: `assertNotNull` + `assertEquals`, `ArgumentCaptor`, or `assertThrows` + `getMessage()`]
  - [Verification of performed calls: `verify(..., times(1))`]
  - [Verification of avoided calls in failures: `verify(..., never())` or `verifyNoInteractions(...)`]
```

Base directory for this skill: C:\Users\JuanA\Workspace\Mis proyectos\Funkomania TFG\Funkomania Backend\.opencode\skills\planificar-pruebas-skill
Relative paths in this skill (e.g., scripts/, reference/) are relative to this base directory.
Note: file list is sampled.
