## Paso 0: Crear el esqueleto base (Sin tests)

```
Lee @AGENTS.md , la skill @test-generation-skill y los ficheros @src/main/java/tfg/funkomania/funkomania_api/services/PedidoAdminService.java y @src/main/java/tfg/funkomania/funkomania_api/services/PedidoServiceImpl.java .

Crea únicamente el esqueleto base de `PedidoAdminServiceTest` en `src/test/java/tfg/funkomania/funkomania_api/services/PedidoAdminServiceTest.java` siguiendo estas reglas estrictas:
1. Ignora por completo los métodos de la interfaz `PedidoService` (céntrate solo en `PedidoAdminService`).
2. Configura `@ExtendWith(MockitoExtension.class)`, `@InjectMocks` para `PedidoServiceImpl` y `@Mock` para todas sus dependencias reales (incluyendo `EntityManager`, `NotificacionServiceImpl`, repositorios y vistas; incluye `SecurityContext` y `Authentication` solo si algún método de admin usa `SecurityContextHolder`).
3. Crea las clases `@Nested` vacías (sin ningún `@Test` dentro todavía) para: `GetAllPedidosAdminTests`, `ObtenerPedidoEnAdminPorIdTests`, `CrearPedidoParaUsuarioTests`, `ActualizarDatosPedidoTests`, `AgregarUnNuevoProductoAlPedidoTests`, `ActualizarDatosDetallePedidoTests` y `EliminarDetallePedidoTests`.
4. Ejecuta `./mvnw test -Dtest=PedidoAdminServiceTest` usando la herramienta `execute` con JSON válido (`{"command": "./mvnw test -Dtest=PedidoAdminServiceTest"}`) para confirmar que compila sin errores. No generes ningún test todavía.
```

## Paso 1: Método obtenerPedidoEnAdminPorId

```
Lee @test-generation-skill , @src/main/java/tfg/funkomania/funkomania_api/services/PedidoServiceImpl.java , @src/test/java/tfg/funkomania/funkomania_api/services/PedidoAdminServiceTest.java y únicamente el documento @docs/qa/1-unit-services/PedidoAdminService/obtener_un_pedido_por_id_admin.md .

Implementa SOLO los escenarios dentro de `@Nested class ObtenerPedidoEnAdminPorIdTests` en `PedidoAdminServiceTest.java`:
1. Inspecciona en `src/main/java/` los tipos reales de `VistaPedidoTotales`, la entidad que devuelve `vistaDetallePedidoRepository.findByIdPedido(...)` y el constructor de `PedidoCompletoDTOId`.
2. Si la herramienta `edit` falla una vez, sobrescribe el fichero completo usando `write`.
3. Ejecuta `./mvnw test -Dtest=PedidoAdminServiceTest` usando `execute` con JSON válido (`{"command": "./mvnw test -Dtest=PedidoAdminServiceTest"}`) y confirma que todos los tests pasan.
```

## Paso 2: Método getAllPedidosAdmin

```
Lee @test-generation-skill , @src/main/java/tfg/funkomania/funkomania_api/services/PedidoServiceImpl.java , @src/test/java/tfg/funkomania/funkomania_api/services/PedidoAdminServiceTest.java y únicamente el documento @docs/qa/1-unit-services/PedidoAdminService/obtener_todos_los_pedidos_admin.md .

Implementa SOLO los escenarios dentro de `@Nested class GetAllPedidosAdminTests`:
1. Revisa `VistaPedidosAdmin`, `VistaPedidosAdminDTOId`, `EstadoPedidoEnum` y `EstadoPagoEnum` en `src/main/java/` para construir instancias válidas.
2. En todos los `when(...)`, usa `vistaPedidosAdminRepository.findAll(any(Specification.class))` (no pases `Specification.anyOf()` dentro del `when`, ya que cada llamada crea una instancia distinta y Mockito devolvería lista vacía).
3. Si `edit` falla una vez, sobrescribe el fichero completo usando `write`.
4. Ejecuta `./mvnw test -Dtest=PedidoAdminServiceTest` usando `execute` (`{"command": "./mvnw test -Dtest=PedidoAdminServiceTest"}`) y verifica que todos los tests pasan.
```

