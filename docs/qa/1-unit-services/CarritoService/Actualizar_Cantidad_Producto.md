---
estado: finalizado
---

## DESCRIPCIÓN

Actualiza la cantidad de un producto específico en el carrito del usuario.

## CODIGO

### Interfaz

```java
VistaCarritoTotalesContenidoDTOId actualizarCantidadProducto(Long idProducto, Integer cantidad);
```

### Implementación

```java
public VistaCarritoTotalesContenidoDTOId actualizarCantidadProducto(Long idProducto, Integer cantidad) {
   Producto producto = productoRepository.findById(idProducto).orElseThrow(() -> new ProductoNotFoundException(
           "Producto deseado no encontrado"));

   Usuario usuario = serviceUtils.obtenerUsuarioAutenticado();

   Carrito carritoUsuario = usuario.getCarrito();

   if (carritoUsuario == null) throw new CarritoNotFoundException("Carrito no encontrado");

   DetalleCarrito detalleCarrito = detalleCarritoRepository.findById(
           new DetalleCarritoId(carritoUsuario.getIdCarrito(), idProducto)
   ).orElseThrow(() -> new ProductoNotFoundInCarritoException(
           "El producto con id " + idProducto + " no se encuentra en el carrito del usuario"));

   if (producto.getStock() >= cantidad) {
      detalleCarrito.setCantidad(cantidad);

      detalleCarritoRepository.save(detalleCarrito);

      carritoRepository.updateFechaActualizacionByIdCarrito(carritoUsuario.getIdCarrito());

      entityManager.flush();
      entityManager.clear();
   }

   return serviceUtils.obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito());
}
```

### Contexto

- `serviceUtils.obtenerUsuarioAutenticado()`: Método auxiliar que devuelve un objeto Usuario con la información del usuario autenticado.
- `serviceUtils.obtenerCarritoCompletoDelUsuario()`: Método auxiliar que obtiene el carrito completo del usuario y devuelve un objeto VistaCarritoTotalesContenidoDTOId.
- `DetalleCarrito`: Elementos del carrito de compras del usuario.
- `DetalleCarritoId`: Identificador compuesto de DetalleCarrito.

## OBJETIVO

Verificar que la cantidad de un producto existente en el carrito del usuario se actualiza exitosamente.

## ESCENARIOS

### Escenario 1: Actualización exitosa - Producto con suficiente stock
- **GIVEN**:
  - `idProducto` = 1L, `cantidad` = 5
  - `productoRepository.findById(1L)` retorna `Optional.of(producto)` donde `producto.getStock()` es 10
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `usuario` con `carritoUsuario`
  - `detalleCarritoRepository.findById(new DetalleCarritoId(carritoUsuario.getIdCarrito(), 1L))` retorna `Optional.of(detalleCarrito)`
- **WHEN**:
  - `servicio.actualizarCantidadProducto(1L, 5)` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(productoRepository, times(1)).findById(1L)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
  - `verify(detalleCarritoRepository, times(1)).save(captor.capture())`
  - `assertEquals(5, captor.getValue().getCantidad())`
  - `verify(carritoRepository, times(1)).updateFechaActualizacionByIdCarrito(carritoUsuario.getIdCarrito())`
  - `verify(serviceUtils, times(1)).obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito())`

### Escenario 2: Éxito sin efecto - Stock insuficiente para actualización
- **GIVEN**:
  - `idProducto` = 1L, `cantidad` = 20
  - `productoRepository.findById(1L)` retorna `Optional.of(producto)` donde `producto.getStock()` es 10
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `usuario` con `carritoUsuario`
  - `detalleCarritoRepository.findById(new DetalleCarritoId(carritoUsuario.getIdCarrito(), 1L))` retorna `Optional.of(detalleCarrito)`
- **WHEN**:
  - `servicio.actualizarCantidadProducto(1L, 20)` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(productoRepository, times(1)).findById(1L)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
  - `verify(detalleCarritoRepository, times(1)).findById(any())`
  - `verify(detalleCarritoRepository, never()).save(any())`
  - `verify(carritoRepository, never()).updateFechaActualizacionByIdCarrito(any())`
  - `verify(serviceUtils, times(1)).obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito())`

### Escenario 3: Error - Producto no encontrado
- **GIVEN**:
  - `idProducto` = null, `cantidad` = 5
  - `productoRepository.findById(null)` retorna `Optional.empty()`
- **WHEN**:
  - `servicio.actualizarCantidadProducto(null, 5)` es invocado.
