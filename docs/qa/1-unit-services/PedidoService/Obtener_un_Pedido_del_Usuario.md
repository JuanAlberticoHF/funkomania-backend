---
estado: finalizado
---

# Obtener un Pedido del Usuario

## Descripción
Obtiene todos los pedidos realizados por el usuario autenticado.

## Código
### Interfaz
```java
List<VistaHistorialPedidosUsuarioDTOId> obtenerPedidosUsuario();
```

### Implementación
```java
public List<VistaHistorialPedidosUsuarioDTOId> obtenerPedidosUsuario() {
    Usuario usuario = serviceUtils.obtenerUsuarioAutenticado();
    return vistaHistorialPedidosUsuarioRepository.findByIdUsuario(usuario.getIdUsuario())
            .stream().map(VistaHistorialPedidosUsuarioDTOId::new).toList();
}
```

## Contexto
- `serviceUtils.obtenerUsuarioAutenticado()`: Método auxiliar que obtiene el usuario autenticado y su información.

## Objetivo
Verificar que el usuario obtiene sus pedido.

## Escenarios

### Escenario 1: Caso de éxito
- **GIVEN**:
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `new Usuario(1L, "user@example.com")`
  - `vistaHistorialPedidosUsuarioRepository.findByIdUsuario(1L)` retorna `List.of(new VistaHistorialPedidosUsuarioDTOId(...))`

- **WHEN**:
  - `pedidoService.obtenerPedidosUsuario()` es invocado.

- **THEN**:
  - `assertNotNull(resultado)`
  - `assertFalse(resultado.isEmpty())`
  - `verify(vistaHistorialPedidosUsuarioRepository, times(1)).findByIdUsuario(1L)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`

### Escenario 1b: Caso de éxito con lista vacía
- **GIVEN**:
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `new Usuario(1L, "user@example.com")`
  - `vistaHistorialPedidosUsuarioRepository.findByIdUsuario(1L)` retorna `List.of()`

- **WHEN**:
  - `pedidoService.obtenerPedidosUsuario()` es invocado.

- **THEN**:
  - `assertNotNull(resultado)`
  - `assertTrue(resultado.isEmpty())`
  - `verify(vistaHistorialPedidosUsuarioRepository, times(1)).findByIdUsuario(1L)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
### Escenario 2: Error de autenticación
- **GIVEN**:
  - `serviceUtils.obtenerUsuarioAutenticado()` lanza `NullEmailAutenticationException`

- **WHEN**:
  - `pedidoService.obtenerPedidosUsuario()` es invocado.

- **THEN**:
  - `assertThrows(NullEmailAutenticationException.class, ...)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado())`
  - `verifyNoInteractions(vistaHistorialPedidosUsuarioRepository)`
