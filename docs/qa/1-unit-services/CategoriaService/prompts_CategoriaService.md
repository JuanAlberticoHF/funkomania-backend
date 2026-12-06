## Paso 0: Crear el esqueleto base (Sin tests)
```
Lee @AGENTS.md , la skill @test-generation-skill y los ficheros @src/main/java/tfg/funkomania/funkomania_api/services/CategoriaService.java y @src/main/java/tfg/funkomania/funkomania_api/services/CategoriaServiceImpl.java .

Crea únicamente el esqueleto base de `CategoriaServiceTest` en `src/test/java/tfg/funkomania/funkomania_api/services/CategoriaServiceTest.java` siguiendo estas reglas estrictas:
1. Configura `@ExtendWith(MockitoExtension.class)`, `@InjectMocks` para `CategoriaServiceImpl` y `@Mock` para todas sus dependencias reales (`ICategoriaRepository`, etc.; incluye `SecurityContext` y `Authentication` solo si la clase usa `SecurityContextHolder`).
2. Crea las clases `@Nested` vacías (sin ningún `@Test` dentro todavía) para: `GetAllCategoriasTests`, `ObtenerListadoCategoriasConProductosAsociadosTests`, `ObtenerProductosAsociadosDeUnaCategoriaTests`, `CrearCategoriaTests`, `ActualizarCategoriaTests` y `EliminarCategoriaTests`.
3. Ejecuta `./mvnw test -Dtest=CategoriaServiceTest` usando la herramienta `execute` con JSON válido (`{"command": "./mvnw test -Dtest=CategoriaServiceTest"}`) para confirmar que compila sin errores. No generes ningún test todavía.
```

## Paso 1: Método getAllCategorias

```
Lee @test-generation-skill , @src/main/java/tfg/funkomania/funkomania_api/services/CategoriaServiceImpl.java , @src/test/java/tfg/funkomania/funkomania_api/services/CategoriaServiceTest.java y únicamente el documento @docs/qa/1-unit-services/CategoriaService/Obtener_todas_las_categorías.md .

Implementa SOLO los escenarios dentro de `@Nested class GetAllCategoriasTests` en `CategoriaServiceTest.java`:
1. Revisa los constructores o builders reales de `Categoria` en `src/main/java/` antes de instanciar la lista de 3 categorías.
2. Si la herramienta `edit` falla una vez, sobrescribe el fichero completo usando `write`.
3. Ejecuta `./mvnw test -Dtest=CategoriaServiceTest` usando `execute` con JSON válido (`{"command": "./mvnw test -Dtest=CategoriaServiceTest"}`) y confirma que todos los tests pasan.
```

## Paso 2: Método obtenerListadoCategoriasConProductosAsociados

```
Lee @test-generation-skill , @src/main/java/tfg/funkomania/funkomania_api/services/CategoriaServiceImpl.java , @src/test/java/tfg/funkomania/funkomania_api/services/CategoriaServiceTest.java y únicamente el documento @docs/qa/1-unit-services/CategoriaService/Obtener_Listado_de_Categorías_Con_Productos_Asociados.md .

Implementa SOLO los escenarios dentro de `@Nested class ObtenerListadoCategoriasConProductosAsociadosTests`:
1. Inspecciona el constructor de `CategoriaDTOIdProductosAsociados` y la entidad `Categoria` en `src/main/java/` para asegurar que los campos que lee el mapeo (ej. lista de productos asociados) estén inicializados y no lancen `NullPointerException` al ejecutarse `CategoriaDTOIdProductosAsociados::new`.
2. Si `edit` falla una vez, sobrescribe el fichero completo usando `write`.
3. Ejecuta `./mvnw test -Dtest=CategoriaServiceTest` usando `execute` (`{"command": "./mvnw test -Dtest=CategoriaServiceTest"}`) y verifica que todos los tests pasan.
```

## Paso 3: Método obtenerProductosAsociadosDeUnaCategoria

