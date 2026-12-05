---
estado: pendiente de revisar
---
# Crear Pedido desde Carrito

## Descripción
Crea un nuevo pedido a partir del carrito de compras del usuario autenticado.

## Código
### Interfaz
```java
CrearPedidoResponseDTO crearPedidoDesdeCarrito(CrearPedidoRequestDTO datosCrearPedido);
```

### Implementación
```java
public CrearPedidoResponseDTO crearPedidoDesdeCarrito(CrearPedidoRequestDTO datosCrearPedido) {
    Usuario usuario = serviceUtils.obtenerUsuarioAutenticado();
    Carrito carritoUsuario = usuario.getCarrito();
    if (carritoUsuario.getDetalleCarrito().isEmpty()) {
        throw new CarritoVacioException("El carrito de compras está vacío. No se puede crear un pedido.");
    }
    pedidoRepository.crearPedidoDesdeCarrito(
            usuario.getIdUsuario(),
            datosCrearPedido.idDireccion(),
            datosCrearPedido.idMetodoPago(),
            datosCrearPedido.comentarios()
    );
    entityManager.flush();
    entityManager.clear();
    Pedido pedidoCreado = pedidoRepository.obtenerElUltimoPedidoDelUsuario(usuario.getIdUsuario());
    if (pedidoCreado == null) {
        throw new PedidoNotFoundException("No se pudo crear el pedido. Por favor, inténtalo de nuevo.");
    }
    notificacionServiceImpl.generarNotificacion(usuario.getIdUsuario(), TipoNotificacionEnum.COMPRA);
    return new CrearPedidoResponseDTO(pedidoCreado.getIdPedido(), pedidoCreado.getCodigoPedido(), "Pedido creado exitosamente.");
}
```

## Contexto
- `serviceUtils.obtenerUsuarioAutenticado()`: Método auxiliar que obtiene el usuario autenticado y su información.

## Objetivo
Verificar que se crea el pedido a partir del carrito.

## Escenarios

### Escenario 1: Caso de éxito
- **GIVEN**:
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `new Usuario(1L, "user@example.com")`
  - El usuario tiene un carrito con detalles (no vacío).
  - `pedidoRepository.crearPedidoDesdeCarrito(1L, "dir", "pag", "com")` es exitoso.
  - `pedidoRepository.obtenerElUltimoPedidoDelUsuario(1L)` retorna `Optional.of(new Pedido(500L, "COD-123"))`

- **WHEN**:
  - `pedidoService.crearPedidoDesdeCarrito(new CrearPedidoRequestDTO("dir", "pag", "com"))` es invocado.

- **THEN**:
  - `assertNotNull(resultado)`
  - `assertEquals(500L, resultado.idPedido())`
  - `assertEquals("COD-123", resultado.codigoPedido())`
  - `verify(pedidoRepository, times(1)).crearPedidoDesdeCarrito(1L, "dir", "pag", "com")`
  - `verify(pedidoRepository, times(1)).obtenerElUltimoPedidoDelUsuario(1L)`
  - `verify(notificacionServiceImpl, times(1)).generarNotificacion(1L, TipoNotificacionEnum.COMPRA)`

### Escenario 2: Carrito vacío
- **GIVEN**:
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `new Usuario(1L, "user@example.com")`
  - El usuario tiene un carrito sin detalles.

- **WHEN**:
  - `pedidoService.crearPedidoDesdeCarrito(new CrearPedidoRequestDTO("dir", "pag", "com"))` es invocado.

- **THEN**:
  - `assertThrows(CarritoVacioException.class, ...)`
  - `assertEquals("El carrito de compras está vacío. No se puede crear un pedido.", exception.getMessage())`
  - `verifyNoInteractions(pedidoRepository)`
  - `verifyNoInteractions(notificacionServiceImpl)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`

### Escenario 3: Parámetros nulos (datosCrearPedido nulo)
- **GIVEN**:
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `new Usuario(1L, "user@example.com")`
  - `datosCrearPedido` es `null`

- **WHEN**:
  - `pedidoService.crearPedidoDesdeCarrito(null)` es invocado.

- **THEN**:
  - `assertThrows(NullPointerException.class, ...)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
  - `verifyNoInteractions(pedidoRepository)`
  - `verifyNoInteractions(notificacionServiceImpl)`

### Escenario 4: Pedido no creado (repositorio retorna null)
- **GIVEN**:
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `new Usuario(1L, "user@example.com")`
  - `pedidoRepository.crearPedidoDesdeCarrito(1L, "dir", "pag", "com")` es exitoso.
  - `pedidoRepository.obtenerElUltimoPedidoDelUsuario(1L)` retorna `null`

- **WHEN**:
  - `pedidoService.crearPedidoDesdeCarrito(new CrearPedidoRequestDTO("dir", "pag", "com"))` es invocado.

- **THEN**:
  - `assertThrows(PedidoNotFoundException.class, ...)`
  - `assertEquals("No se pudo crear el pedido. Por favor, inténtalo de nuevo.", exception.getMessage())`
  - `verify(pedidoRepository, times(1)).crearPedidoDesdeCarrito(1L, "dir", "pag", "com")`
  - `verify(pedidoRepository, times(1)).obtenerElUltimoPedidoDelUsuario(1L)`
  - `verifyNoInteractions(notificacionServiceImpl)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`

### Escenario 5: Error de persistencia al crear pedido
- **GIVEN**:
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `new Usuario(1L, "user@example.com")`
  - `pedidoRepository.crearPedidoDesdeCarrito(1L, "dir", "pag", "com")` lanza `RuntimeException`

- **WHEN**:
  - `pedidoService.crearPedidoDesdeCarrito(new CrearPedidoRequestDTO("dir", "pag", "com"))` es invocado.

- **THEN**:
  - `assertThrows(RuntimeException.class, ...)`
  - `verify(pedidoRepository, times(1)).crearPedidoDesdeCarrito(1L, "dir", "pag", "com")`
  - `verifyNoInteractions(notificacionServiceImpl)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`

### Escenario 6: Error de autenticación
- **GIVEN**:
  - `serviceUtils.obtenerUsuarioAutenticado()` lanza `NullEmailAutenticationException`

- **WHEN**:
  - `pedidoService.crearPedidoDesdeCarrito(new CrearPedidoRequestDTO("dir", "pag", "com"))` es invocado.

- **THEN**:
  - `assertThrows(NullEmailAutenticationException.class, ...)`
  - `verifyNoInteractions(pedidoRepository)`
  - `verifyNoInteractions(notificacionServiceImpl)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
