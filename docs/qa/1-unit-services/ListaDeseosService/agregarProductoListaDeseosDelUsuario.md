---
estado: finalizado
---

# Planificación: Agregar Producto a Lista de Deseos del Usuario

## DESCRIPCIÓN
Agrega un producto a la lista de deseos del usuario autenticado.

## CÓDIGO

### Interfaz
```java
void agregarProductoListaDeseosDelUsuario(Long idProducto);
```

### Implementación
```java
public void agregarProductoListaDeseosDelUsuario(Long idProducto) {
	Usuario usuario = obtenerUsuarioAutenticadoConListaDeseados();

	final Producto producto = productoRepository.findById(idProducto).orElseThrow(
	        () -> new ProductoNotFoundException("No se encontró un producto con el id: " + idProducto));

	if (usuario.getProductosDeseados().contains(producto)) {
	    throw new ProductoYaEnListaDeseadosException(
	            "El producto con id: " + idProducto + " ya está en la lista de deseados del usuario con email: " + usuario.getEmail());
	}

	usuario.getProductosDeseados().add(producto);

	usuarioRepository.save(usuario);
}
```

### Contexto
- **obtenerUsuarioAutenticadoConListaDeseados**: Devuelve el usuario autenticado con su lista de deseados.
  - Lanzar error de Spring Security, NullEmailAutenticationException al no poder autenticar al usuario y UsuarioNotFoundException al no encontrar al usuario.

## OBJETIVO
Verificar que cuando un usuario quiere añadir un producto a su lista de deseos ocurra existosamente.

### Escenario 1: Agrega un producto deseado exitosamente
- **Given (dado)**: 
  - Mock `obtenerUsuarioAutenticadoConListaDeseados()` configurado para devolver un usuario y su lista de deseos.
  - Mock `productoRepository.findById(idProducto)` configurado para devolver un producto base al id proporcionado.
  - Mock `usuarioRepository.save(usuario)` configurado para no hacer nada.
- **When (cuando)**: 
  - Se invoca `agregarProductoListaDeseosDelUsuario(idProducto)`.
- **Then (entonces)**: 
  - Se evalúa con `verify()` que `usuarioRepository.save(usuario)`, `productoRepository.findById(idProducto)` y `obtenerUsuarioAutenticadoConListaDeseados()` se haya ejecutado 1 vez.
  - Se evalúa que `usuario.getProductosDeseados()` contenga el producto.

### Escenario 2: Producto deseado ya existente.
- **Given (dado)**: 
  - Mock `obtenerUsuarioAutenticadoConListaDeseados()` configurado para devolver un usuario y su lista de deseos.
  - Mock `productoRepository.findById(idProducto)` configurado para devolver un producto existente en la lista de deseados base al id proporcionado.
- **When (cuando)**: 
  - Se invoca `agregarProductoListaDeseosDelUsuario(idProducto)`.
- **Then (entonces)**: 
  - Se evalúa con `verify()` que `productoRepository.findById(idProducto)` y `obtenerUsuarioAutenticadoConListaDeseados()` se haya ejecutado 1 vez.
  - Se evalúa con `verifyNoInteractions(...)` que ningún método de `usuarioRepository` se haya ejecutado.
  - Se evalúa con `assertThrows()` que se haya propagado `ProductoYaEnListaDeseadosException`.
  - Se verifica que el mensaje de la excepción sea el esperable.

### Escenario 3: Error al obtener al usuario autenticado
- **Given (dado)**: 
  - Mock `obtenerUsuarioAutenticadoConListaDeseados()` configurado para lanzar `RuntimeException`.
- **When (cuando)**: 
  - Se invoca `agregarProductoListaDeseosDelUsuario(idProducto)`.
- **Then (entonces)**: 
  - Se evalúa con `verify()` que `obtenerUsuarioAutenticadoConListaDeseados()` se haya ejecutado 1 vez.
  - Se evalúa con `verifyNoInteractions(...)` que ningún método de `usuarioRepository` y `productoRepository` se hayan ejecutado.
  - Se evalúa con `assertThrows()` que se haya propagado `RuntimeException`.

### Escenario 4: Error ProductoNotFoundException
- **Given (dado)**: 
  - Mock `obtenerUsuarioAutenticadoConListaDeseados()` configurado para devolver un usuario y su lista de deseos.
  - Mock `productoRepository.findById(idProducto)` configurado para devolver `Optional.empty()`.
- **When (cuando)**: 
  - Se invoca `agregarProductoListaDeseosDelUsuario(idProducto)`.
- **Then (entonces)**: 
  - Se evalúa con `verify()` que `productoRepository.findById(idProducto)` y `obtenerUsuarioAutenticadoConListaDeseados()` se haya ejecutado 1 vez.
  - Se evalúa con `assertThrows()` que se haya propagado `ProductoNotFoundException`.
  - Se evalúa con `verifyNoInteractions(...)` que ningún método de `usuarioRepository` se haya ejecutado.
  - Se verifica que el mensaje de la excepción sea el esperable.

### Escenario 5: Error RuntimeException al guardar usuario
- **Given (dado)**: 
  - Mock `obtenerUsuarioAutenticadoConListaDeseados()` configurado para devolver un usuario y su lista de deseos.
  - Mock `productoRepository.findById(idProducto)` configurado para devolver un producto base al id proporcionado.
  - Mock `usuarioRepository.save(usuario)` configurado para lanzar `RuntimeException`.
- **When (cuando)**: 
  - Se invoca `agregarProductoListaDeseosDelUsuario(idProducto)`.
- **Then (entonces)**: 
  - Se evalúa con `verify()` que `productoRepository.findById(idProducto)`, `obtenerUsuarioAutenticadoConListaDeseados()` y `usuarioRepository.save(usuario)` se haya ejecutado 1 vez.
  - Se evalúa con `assertThrows()` que se haya propagado `RuntimeException`.