## Paso 3: Método crearPedidoParaUsuario

```
Lee @test-generation-skill , @src/main/java/tfg/funkomania/funkomania_api/services/PedidoServiceImpl.java , @src/test/java/tfg/funkomania/funkomania_api/services/PedidoAdminServiceTest.java y únicamente el documento @docs/qa/1-unit-services/PedidoAdminService/crear_pedido_para_un_usuario_admin.md .

Implementa SOLO los escenarios dentro de `@Nested class CrearPedidoParaUsuarioTests`:
1. Revisa los componentes reales de `CrearPedidoAdminRequestDTO` y el DTO interno de productos, así como `Usuario`, `Direccion`, `MetodoPago`, `Producto`, `EstadoPedidoEnum` y `EstadoPagoEnum` en `src/main/java/`.
2. Atención al Escenario 1 (éxito): `crearPedidoParaUsuario` retorna `void`, así que NO escribas `assertNotNull(resultado)`. Asegúrate de que `direccion.getUsuario()` tiene el mismo `idUsuario` que `usuario`.
3. Si `edit` falla una vez, sobrescribe el fichero completo usando `write`.
4. Ejecuta `./mvnw test -Dtest=PedidoAdminServiceTest` usando `execute` (`{"command": "./mvnw test -Dtest=PedidoAdminServiceTest"}`) y confirma que todos los tests pasan.
```

## Paso 4: Método actualizarDatosPedido

```
Lee @test-generation-skill , @src/main/java/tfg/funkomania/funkomania_api/services/PedidoServiceImpl.java , @src/test/java/tfg/funkomania/funkomania_api/services/PedidoAdminServiceTest.java y únicamente el documento @docs/qa/1-unit-services/PedidoAdminService/actualizar_datos_de_un_pedido_admin.md .

Implementa SOLO los escenarios dentro de `@Nested class ActualizarDatosPedidoTests`:
1. Inspecciona `EstadoPedidoEnum` y `EstadoPagoEnum` en `src/main/java/` para usar valores reales del enum en los tests (el documento menciona `APROBADO` como ejemplo, verifica si existe o usa un valor válido del enum).
2. Atención a los Escenarios 1 y 2 (éxito): al final del método se invoca internamente `obtenerPedidoEnAdminPorId(idPedido)`. Por ello:
   - `pedidoRepository.findById(1L)` se llama 2 veces (`times(2)`), no 1.
   - Mockea `vistaPedidoTotalesRepository.findByIdPedido(1L)` y `vistaDetallePedidoRepository.findByIdPedido(1L)` para que `obtenerPedidoEnAdminPorId` devuelva un `PedidoCompletoDTOId` no nulo.
   - En el Escenario 1, asegúrate de que `pedido.getUsuario()` no sea nulo para que `pedido.getUsuario().getIdUsuario()` no lance `NullPointerException`.
3. Si `edit` falla una vez, sobrescribe el fichero completo usando `write`.
4. Ejecuta `./mvnw test -Dtest=PedidoAdminServiceTest` usando `execute` (`{"command": "./mvnw test -Dtest=PedidoAdminServiceTest"}`) y confirma que todos los tests pasan.
```

## Paso 5: Método agregarUnNuevoProductoAlPedido
```
Lee @test-generation-skill , @src/main/java/tfg/funkomania/funkomania_api/services/PedidoServiceImpl.java , @src/test/java/tfg/funkomania/funkomania_api/services/PedidoAdminServiceTest.java y únicamente el documento @docs/qa/1-unit-services/PedidoAdminService/agregar_un_nuevo_producto_al_pedido_admin.md .

Implementa SOLO los escenarios dentro de `@Nested class AgregarUnNuevoProductoAlPedidoTests`:
1. Inspecciona `AdminAgregarLineaPedidoRequestDTO`, `Pedido`, `Producto`, `DetallePedido` y `DetallePedidoId` en `src/main/java/`.
2. Atención a los Escenarios 1 y 2 (éxito): el método llama al final a `obtenerPedidoEnAdminPorId(pedido.getIdPedido())`. Por ello:
   - `pedidoRepository.findById(1L)` se llama 2 veces (`times(2)`).
   - Mockea `vistaPedidoTotalesRepository.findByIdPedido(1L)` y `vistaDetallePedidoRepository.findByIdPedido(1L)` para que retorne un `PedidoCompletoDTOId` válido.
3. Si `edit` falla una vez, sobrescribe el fichero completo usando `write`.
4. Ejecuta `./mvnw test -Dtest=PedidoAdminServiceTest` usando `execute` (`{"command": "./mvnw test -Dtest=PedidoAdminServiceTest"}`) y confirma que todos los tests pasan.
```

