## Paso 0: Crear el esqueleto base (Sin tests)

```
Lee @AGENTS.md , la skill @test-generation-skill y los ficheros @src/main/java/tfg/funkomania/funkomania_api/services/ProductoService.java y @src/main/java/tfg/funkomania/funkomania_api/services/ProductoServiceImpl.java .

Crea únicamente el esqueleto base de `ProductoServiceTest` en `src/test/java/tfg/funkomania/funkomania_api/services/ProductoServiceTest.java` siguiendo estas reglas estrictas:
1. Configura `@ExtendWith(MockitoExtension.class)`, `@InjectMocks` para `ProductoServiceImpl` y `@Mock` para todas sus dependencias reales (`IProductoRepository`, `IVistaProductoRepository`, `ICategoriaRepository`, etc.; incluye `SecurityContext` y `Authentication` solo si algún método usa `SecurityContextHolder`).
2. Crea las clases `@Nested` vacías (sin ningún `@Test` dentro todavía) para: `GetAllProductosTests`, `GetAllProductosPaginadosTests`, `GetAllProductosEnOfertaActivosTests`, `GetProductoByIdTests`, `AddProductoTests`, `UpdateProductoTests` y `DeleteProductoTests`.
3. Ejecuta `./mvnw test -Dtest=ProductoServiceTest` usando la herramienta `execute` con JSON válido (`{"command": "./mvnw test -Dtest=ProductoServiceTest"}`) para confirmar que compila sin errores. No generes ningún test todavía.
```

## Paso 1: Método getProductoById

```
Lee @test-generation-skill , @src/main/java/tfg/funkomania/funkomania_api/services/ProductoServiceImpl.java , @src/test/java/tfg/funkomania/funkomania_api/services/ProductoServiceTest.java y únicamente el documento @docs/qa/1-unit-services/ProductoService/obtener_un_producto_por_id.md .

Implementa SOLO los escenarios dentro de `@Nested class GetProductoByIdTests` en `ProductoServiceTest.java`:
1. Inspecciona `VistaProductosCatalogo` y `VistaProductosCatalogoDTOId` en `src/main/java/` para construir una instancia válida en el Escenario 1.
2. Si la herramienta `edit` falla una vez, sobrescribe el fichero completo usando `write`.
3. Ejecuta `./mvnw test -Dtest=ProductoServiceTest` usando `execute` con JSON válido (`{"command": "./mvnw test -Dtest=ProductoServiceTest"}`) y confirma que todos los tests pasan.
```

## Paso 2: Método getAllProductos(String search)

```
Lee @test-generation-skill , @src/main/java/tfg/funkomania/funkomania_api/services/ProductoServiceImpl.java , @src/test/java/tfg/funkomania/funkomania_api/services/ProductoServiceTest.java y únicamente el documento @docs/qa/1-unit-services/ProductoService/obtener_todos_los_productos.md .

Implementa SOLO los escenarios dentro de `@Nested class GetAllProductosTests`:
1. Lee `ServiceUtils.java` en `src/main/java/` para ver la firma exacta de `ServiceUtils.getVistaProductosCatalogoSpecifications(...)` y cómo maneja parámetros `null`.
2. Como `ServiceUtils.getVistaProductosCatalogoSpecifications` es un método `static`, usa `try (MockedStatic<ServiceUtils> serviceUtilsMock = Mockito.mockStatic(ServiceUtils.class))` en los tests para controlar cuándo devuelve una `Specification` mockeada, cuándo devuelve `null` (Escenario 2) y cuándo lanza `NullPointerException` (Escenario 3).
3. Si `edit` falla una vez, sobrescribe el fichero completo usando `write`.
4. Ejecuta `./mvnw test -Dtest=ProductoServiceTest` usando `execute` (`{"command": "./mvnw test -Dtest=ProductoServiceTest"}`) y verifica que todos los tests pasan.
```

## Paso 3: Método getAllProductos(String, Long, Double, Double, Boolean, Pageable)

```
Lee @test-generation-skill , @src/main/java/tfg/funkomania/funkomania_api/services/ProductoServiceImpl.java , @src/test/java/tfg/funkomania/funkomania_api/services/ProductoServiceTest.java y únicamente el documento @docs/qa/1-unit-services/ProductoService/obtener_todos_los_productos_con_filtros.md .

Implementa SOLO los escenarios dentro de `@Nested class GetAllProductosPaginadosTests`:
1. Usa `try (MockedStatic<ServiceUtils> serviceUtilsMock = Mockito.mockStatic(ServiceUtils.class))` para mockear `ServiceUtils.getVistaProductosCatalogoSpecifications(...)`:
   - En el Escenario 1 y 9 devuelve un `Specification<VistaProductosCatalogo>` mockeado.
   - En el Escenario 2 devuelve `null`.
   - En los Escenarios 3 al 8 (parámetros nulos), configura el stub estático para que lance `NullPointerException` (o verifica el comportamiento real de `ServiceUtils`).
2. Usa `new PageImpl<>(List.of(vistaProducto))` para mockear el retorno de `vistaProductoRepository.findAll(...)`.
3. Si `edit` falla una vez, sobrescribe el fichero completo usando `write`.
4. Ejecuta `./mvnw test -Dtest=ProductoServiceTest` usando `execute` (`{"command": "./mvnw test -Dtest=ProductoServiceTest"}`) y confirma que todos los tests pasan.
```

