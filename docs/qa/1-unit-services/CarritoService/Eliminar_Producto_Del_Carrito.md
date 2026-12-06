---
estado: finalizado
---

## DESCRIPCIÓN

Elimina un producto específico del carrito del usuario, utilizando el ID del producto para identificar cuál producto se desea eliminar.

## CODIGO

### Interfaz

```java
VistaCarritoTotalesContenidoDTOId eliminarProductoDelCarrito(Long idProducto);
```

### Implementación

```java
public VistaCarritoTotalesContenidoDTOId eliminarProductoDelCarrito(Long idProducto) {
    productoRepository.findById(idProducto)
            .orElseThrow(() -> new ProductoNotFoundException("Producto deseado no encontrado"));

    Usuario usuario = serviceUtils.obtenerUsuarioAutenticado();

    Carrito carritoUsuario = usuario.getCarrito();

    if (carritoUsuario == null) throw new CarritoNotFoundException("Carrito no encontrado");

    DetalleCarritoId detalleCarritoId = new DetalleCarritoId(carritoUsuario.getIdCarrito(), idProducto);

    DetalleCarrito detalleCarrito = detalleCarritoRepository.findById(detalleCarritoId)
            .orElseThrow(() -> new ProductoNotFoundInCarritoException(
                    "El producto con id " + idProducto + " no se encuentra en el carrito del usuario"));

    detalleCarritoRepository.delete(detalleCarrito);

    carritoRepository.updateFechaActualizacionByIdCarrito(carritoUsuario.getIdCarrito());

    entityManager.flush();
    entityManager.clear();

    return serviceUtils.obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito());
}
```

### Contexto

- `serviceUtils.obtenerUsuarioAutenticado()`: Método auxiliar que devuelve un objeto Usuario con la información del usuario autenticado.
- `serviceUtils.obtenerCarritoCompletoDelUsuario()`: Método auxiliar que obtiene el carrito completo del usuario y devuelve un objeto VistaCarritoTotalesContenidoDTOId.
- `DetalleCarrito`: Elementos del carrito de compras del usuario.
- `DetalleCarritoId`: Identificador compuesto de DetalleCarrito.

## OBJETIVO

Verificar que al eliminar un producto del carrito del usuario este se elimina exitosamente.

## ESCENARIOS

### Escenario 1: Eliminación exitosa
- **GIVEN**:
  - `idProducto` = 1L
  - `productoRepository.findById(1L)` retorna `Optional.of(producto)`
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `usuario` con `carritoUsuario`
  - `detalleCarritoRepository.findById(new DetalleCarritoId(carritoUsuario.getIdCarrito(), 1L))` retorna `Optional.of(detalleCarrito)`
- **WHEN**:
  - `servicio.eliminarProductoDelCarrito(1L)` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(productoRepository, times(1)).findById(1L)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
  - `verify(detalleCarritoRepository, times(1)).delete(detalleCarrito)`
  - `verify(carritoRepository, times(1)).updateFechaActualizacionByIdCarrito(carritoUsuario.getIdCarrito())`
  - `verify(serviceUtils, times(1)).obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito())`

### Escenario 2: Error - Producto no encontrado
- **GIVEN**:
  - `idProducto` = null
  - `productoRepository.findById(null)` retorna `Optional.empty()`
- **WHEN**:
  - `servicio.eliminarProductoDelCarrito(null)` es invocado.
- **THEN**:
  - `assertThrows(ProductoNotFoundException.class, () -> servicio.eliminarProductoDelCarrito(null))`
  - `assertEquals("Producto deseado no encontrado", exception.getMessage())`
  - `verify(productoRepository, times(1)).findById(null)`
  - `verifyNoInteractions(detalleCarritoRepository)`
  - `verifyNoInteractions(carritoRepository)`

### Escenario 3: Error - Carrito no encontrado
- **GIVEN**:
  - `idProducto` = 1L
  - `productoRepository.findById(1L)` retorna `Optional.of(producto)`
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `usuario` donde `usuario.getCarrito()` es null
- **WHEN**:
  - `servicio.eliminarProductoDelCarrito(1L)` es invocado.
- **THEN**:
  - `assertThrows(CarritoNotFoundException.class, () -> servicio.eliminarProductoDelCarrito(1L))`
  - `assertEquals("Carrito no encontrado", exception.getMessage())`
  - `verify(productoRepository, times(1)).findById(1L)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
  - `verifyNoInteractions(detalleCarritoRepository)`
  - `verifyNoInteractions(carritoRepository)`

### Escenario 4: Error - Producto no encontrado en el carrito
- **GIVEN**:
  - `idProducto` = 1L
  - `productoRepository.findById(1L)` retorna `Optional.of(producto)`
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `usuario` con `carritoUsuario`
  - `detalleCarritoRepository.findById(new DetalleCarritoId(carritoUsuario.getIdCarrito(), 1L))` retorna `Optional.empty()`
- **WHEN**:
  - `servicio.eliminarProductoDelCarrito(1L)` es invocado.
- **THEN**:
  - `assertThrows(ProductoNotFoundInCarritoException.class, () -> servicio.eliminarProductoDelCarrito(1L))`
  - `assertEquals("El producto con id 1 no se encuentra en el carrito del usuario", exception.getMessage())`
  - `verify(productoRepository, times(1)).findById(1L)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
  - `verify(detalleCarritoRepository, times(1)).findById(any())`
  - `verify(detalleCarritoRepository, never()).delete(any())`
  - `verifyNoInteractions(carritoRepository)`

### Escenario 5: Error - Fallo en persistencia al eliminar
- **GIVEN**:
  - `idProducto` = 1L
  - `productoRepository.findById(1L)` retorna `Optional.of(producto)`
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `usuario` con `carritoUsuario`
  - `detalleCarritoRepository.findById(new DetalleCarritoId(carritoUsuario.getIdCarrito(), 1L))` retorna `Optional.of(detalleCarrito)`
  - `detalleCarritoRepository.delete(detalleCarrito)` lanza `RuntimeException`
- **WHEN**:
  - `servicio.eliminarProductoDelCarrito(1L)` es invocado.
- **THEN**:
  - `assertThrows(RuntimeException.class, () -> servicio.eliminarProductoDelCarrito(1L))`
  - `verify(productoRepository, times(1)).findById(1L)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
  - `verify(detalleCarritoRepository, times(1)).delete(detalleCarrito)`
  - `verify(carritoRepository, never()).updateFechaActualizacionByIdCarrito(any())`

### Escenario 6: Error - Fallo de autenticación
- **GIVEN**:
  - `idProducto` = 1L
  - `productoRepository.findById(1L)` retorna `Optional.of(producto)`
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `null`
- **WHEN**:
  - `servicio.eliminarProductoDelCarrito(1L)` es invocado.
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> servicio.eliminarProductoDelCarrito(1L))`
  - `verify(productoRepository, times(1)).findById(1L)`
  - `verifyNoInteractions(detalleCarritoRepository)`
  - `verifyNoInteractions(carritoRepository)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
