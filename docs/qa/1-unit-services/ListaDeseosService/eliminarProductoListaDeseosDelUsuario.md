---
estado: finalizado
---

# Planificación: Eliminar un Productos de la Lista Deseos del Usuario

## DESCRIPCIÓN
Elimina un producto de la lista de deseos del usuario autenticado.

## CÓDIGO

### Interfaz
```java
void eliminarProductoListaDeseosDelUsuario(Long idProducto);
```

### Implementación
```java
public void eliminarProductoListaDeseosDelUsuario(Long idProducto) {
	Usuario usuario = obtenerUsuarioAutenticadoConListaDeseados();

	final Producto producto = productoRepository.findById(idProducto).orElseThrow(
	        () -> new ProductoNotFoundException("No se encontró un producto con el id: " + idProducto));

	if (!usuario.getProductosDeseados().contains(producto)) {
	    throw new ProductoNotFoundException(
	            "El producto con id: " + idProducto + " no existe en la lista de deseados del usuario con email: " + usuario.getEmail());
	}

	usuario.getProductosDeseados().remove(producto);

	usuarioRepository.save(usuario);
}
```

### Contexto
- **obtenerUsuarioAutenticadoConListaDeseados**: Devuelve el usuario autenticado con su lista de deseados.
  - Lanzar error de Spring Security, NullEmailAutenticationException al no poder autenticar al usuario y UsuarioNotFoundException al no encontrar al usuario.

## OBJETIVO
Verificar que un producto sea eliminado de la lista de deseos del usuario.

### Escenario 1: Elimina producto exitosamente
- **Given (dado)**: 
  - Mock `obtenerUsuarioAutenticadoConListaDeseados()` configurado para devolver un usuario y su lista de deseos (debe contener un el mismo producto obtenido por id).
  - Mock `productoRepository.findById(idProducto)` configurado para devolver un producto base al id proporcionado.
  - Mock `usuarioRepository.save(usuario)` configurado para no hacer nada.
- **When (cuando)**: 
  - Se invoca `eliminarProductoListaDeseosDelUsuario(idProducto)`.
- **Then (entonces)**: 
  - Se evalúa con `verify()` que `usuarioRepository.save(usuario)`, `productoRepository.findById(idProducto)` y `obtenerUsuarioAutenticadoConListaDeseados()` se haya ejecutado 1 vez.
  - Se evalúa que `usuario.getProductosDeseados()` no contenga el producto.

### Escenario 2a: ProductoNotFoundException en base de datos.
- **Given (dado)**: 
  - Mock `obtenerUsuarioAutenticadoConListaDeseados()` configurado para devolver un usuario y su lista de deseos.
  - Mock `productoRepository.findById(idProducto)` configurado para devolver `Optional.empty()`.
- **When (cuando)**: 
  - Se invoca `eliminarProductoListaDeseosDelUsuario(idProducto)`.
- **Then (entonces)**: 
  - Se evalúa con `verify()` que `productoRepository.findById(idProducto)` y `obtenerUsuarioAutenticadoConListaDeseados()` se haya ejecutado 1 vez.
  - Se evalúa con `verifyNoInteractions(...)` que ningún método de `usuarioRepository` se haya ejecutado.
  - Se evalúa con `assertThrows()` que se haya propagado `ProductoNotFoundException`.
  - Se verifica que el mensaje de la excepción sea el esperable.

### Escenario 2b: ProductoNotFoundException en listado de deseos.
- **Given (dado)**: 
  - Mock `obtenerUsuarioAutenticadoConListaDeseados()` configurado para devolver un usuario y su lista de deseos.
  - Mock `productoRepository.findById(idProducto)` configurado para devolver un producto no existente en la lista de deseados base al id proporcionado.
- **When (cuando)**: 
  - Se invoca `eliminarProductoListaDeseosDelUsuario(idProducto)`.
- **Then (entonces)**: 
  - Se evalúa con `verify()` que `productoRepository.findById(idProducto)` y `obtenerUsuarioAutenticadoConListaDeseados()` se haya ejecutado 1 vez.
  - Se evalúa con `verifyNoInteractions(...)` que ningún método de `usuarioRepository` se haya ejecutado.
  - Se evalúa con `assertThrows()` que se haya propagado `ProductoNotFoundException`.
  - Se verifica que el mensaje de la excepción sea el esperable.

### Escenario 3: Error al obtener al usuario autenticado con sus productos.
- **Given (dado)**: 
  - Mock `obtenerUsuarioAutenticadoConListaDeseados()` configurado para lanzar `RuntimeException`.
- **When (cuando)**: 
  - Se invoca `eliminarProductoListaDeseosDelUsuario(idProducto)`.
- **Then (entonces)**: 
  - Se evalúa con `verify()` que `obtenerUsuarioAutenticadoConListaDeseados()` se haya ejecutado 1 vez.
  - Se evalúa con `verifyNoInteractions(...)` que ningún método de `usuarioRepository` y `productoRepository` se hayan ejecutado.
  - Se evalúa con `assertThrows()` que se haya propagado `RuntimeException`.

### Escenario 4: Error RuntimeException al guardar usuario
- **Given (dado)**: 
  - Mock `obtenerUsuarioAutenticadoConListaDeseados()` configurado para devolver un usuario y su lista de deseos (debe contener un el mismo producto obtenido por id).
  - Mock `productoRepository.findById(idProducto)` configurado para devolver un producto base al id proporcionado.
  - Mock `usuarioRepository.save(usuario)` configurado para lanzar `RuntimeException`.
- **When (cuando)**: 
  - Se invoca `eliminarProductoListaDeseosDelUsuario(idProducto)`.
- **Then (entonces)**: 
  - Se evalúa con `verify()` que `productoRepository.findById(idProducto)`, `obtenerUsuarioAutenticadoConListaDeseados()` y `usuarioRepository.save(usuario)` se haya ejecutado 1 vez.
  - Se evalúa con `assertThrows()` que se haya propagado `RuntimeException`.