## Paso 4: Método getAllProductosEnOfertaActivos

```
Lee @test-generation-skill , @src/main/java/tfg/funkomania/funkomania_api/services/ProductoServiceImpl.java , @src/test/java/tfg/funkomania/funkomania_api/services/ProductoServiceTest.java y únicamente el documento @docs/qa/1-unit-services/ProductoService/obtener_todos_los_productos_en_oferta_activo_filtros.md .

Implementa SOLO los escenarios dentro de `@Nested class GetAllProductosEnOfertaActivosTests`:
1. Usa `try (MockedStatic<ServiceUtils> serviceUtilsMock = Mockito.mockStatic(ServiceUtils.class))` para mockear `ServiceUtils.getVistaProductosCatalogoSpecifications(...)`:
   - En el Escenario 1 y 8 devuelve un `Specification<VistaProductosCatalogo>` mockeado.
   - En el Escenario 2 devuelve `null`.
   - En los Escenarios 3 al 7 (parámetros nulos), configura el stub estático para que lance `NullPointerException` (o verifica el comportamiento real de `ServiceUtils`).
2. Usa `new PageImpl<>(List.of(vistaProducto))` para mockear el retorno de `vistaProductoRepository.findAllEnOfertaVigenteYActivo(...)`.
3. Si `edit` falla una vez, sobrescribe el fichero completo usando `write`.
4. Ejecuta `./mvnw test -Dtest=ProductoServiceTest` usando `execute` (`{"command": "./mvnw test -Dtest=ProductoServiceTest"}`) y confirma que todos los tests pasan.
```

## Paso 5: Método addProducto

```
Lee @test-generation-skill , @src/main/java/tfg/funkomania/funkomania_api/services/ProductoServiceImpl.java , @src/test/java/tfg/funkomania/funkomania_api/services/ProductoServiceTest.java y únicamente el documento @docs/qa/1-unit-services/ProductoService/añadir_un_producto.md .

Implementa SOLO los escenarios dentro de `@Nested class AddProductoTests`:
1. Revisa los constructores/builders reales de `ProductoDTOIdCategoria`, `Categoria` y `Producto` (especialmente el constructor `new Producto(ProductoDTOIdCategoria)`) en `src/main/java/` para evitar `NullPointerException` internos al mapear campos del DTO.
2. Si `edit` falla una vez, sobrescribe el fichero completo usando `write`.
3. Ejecuta `./mvnw test -Dtest=ProductoServiceTest` usando `execute` (`{"command": "./mvnw test -Dtest=ProductoServiceTest"}`) y confirma que todos los tests pasan.
```

## Paso 6: Método updateProducto

```
Lee @test-generation-skill , @src/main/java/tfg/funkomania/funkomania_api/services/ProductoServiceImpl.java , @src/test/java/tfg/funkomania/funkomania_api/services/ProductoServiceTest.java y únicamente el documento @docs/qa/1-unit-services/ProductoService/actualizar_producto.md .

Implementa SOLO los escenarios dentro de `@Nested class UpdateProductoTests`:
1. Revisa los constructores/builders reales de `ProductoDTOIdCategoria`, `Categoria` y `Producto` en `src/main/java/`.
2. Atención al Escenario 4 (`idProducto` es `null`): verifica cómo responde `productoRepository.existsById(null)` (por defecto un mock boolean devuelve `false` y lanzaría `ProductoNotFoundException` en lugar de `NullPointerException` si no se mockea `when(productoRepository.existsById(null)).thenThrow(new NullPointerException())`). Ajusta el mock en el `// Given` para que cumpla el escenario del plan.
3. Si `edit` falla una vez, sobrescribe el fichero completo usando `write`.
4. Ejecuta `./mvnw test -Dtest=ProductoServiceTest` usando `execute` (`{"command": "./mvnw test -Dtest=ProductoServiceTest"}`) y confirma que todos los tests pasan.
```

## Paso 7: Método deleteProducto

```
Lee @test-generation-skill , @src/main/java/tfg/funkomania/funkomania_api/services/ProductoServiceImpl.java , @src/test/java/tfg/funkomania/funkomania_api/services/ProductoServiceTest.java y únicamente el documento @docs/qa/1-unit-services/ProductoService/eliminar_producto.md .

Implementa SOLO los escenarios dentro de `@Nested class DeleteProductoTests`:
1. Atención al Escenario 4 (`idProducto` es `null`): por defecto en Mockito, `productoRepository.existsById(null)` devuelve `false` (lanzando `ProductoNotFoundException` en vez de `NullPointerException`). Configura `when(productoRepository.existsById(null)).thenThrow(new NullPointerException())` en el `// Given` para cumplir con la expectativa del plan.
2. Si `edit` falla una vez, sobrescribe el fichero completo usando `write`.
3. Ejecuta `./mvnw test -Dtest=ProductoServiceTest` usando `execute` (`{"command": "./mvnw test -Dtest=ProductoServiceTest"}`) y confirma que toda la suite completa pasa en verde.
```