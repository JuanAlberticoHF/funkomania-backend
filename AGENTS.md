# Funkomania Backend Agent Instructions

## Project Context
REST API in Java 21 with Spring Boot for managing a Funko Pop figure e-commerce.

## Tech Stack & Architecture
- **Framework**: Spring Boot (Java 21)
- **Database**: MySQL
- **Architecture**: Controller -> Service -> Repository.
- **Data Handling**: Uses Lombok on entities/DTOs, custom constructors/methods in base `dtos` classes, and Java `record` types.
- **Security**: JWT-based authentication with roles (`USER`, `ADMIN`) accessed via `SecurityContextHolder`.

## Project Structure
Main Path: `src/main/java/tfg/funkomania/funkomania_api`
- **controllers**: API entry points.
- **dtos**: Data Transfer Objects (grouped by domain, plus base/shared DTOs with custom mapping logic).
- **exceptions**: Global and custom exception handling.
- **persistence**: Entities, Enums, Repositories, and Specifications.
- **security**: Security filters and configurations.
- **services**: Business logic interfaces and implementations (`Service` and `ServiceImpl` in the same package).
- **utils**: Helper and utility classes.
- **resources**: Configuration files (`application.yml`, `init.sql`) and templates.

## Development & Execution
- **Build**: Use `./mvnw package -D maven.test.skip` to generate the JAR.
- **Run**: Use `docker-compose up --build` to start the backend and MySQL.
- **Cleanup**: Use `docker-compose down -v` to stop containers and remove volumes.
- **Environment**: Configuration is managed via a `.env` file in the root directory.
- **Database**:
    - MySQL is mapped to port `3307` on the host (to avoid conflicts with local instances).
    - The schema is initialized via `./src/main/resources/init.sql`.
    - Hibernate is set to `ddl-auto: validate`, so the schema must be pre-populated by the init script.
- **Documentation**: Swagger UI is available at `http://localhost:8080/swagger-ui/index.html` for testing endpoints.
- **QA & Testing**:
  - Test specifications (written in Spanish) live in `docs/qa/`.
  - Automated tests live in `src/test/java/tfg/funkomania/funkomania_api`.
  - When asked to generate or verify unit tests, ALWAYS use `test-generation-skill`.
  - If multiple specification files are provided for a single service, the skill will consolidate them into a single test class. During consolidation, ensure each method strictly follows the `deberiaHacerAlgo_CuandoCondicion()` pattern, incorporating the specific scenario name (e.g., `deberiaLanzarException_CuandoProductoNoExiste`).
  - If a discrepancy is found between the production code and the QA specification, the agent must stop and ask for confirmation before proceeding.
  - NEVER modify production code in `src/main/java/`.
- **Error Resolution Strategy**: If a test fails with a `Wanted but not invoked` error, first check if the production code modifies the object before saving. If the instance changed, use `any()` in the verification. If the logic is correct but the mock wasn't called, verify the `// Given` conditions and repository mock configurations.

## Key Constraints & Quirks
- **JWT**: Ensure `JWT_SECRET` is set in `.env`.
- **Naming Strategy**: Uses `PhysicalNamingStrategyStandardImpl` to prevent issues with MySQL casing.
- **Paths**:
    - Entities: `src/main/java/tfg/funkomania/funkomania_api/persistence/entities`
    - Services: `src/main/java/tfg/funkomania/funkomania_api/services`
    - DTOs: Organized by type (e.g., `dtos/carrito_dtos`).
- Do not modify `init.sql` or `pom.xml` unless explicitly instructed.
- Never read and write to the database directly;
- Do not execute destructive operations (like `DELETE` or `DROP`) on the database without proper authorization and backups.
- Do not expose sensitive information (like JWT secrets or database credentials) in logs or error messages.
- Do not execute git commands that could alter the repository state (like `git reset --hard` or `git push --force`) without prior approval.

