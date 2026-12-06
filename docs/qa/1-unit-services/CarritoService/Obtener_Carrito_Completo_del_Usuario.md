---
estado: finalizado
---

## DESCRIPCIÓN

Obtiene el carrito completo del usuario, incluyendo los totales y el contenido.

## CODIGO

### Interfaz

```java
VistaCarritoTotalesContenidoDTOId obtenerCarritoCompletoUsuario();
```

### Implementación

```java
public VistaCarritoTotalesContenidoDTOId obtenerCarritoCompletoUsuario() {
   Usuario usuario = serviceUtils.obtenerUsuarioAutenticado();

   Carrito carritoUsuario = usuario.getCarrito();

   if (carritoUsuario == null) {
      usuario = serviceUtils.crearCarritoParaUsuario(usuario);
      carritoUsuario = usuario.getCarrito();
   }
   return serviceUtils.obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito());
}
```

### Contexto

- `serviceUtils.obtenerUsuarioAutenticado()`: Método auxiliar que devuelve un objeto Usuario con la información del usuario autenticado.
- `serviceUtils.crearCarritoParaUsuario()`: Método auxiliar que crea un nuevo carrito a partir del usuario y devuelve el usuario con el carrito creado.
- `serviceUtils.obtenerCarritoCompletoDelUsuario()`: Método auxiliar que obtiene el carrito completo del usuario y devuelve un objeto VistaCarritoTotalesContenidoDTOId.

## OBJETIVO

Verificar que se obtiene correctamente el carrito de compras del usuario.

## ESCENARIOS

### Escenario 1: Obtención exitosa - Carrito ya existe
- **GIVEN**:
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `usuario` con `carritoUsuario` no nulo
- **WHEN**:
  - `servicio.obtenerCarritoCompletoUsuario()` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
  - `verify(serviceUtils, times(1)).obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito())`

### Escenario 2: Obtención exitosa - Carrito no existe (Creación automática)
- **GIVEN**:
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `usuario` donde `usuario.getCarrito()` es null
  - `serviceUtils.crearCarritoParaUsuario(usuario)` retorna `usuario` con un nuevo `carritoUsuario`
- **WHEN**:
  - `servicio.obtenerCarritoCompletoUsuario()` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
  - `verify(serviceUtils, times(1)).crearCarritoParaUsuario(usuario)`
  - `verify(serviceUtils, times(1)).obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito())`

### Escenario 3: Error - Fallo de autenticación
- **GIVEN**:
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `null`
- **WHEN**:
  - `servicio.obtenerCarritoCompletoUsuario()` es invocado.
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> servicio.obtenerCarritoCompletoUsuario())`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
