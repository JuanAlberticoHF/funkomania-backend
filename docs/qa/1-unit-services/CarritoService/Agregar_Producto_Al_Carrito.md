---
estado: finalizado
---

## DESCRIPCIÓN

Agrega un producto al carrito del usuario, especificando el ID del producto y la cantidad deseada.

## CÓDIGO

### Interfaz

```java
VistaCarritoTotalesContenidoDTOId agregarProductoAl carrito(Long idProducto, Integer cantidad);
```

### Implementación

```java
public VistaCarritoTotalesContenidoDTOId agregarProductoAlCarrito(Long idProducto, Integer cantidad) {
   Producto producto = productoRepository.findById(idProducto).orElseThrow(() -> new ProductoNotFoundException(
           "Producto deseado no encontrado"));

   if (cantidad == null) cantidad = 1;

   Usuario usuario = serviceUtils.obtenerUsuarioAutenticado();

   Carrito carritoUsuario = usuario.getCarrito();

   if (carritoUsuario == null) {
      usuario = serviceUtils.crearCarritoParaUsuario(usuario);
      carritoUsuario = usuario.getCarrito();
   }

   DetalleCarrito detalleCarrito = detalleCarritoRepository.findById(
           new DetalleCarritoId(carritoUsuario.getIdCarrito(), idProducto)).orElse(null);

   if (detalleCarrito == null) {
      detalleCarritoRepository.agregarProductoAlCarrito(usuario.getIdUsuario(), producto.getId(), cantidad);
   } else {
      Integer nuevaCantidad = detalleCarrito.getCantidad() + cantidad;

      detalleCarrito.setCantidad(nuevaCantidad);

      detalleCarritoRepository.save(detalleCarrito);
   }

   carritoRepository.updateFechaActualizacionByIdCarrito(carritoUsuario.getIdCarrito());

   entityManager.flush();
   entityManager.clear();

   return serviceUtils.obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito());
}
```

### Contexto

- `serviceUtils.obtenerUsuarioAutenticado()`: Método auxiliar que devuelve un objeto Usuario con la información del usuario autenticado.
- `serviceUtils.crearCarritoParaUsuario()`: Método auxiliar que crea un nuevo carrito a partir del usuario y devuelve el usuario con el carrito creado.
- `serviceUtils.obtenerCarritoCompletoDelUsuario()`: Método auxiliar que obtiene el carrito completo del usuario y devuelve un objeto VistaCarritoTotalesContenidoDTOId.
- `DetalleCarrito`: Elementos del carrito de compras del usuario.

## OBJETIVO

Verificar que un producto ha sido añadido al carrito del usuario.

## ESCENARIOS

### Escenario 1: Agregar producto nuevo - Éxito
- **GIVEN**:
  - `idProducto` = 1L, `cantidad` = 5
  - `productoRepository.findById(1L)` retorna `Optional.of(producto)`
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `usuario` con `carritoUsuario`
  - `detalleCarritoRepository.findById(new DetalleCarritoId(carritoUsuario.getIdCarrito(), 1L))` retorna `Optional.empty()`
- **WHEN**:
  - `servicio.agregarProductoAlCarrito(1L, 5)` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(productoRepository, times(1)).findById(1L)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
  - `verify(detalleCarritoRepository, times(1)).agregarProductoAlCarrito(usuario.getIdUsuario(), producto.getId(), 5)`
  - `verify(carritoRepository, times(1)).updateFechaActualizacionByIdCarrito(carritoUsuario.getIdCarrito())`
  - `verify(serviceUtils, times(1)).obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito())`

### Escenario 2: Error - Producto no encontrado
- **GIVEN**:
  - `idProducto` = null, `cantidad` = 5
  - `productoRepository.findById(null)` retorna `Optional.empty()`
- **WHEN**:
  - `servicio.agregarProductoAlCarrito(null, 5)` es invocado.
