---
estado: pendiente de revisar
---
# Obtener un Pedido del Usuario por ID del Pedido

## Descripción
Obtiene los detalles de un pedido específico realizado por el usuario autenticado, utilizando el ID del pedido para identificar cuál pedido se desea obtener.

## Código
### Interfaz
```java
PedidoCompletoDTOId obtenerPedidoUsuarioPorId(Long idPedido);
```

### Implementación
```java
public PedidoCompletoDTOId obtenerPedidoUsuarioPorId(Long idPedido) {
    pedidoRepository.findById(idPedido).orElseThrow(() -> new PedidoNotFoundException("El pedido no existe"));
    Usuario usuario = serviceUtils.obtenerUsuarioAutenticado();
    VistaPedidoTotales pedidoTotales = vistaPedidoTotalesRepository
            .findByIdPedidoAndIdUsuario(idPedido, usuario.getIdUsuario());
    List<VistaDetallePedidoDTOId> lineas = vistaDetallePedidoRepository.findByIdPedido(idPedido)
            .stream().map(VistaDetallePedidoDTOId::new).toList();
    return new PedidoCompletoDTOId(pedidoTotales, lineas);
}
```

## Contexto
- `serviceUtils.obtenerUsuarioAutenticado()`: Método auxiliar que obtiene el usuario autenticado y su información.

## Objetivo
Verificar que se obtiene el pedido solicitado del usuario correctamente.

## Escenarios

### Escenario 1: Caso de éxito
- **GIVEN**:
  - `pedidoRepository.findById(100L)` retorna `Optional.of(new Pedido(100L, new Usuario(1L)))`
  - `serviceUtils.obtenerUsuarioAutenticado()` retorna `new Usuario(1L, "user@example.com")`
  - `vistaPedidoTotalesRepository.findByIdPedidoAndIdUsuario(100L, 1L)` retorna `new VistaPedidoTotales(...)`
  - `vistaDetallePedidoRepository.findByIdPedido(100L)` retorna `List.of(new VistaDetallePedidoDTOId(...))`

- **WHEN**:
  - `pedidoService.obtenerPedidoUsuarioPorId(100L)` es invocado.

- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(pedidoRepository, times(1)).findById(100L)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
  - `verify(vistaPedidoTotalesRepository, times(1)).findByIdPedidoAndIdUsuario(100L, 1L)`
  - `verify(vistaDetallePedidoRepository, times(1)).findByIdPedido(100L)`

### Escenario 2: El pedido no existe
- **GIVEN**:
  - `pedidoRepository.findById(100L)` retorna `Optional.empty()`

- **WHEN**:
  - `pedidoService.obtenerPedidoUsuarioPorId(100L)` es invocado.

- **THEN**:
  - `assertThrows(PedidoNotFoundException.class, ...)`
  - `assertEquals("El pedido no existe", exception.getMessage())`
  - `verify(pedidoRepository, times(1)).findById(100L)`
  - `verifyNoInteractions(vistaPedidoTotalesRepository)`
  - `verifyNoInteractions(vistaDetallePedidoRepository)`

### Escenario 3: ID del pedido nulo
- **GIVEN**:
  - `pedidoRepository.findById(null)` retorna `Optional.empty()`

- **WHEN**:
  - `pedidoService.obtenerPedidoUsuarioPorId(null)` es invocado.

- **THEN**:
  - `assertThrows(PedidoNotFoundException.class, ...)`
  - `assertEquals("El pedido no existe", exception.getMessage())`
  - `verify(pedidoRepository, times(1)).findById(null)`
  - `verifyNoInteractions(vistaPedidoTotalesRepository)`
  - `verifyNoInteractions(vistaDetallePedidoRepository)`


### Escenario 5: Error de autenticación
- **GIVEN**:
  - `serviceUtils.obtenerUsuarioAutenticado()` lanza `NullPointerException`

- **WHEN**:
  - `pedidoService.obtenerPedidoUsuarioPorId(100L)` es invocado.

- **THEN**:
  - `verify(pedidoRepository, times(1)).findById(100L)`
  - `assertThrows(NullPointerException.class, ...)`
  - `verifyNoInteractions(vistaPedidoTotalesRepository)`
  - `verifyNoInteractions(vistaDetallePedidoRepository)`
  - `verify(serviceUtils, times(1)).obtenerUsuarioAutenticado()`
