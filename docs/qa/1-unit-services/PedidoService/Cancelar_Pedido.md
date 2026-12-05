---
estado: pendiente de revisar
---
# Cancelar Pedido

## Descripción
Cancela un pedido específico realizado por el usuario autenticado, utilizando el ID del pedido para identificar cuál pedido se desea cancelar.

## Código
### Interfaz
```java
void cancelarPedido(Long idPedido);
```

### Implementación
```java
public void cancelarPedido(Long idPedido) {
    Pedido pedido = pedidoRepository.findById(idPedido)
            .orElseThrow(() -> new PedidoNotFoundException("El pedido no existe"));
    Usuario usuario = serviceUtils.obtenerUsuarioAutenticado();
    if (!pedido.getUsuario().getIdUsuario().equals(usuario.getIdUsuario())) {
        throw new CancelacionPedidoException("El pedido no pertenece al usuario autenticado");
    }
    pedidoRepository.cancelarPedido(idPedido);
    entityManager.flush();
    entityManager.clear();
}
```

## Objetivo
Verificar que se cancela el pedido del usuario.

## Escenarios

### Escenario 1: Caso de éxito
- **GIVEN**:
  - `pedidoRepository.findById(100L)` retorna `Optional.of(new Pedido(100L, new Usuario(1L)))`
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `new Usuario(1L, "user@example.com")`

- **WHEN**:
  - `pedidoService.cancelarPedido(100L)` es invocado.

- **THEN**:
  - `verify(pedidoRepository, times(1)).findById(100L)`
  - `verify(pedidoRepository, times(1)).cancelarPedido(100L)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`

### Escenario 2: El pedido no existe
- **GIVEN**:
  - `pedidoRepository.findById(100L)` retorna `Optional.empty()`

- **WHEN**:
  - `pedidoService.cancelarPedido(100L)` es invocado.

- **THEN**:
  - `assertThrows(PedidoNotFoundException.class, ...)`
  - `assertEquals("El pedido no existe", exception.getMessage())`
  - `verify(pedidoRepository, times(1)).findById(100L)`
  - `verify(pedidoRepository, never()).cancelarPedido(100L)`
  - `verifyNoInteractions(serviceUtils)`

### Escenario 3: El pedido no pertenece al usuario
- **GIVEN**:
  - `pedidoRepository.findById(100L)` retorna `Optional.of(new Pedido(100L, new Usuario(2L)))`
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `new Usuario(1L, "user@example.com")`

- **WHEN**:
  - `pedidoService.cancelarPedido(100L)` es invocado.

- **THEN**:
  - `assertThrows(CancelacionPedidoException.class, ...)`
  - `assertEquals("El pedido no pertenece al usuario autenticado", exception.getMessage())`
  - `verify(pedidoRepository, times(1)).findById(100L)`
  - `verify(pedidoRepository, never()).cancelarPedido(100L)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`

### Escenario 4: Error de autenticación
- **GIVEN**:
  - `pedidoRepository.findById(100L)` retorna `Optional.of(new Pedido(100L, new Usuario(1L)))`
  - `serviceUtils.obtenerUsuarioAutenticado()` lanza `NullPointerException`

- **WHEN**:
  - `pedidoService.cancelarPedido(100L)` es invocado.

- **THEN**:
  - `assertThrows(NullPointerException.class, ...)`
  - `verify(pedidoRepository, times(1)).findById(100L)`
  - `verify(pedidoRepository, never()).cancelarPedido(100L)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`

### Escenario 5: Error de persistencia al cancelar
- **GIVEN**:
  - `pedidoRepository.findById(100L)` retorna `Optional.of(new Pedido(100L, new Usuario(1L)))`
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `new Usuario(1L, "user@example.com")`
  - `pedidoRepository.cancelarPedido(100L)` lanza `RuntimeException`

- **WHEN**:
  - `pedidoService.cancelarPedido(100L)` es invocado.

- **THEN**:
  - `assertThrows(RuntimeException.class, ...)`
  - `verify(pedidoRepository, times(1)).findById(100L)`
  - `verify(pedidoRepository, times(1)).cancelarPedido(100L)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`

### Escenario 6: ID del pedido nulo
- **GIVEN**:
  - `pedidoRepository.findById(null)` retorna `Optional.empty()`

- **WHEN**:
  - `pedidoService.cancelarPedido(null)` es invocado.

- **THEN**:
  - `assertThrows(PedidoNotFoundException.class, ...)`
  - `assertEquals("El pedido no existe", exception.getMessage())`
  - `verify(pedidoRepository, times(1)).findById(null)`
  - `verifyNoInteractions(serviceUtils)`