- **THEN**:
  - `assertThrows(ProductoNotFoundException.class, () -> servicio.agregarProductoAlCarrito(null, 5))`
  - `assertEquals("Producto deseado no encontrado", exception.getMessage())`
  - `verify(productoRepository, times(1)).findById(null)`
  - `verifyNoInteractions(detalleCarritoRepository)`
  - `verifyNoInteractions(carritoRepository)`

### Escenario 3: Agregar producto - Carrito no existe (Creación automática)
- **GIVEN**:
  - `idProducto` = 1L, `cantidad` = 5
  - `productoRepository.findById(1L)` retorna `Optional.of(producto)`
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `usuario` donde `usuario.getCarrito()` es null
  - `serviceUtils.crearCarritoParaUsuario(usuario)` retorna `usuario` con un nuevo `carritoUsuario`
  - `detalleCarritoRepository.findById(...)` retorna `Optional.empty()`
- **WHEN**:
  - `servicio.agregarProductoAlCarrito(1L, 5)` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(productoRepository, times(1)).findById(1L)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
  - `verify(serviceUtils, times(1)).crearCarritoParaUsuario(usuario)`
  - `verify(detalleCarritoRepository, times(1)).agregarProductoAlCarrito(usuario.getIdUsuario(), producto.getId(), 5)`
  - `verify(carritoRepository, times(1)).updateFechaActualizacionByIdCarrito(carritoUsuario.getIdCarrito())`
  - `verify(serviceUtils, times(1)).obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito())`

### Escenario 4: Agregar producto existente - Error en persistencia (save)
- **GIVEN**:
  - `idProducto` = 1L, `cantidad` = 5
  - `productoRepository.findById(1L)` retorna `Optional.of(producto)`
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `usuario` con `carritoUsuario`
  - `detalleCarritoRepository.findById(new DetalleCarritoId(carritoUsuario.getIdCarrito(), 1L))` retorna `Optional.of(detalleCarrito)`
  - `detalleCarritoRepository.save(detalleCarrito)` lanza `RuntimeException`
- **WHEN**:
  - `servicio.agregarProductoAlCarrito(1L, 5)` es invocado.
- **THEN**:
  - `assertThrows(RuntimeException.class, () -> servicio.agregarProductoAlCarrito(1L, 5))`
  - `verify(productoRepository, times(1)).findById(1L)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
  - `verify(detalleCarritoRepository, times(1)).save(any())`
  - `verify(carritoRepository, never()).updateFechaActualizacionByIdCarrito(any())`

### Escenario 5: Agregar producto nuevo - Error en persistencia (agregarProductoAlCarrito)
- **GIVEN**:
  - `idProducto` = 1L, `cantidad` = 5
  - `productoRepository.findById(1L)` retorna `Optional.of(producto)`
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `usuario` con `carritoUsuario`
  - `detalleCarritoRepository.findById(...)` retorna `Optional.empty()`
  - `detalleCarritoRepository.agregarProductoAlCarrito(...)` lanza `RuntimeException`
- **WHEN**:
  - `servicio.agregarProductoAlCarrito(1L, 5)` es invocado.
- **THEN**:
  - `assertThrows(RuntimeException.class, () -> servicio.agregarProductoAlCarrito(1L, 5))`
  - `verify(productoRepository, times(1)).findById(1L)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
  - `verify(detalleCarritoRepository, times(1)).agregarProductoAlCarrito(any(), any(), any())`
  - `verifyNoInteractions(carritoRepository)`

### Escenario 6: Error - Fallo de autenticación
- **GIVEN**:
  - `idProducto` = 1L
  - `productoRepository.findById(1L)` retorna `Optional.of(producto)`
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `null`
- **WHEN**:
  - `servicio.agregarProductoAlCarrito(1L, 5)` es invocado.
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> servicio.agregarProductoAlCarrito(1L, 5))`
  - `verify(productoRepository, times(1)).findById(1L)`
  - `verifyNoInteractions(detalleCarritoRepository)`
  - `verifyNoInteractions(carritoRepository)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
