---
estado: finalizado
---

# Planificación: Obtener lista de deseos del usuario

## DESCRIPCIÓN
Obtiene la lista de deseos del usuario autenticado.

## CÓDIGO

### Interfaz
```java
List<ProductoDTOId> obtenerListaDeseosDelUsuario();
```

### Implementación
```java
public List<ProductoDTOId> obtenerListaDeseosDelUsuario() {
	final Usuario usuario = obtenerUsuarioAutenticadoConListaDeseados();

	List<Producto> listaDeseos = new ArrayList<>(usuario.getProductosDeseados());

	return listaDeseos.stream().map(ProductoDTOId::new).toList();
}
```

### Contexto
- **ProductoDTOId**: DTO de la entidad producto
- **obtenerUsuarioAutenticadoConListaDeseados**: Metodo local que devuelve los datos del usuario autenticado.
  - Lanzar error de Spring Security, NullEmailAutenticationException al no poder autenticar al usuario y UsuarioNotFoundException al no encontrar al usuario.

## OBJETIVO
Verificar que el método devuelve la lista de productos deseados del usuario.

### Escenario 1a: Obtención lista de deseos con contenido
- **Given (dado)**: 
  - Instancia simulada de `Usuario` con `id` y `lista` de productos deseados con contenido.
  - Mock `obtenerUsuarioAutenticadoConListaDeseados` para devolver el usuario simulado.
- **When (cuando)**: 
  - Se invoca `obtenerListaDeseosDelUsuario()`.
- **Then (entonces)**: 
  - Se evalúa que la lista devuelta no sea nula, tenga contenido y comprobar mapeo.
  - Se evalúa con `verify()` que `obtenerUsuarioAutenticadoConListaDeseados(...)` se haya ejecutado 1 vez.

### Escenario 1b: Obtención lista de deseos sin contenido.
- **Given (dado)**: 
  - Instancia simulada de `Usuario` con `id` y `lista` de productos deseados sin contenido.
  - Mock `obtenerUsuarioAutenticadoConListaDeseados` para devolver el usuario simulado.
- **When (cuando)**: 
  - Se invoca `obtenerListaDeseosDelUsuario()`.
- **Then (entonces)**: 
  - Se evalúa que la lista devuelta no sea nula y este vacía.
  - Se evalúa con `verify()` que `obtenerUsuarioAutenticadoConListaDeseados(...)` se haya ejecutado 1 vez.

### Escenario 2: Error NullPointerException (lista nula)
- **Given (dado)**: 
  - Instancia simulada de `Usuario` con `id` y `lista` nula.
  - Mock `obtenerUsuarioAutenticadoConListaDeseados` para devolver el usuario simulado.
- **When (cuando)**: 
  - Se invoca `obtenerListaDeseosDelUsuario()`.
- **Then (entonces)**: 
  - Se evalúa con `assertThrows()` que se haya propagado `NullPointerException`.
  - Se evalúa con `verify()` que `obtenerUsuarioAutenticadoConListaDeseados(...)` se haya ejecutado 1 vez.

### Escenario 3: Excepción al obtener al usuario autenticado.
- **Given (dado)**: 
  - Mock `obtenerUsuarioAutenticadoConListaDeseados` para lanzar `RuntimeException`.
- **When (cuando)**: 
  - Se invoca `obtenerListaDeseosDelUsuario()`.
- **Then (entonces)**: 
  - Se evalúa con `assertThrows()` que se haya propagado `RuntimeException`.
