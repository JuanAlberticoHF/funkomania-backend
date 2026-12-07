---
estado: finalizado
---

## DESCRIPCIÓN

Vacía el carrito del usuario eliminando todos sus elementos.

## CÓDIGO

### Interfaz

```java
VistaCarritoTotalesContenidoDTOId vaciarCarrito();
```

### Implementación

```java
public VistaCarritoTotalesContenidoDTOId vaciarCarrito() {
   Usuario usuario = serviceUtils.obtenerUsuarioAutenticado();

   Carrito carritoUsuario = usuario.getCarrito();

   if (carritoUsuario == null) throw new CarritoNotFoundException("Carrito no encontrado");

   detalleCarritoRepository.deleteDetalleCarritosByCarrito(carritoUsuario);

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

## OBJETIVO

Verificar que el carrito se vacía de elementos.

## ESCENARIOS

### Escenario 1: Vaciar carrito - Éxito
- **GIVEN**:
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `usuario` con `carritoUsuario` no nulo
- **WHEN**:
  - `servicio.vaciarCarrito()` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
  - `verify(detalleCarritoRepository, times(1)).deleteDetalleCarritosByCarrito(carritoUsuario)`
  - `verify(carritoRepository, times(1)).updateFechaActualizacionByIdCarrito(carritoUsuario.getIdCarrito())`
  - `verify(serviceUtils, times(1)).obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito())`

### Escenario 2: Error - Carrito no encontrado
- **GIVEN**:
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `usuario` donde `usuario.getCarrito()` es null
- **WHEN**:
  - `servicio.vaciarCarrito()` es invocado.
- **THEN**:
  - `assertThrows(CarritoNotFoundException.class, () -> servicio.vaciarCarrito())`
  - `assertEquals("Carrito no encontrado", exception.getMessage())`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
  - `verifyNoInteractions(detalleCarritoRepository)`
  - `verifyNoInteractions(carritoRepository)`

### Escenario 3: Error - Fallo en persistencia al eliminar detalles
- **GIVEN**:
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `usuario` con `carritoUsuario` no nulo
  - `detalleCarritoRepository.deleteDetalleCarritosByCarrito(carritoUsuario)` lanza `RuntimeException`
- **WHEN**:
  - `servicio.vaciarCarrito()` es invocado.
- **THEN**:
  - `assertThrows(RuntimeException.class, () -> servicio.vaciarCarrito())`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
  - `verify(detalleCarritoRepository, times(1)).deleteDetalleCarritosByCarrito(carritoUsuario)`
  - `verify(carritoRepository, never()).updateFechaActualizacionByIdCarrito(any())`

### Escenario 4: Error - Fallo de autenticación
- **GIVEN**:
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `null`
- **WHEN**:
  - `servicio.vaciarCarrito()` es invocado.
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> servicio.vaciarCarrito())`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
  - `verifyNoInteractions(detalleCarritoRepository)`
  - `verifyNoInteractions(carritoRepository)`