```
Lee @test-generation-skill , @src/main/java/tfg/funkomania/funkomania_api/services/CategoriaServiceImpl.java , @src/test/java/tfg/funkomania/funkomania_api/services/CategoriaServiceTest.java y únicamente el documento @docs/qa/1-unit-services/CategoriaService/Obtener_Productos_Asociados_de_una_Categoría.md .

Implementa SOLO los escenarios dentro de `@Nested class ObtenerProductosAsociadosDeUnaCategoriaTests`:
1. Inspecciona `Categoria`, `Producto` (o la entidad que devuelva `categoria.getProductosAsociados()`) y el constructor de `VistaProductosCatalogoDTOId` en `src/main/java/` para que el Escenario 1 tenga 2 elementos válidos y no falle el mapeo `.map(VistaProductosCatalogoDTOId::new)`.
2. Si `edit` falla una vez, sobrescribe el fichero completo usando `write`.
3. Ejecuta `./mvnw test -Dtest=CategoriaServiceTest` usando `execute` (`{"command": "./mvnw test -Dtest=CategoriaServiceTest"}`) y confirma que todos los tests pasan.
```

## Paso 4: Método crearCategoria

```
Lee @test-generation-skill , @src/main/java/tfg/funkomania/funkomania_api/services/CategoriaServiceImpl.java , @src/test/java/tfg/funkomania/funkomania_api/services/CategoriaServiceTest.java y únicamente el documento @docs/qa/1-unit-services/CategoriaService/Crear_Categoría.md .

Implementa SOLO los escenarios dentro de `@Nested class CrearCategoriaTests`:
1. Revisa los componentes reales del record/DTO `CategoriaDTORequest` y los constructores de `Categoria` en `src/main/java/`.
2. Atención al Escenario 2 (`idCategoriaPadre` es `null`): en el plan aparece por error `verifyNoInteractions(categoriaRepository)` junto a `verify(categoriaRepository, times(1)).save(...)`. Sustituye `verifyNoInteractions` por `verify(categoriaRepository, never()).findById(any())` para verificar que no busca categoría padre pero sí guarda la nueva categoría.
3. Si `edit` falla una vez, sobrescribe el fichero completo usando `write`.
4. Ejecuta `./mvnw test -Dtest=CategoriaServiceTest` usando `execute` (`{"command": "./mvnw test -Dtest=CategoriaServiceTest"}`) y confirma que todos los tests pasan.
```

## Paso 5: Método actualizarCategoria

```
Lee @test-generation-skill , @src/main/java/tfg/funkomania/funkomania_api/services/CategoriaServiceImpl.java , @src/test/java/tfg/funkomania/funkomania_api/services/CategoriaServiceTest.java y únicamente el documento @docs/qa/1-unit-services/CategoriaService/Actualizar_Categoria.md .

Implementa SOLO los escenarios dentro de `@Nested class ActualizarCategoriaTests`:
1. Atención al Escenario 3 (`categoriaDTORequest` es `null`): en `CategoriaServiceImpl`, `categoriaRepository.findById(idCategoria)` se ejecuta ANTES de acceder a `categoriaDTORequest`. Mockea `categoriaRepository.findById(1L)` devolviendo `Optional.of(categoria)` en ese escenario para que se lance `NullPointerException` al leer `categoriaDTORequest` y no `CategoriaNotFoundException`.
2. Revisa `CategoriaDTORequest` y `Categoria` en `src/main/java/`.
3. Si `edit` falla una vez, sobrescribe el fichero completo usando `write`.
4. Ejecuta `./mvnw test -Dtest=CategoriaServiceTest` usando `execute` (`{"command": "./mvnw test -Dtest=CategoriaServiceTest"}`) y confirma que todos los tests pasan.
```

## Paso 6: Método eliminarCategoria

```
Lee @test-generation-skill , @src/main/java/tfg/funkomania/funkomania_api/services/CategoriaServiceImpl.java , @src/test/java/tfg/funkomania/funkomania_api/services/CategoriaServiceTest.java y únicamente el documento @docs/qa/1-unit-services/CategoriaService/Eliminar_Categoría.md .

Implementa SOLO los escenarios dentro de `@Nested class EliminarCategoriaTests`:
1. Revisa los constructores reales de `Categoria`, `CategoriaNotFoundException` y `CategoriaConProductosException` en `src/main/java/`.
2. Si `edit` falla una vez, sobrescribe el fichero completo usando `write`.
3. Ejecuta `./mvnw test -Dtest=CategoriaServiceTest` usando `execute` (`{"command": "./mvnw test -Dtest=CategoriaServiceTest"}`) y verifica que toda la suite completa pasa en verde.
```