- **THEN**:
  - `assertThrows(ProductoNotFoundException.class, () -> servicio.actualizarCantidadProducto(null, 5))`
  - `assertEquals("Producto deseado no encontrado", exception.getMessage())`
  - `verify(productoRepository, times(1)).findById(null)`
  - `verifyNoInteractions(detalleCarritoRepository)`
  - `verifyNoInteractions(carritoRepository)`

### Escenario 4: Error - Carrito no encontrado
- **GIVEN**:
  - `idProducto` = 1L, `cantidad` = 5
  - `productoRepository.findById(1L)` retorna `Optional.of(producto)`
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `usuario` donde `usuario.getCarrito()` es null
- **WHEN**:
  - `servicio.actualizarCantidadProducto(1L, 5)` es invocado.
- **THEN**:
  - `assertThrows(CarritoNotFoundException.class, () -> servicio.actualizarCantidadProducto(1L, 5))`
  - `assertEquals("Carrito no encontrado", exception.getMessage())`
  - `verify(productoRepository, times(1)).findById(1L)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
  - `verifyNoInteractions(detalleCarritoRepository)`
  - `verifyNoInteractions(carritoRepository)`

### Escenario 5: Error - Producto no encontrado en el carrito
- **GIVEN**:
  - `idProducto` = 1L, `cantidad` = 5
  - `productoRepository.findById(1L)` retorna `Optional.of(producto)`
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `usuario` con `carritoUsuario`
  - `detalleCarritoRepository.findById(new DetalleCarritoId(carritoUsuario.getIdCarrito(), 1L))` retorna `Optional.empty()`
- **WHEN**:
  - `servicio.actualizarCantidadProducto(1L, 5)` es invocado.
- **THEN**:
  - `assertThrows(ProductoNotFoundInCarritoException.class, () -> servicio.actualizarCantidadProducto(1L, 5))`
  - `assertEquals("El producto con id 1 no se encuentra en el carrito del usuario", exception.getMessage())`
  - `verify(productoRepository, times(1)).findById(1L)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
  - `verify(detalleCarritoRepository, times(1)).findById(any())`
  - `verify(detalleCarritoRepository, never()).save(any())`
  - `verifyNoInteractions(carritoRepository)`

### Escenario 6: Error - Fallo en persistencia al guardar detalle
- **GIVEN**:
  - `idProducto` = 1L, `cantidad` = 5
  - `productoRepository.findById(1L)` retorna `Optional.of(producto)` donde `producto.getStock()` es 10
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `usuario` con `carritoUsuario`
  - `detalleCarritoRepository.findById(new DetalleCarritoId(carritoUsuario.getIdCarrito(), 1L))` retorna `Optional.of(detalleCarrito)`
  - `detalleCarritoRepository.save(detalleCarrito)` lanza `RuntimeException`
- **WHEN**:
  - `servicio.actualizarCantidadProducto(1L, 5)` es invocado.
- **THEN**:
  - `assertThrows(RuntimeException.class, () -> servicio.actualizarCantidadProducto(1L, 5))`
  - `verify(productoRepository, times(1)).findById(1L)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
  - `verify(detalleCarritoRepository, times(1)).findById(any())`
  - `verify(detalleCarritoRepository, times(1)).save(any())`
  - `verify(carritoRepository, never()).updateFechaActualizacionByIdCarrito(any())`

### Escenario 7: Error - Fallo de autenticación
- **GIVEN**:
  - `idProducto` = 1L
  - `productoRepository.findById(1L)` retorna `Optional.of(producto)`
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `null`
- **WHEN**:
  - `servicio.actualizarCantidadProducto(1L, 5)` es invocado.
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> servicio.actualizarCantidadProducto(1L, 5))`
  - `verify(productoRepository, times(1)).findById(1L)`
  - `verifyNoInteractions(detalleCarritoRepository)`
  - `verifyNoInteractions(carritoRepository)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`

### Escenario 8: Error - Cantidad nula (NullPointerException)
- **GIVEN**:
  - `idProducto` = 1L, `cantidad` = null
  - `productoRepository.findById(1L)` retorna `Optional.of(producto)`
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `usuario` con `carritoUsuario`
  - `detalleCarritoRepository.findById(new DetalleCarritoId(carritoUsuario.getIdCarrito(), 1L))` retorna `Optional.of(detalleCarrito)`
- **WHEN**:
  - `servicio.actualizarCantidadProducto(1L, null)` es invocado.
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> servicio.actualizarCantidadProducto(1L, null))`
  - `verify(productoRepository, times(1)).findById(1L)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
  - `verify(detalleCarritoRepository, times(1)).findById(any())`