## Paso 6: Método actualizarDatosDetallePedido
```
Lee @test-generation-skill , @src/main/java/tfg/funkomania/funkomania_api/services/PedidoServiceImpl.java , @src/test/java/tfg/funkomania/funkomania_api/services/PedidoAdminServiceTest.java y únicamente el documento @docs/qa/1-unit-services/PedidoAdminService/actualizar_detallepedido_de_un_pedido_admin.md .

Implementa SOLO los escenarios dentro de `@Nested class ActualizarDatosDetallePedidoTests`:
1. Lee la implementación real completa de `actualizarDatosDetallePedido` directamente en `PedidoServiceImpl.java` (el snippet del `.md` está incompleto) e inspecciona `AdminUpdateProductoPedidoRequestDTO`, `DetallePedido`, `DetallePedidoId` y `Producto`.
2. Atención a los Escenarios 1 y 2 (éxito):
   - Revisa la lógica real de aumento/reducción de cantidad en `PedidoServiceImpl.java` para configurar correctamente `detalle.getCantidad()`, `producto.getStock()` y `datosActualizarDetallePedido.cantidad()`.
   - Como el método llama internamente a `obtenerPedidoEnAdminPorId(idPedido)`, `pedidoRepository.findById(1L)` se invoca 2 veces (`times(2)`). Mockea también `vistaPedidoTotalesRepository.findByIdPedido(1L)` y `vistaDetallePedidoRepository.findByIdPedido(1L)`.
3. Atención al Escenario 4 (Stock insuficiente): comprueba en `PedidoServiceImpl.java` el mensaje exacto que lanza `InsufficientStockException` para el `assertEquals`.
4. Si `edit` falla una vez, sobrescribe el fichero completo usando `write`.
5. Ejecuta `./mvnw test -Dtest=PedidoAdminServiceTest` usando `execute` (`{"command": "./mvnw test -Dtest=PedidoAdminServiceTest"}`) y confirma que todos los tests pasan.
```

## Paso 7: Método eliminarDetallePedido
```
Lee @test-generation-skill , @src/main/java/tfg/funkomania/funkomania_api/services/PedidoServiceImpl.java , @src/test/java/tfg/funkomania/funkomania_api/services/PedidoAdminServiceTest.java y únicamente el documento @docs/qa/1-unit-services/PedidoAdminService/eliminar_detallepedido_de_un_pedido.md .

Implementa SOLO los escenarios dentro de `@Nested class EliminarDetallePedidoTests`:
1. Atención al Escenario 1 (éxito): `eliminarDetallePedido` devuelve `void`, por lo que NO escribas `assertNotNull(resultado)`. Asegúrate de que el objeto `detalle` mockeado tenga un `Producto` asociado con `stock` y `cantidad` no nulos para que `producto.getStock() + detalle.getCantidad()` no lance `NullPointerException`.
2. Atención a los Escenarios 3, 4 y 5: asegúrate igualmente de que `detalle.getProducto()` tenga `stock` y `cantidad` inicializados antes de llegar a `productoRepository.save(producto)` o `pedidoRepository.findById(1L)`.
3. Si `edit` falla una vez, sobrescribe el fichero completo usando `write`.
4. Ejecuta `./mvnw test -Dtest=PedidoAdminServiceTest` usando `execute` (`{"command": "./mvnw test -Dtest=PedidoAdminServiceTest"}`) y confirma que toda la suite completa pasa en verde.
```
