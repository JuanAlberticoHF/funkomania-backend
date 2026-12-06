---
estado: revisado
---

## DESCRIPCIÓN

Obtiene los detalles de un pedido específico, utilizando el ID del pedido para identificar cuál pedido se desea obtener.

## CODIGO

### Interfaz

```java
PedidoCompletoDTOId obtenerPedidoEnAdminPorId(Long idPedido);
```

### Implementación

```java
public PedidoCompletoDTOId obtenerPedidoEnAdminPorId(Long idPedido) {
    pedidoRepository.findById(idPedido).orElseThrow(() -> new PedidoNotFoundException("El pedido no existe"));

    VistaPedidoTotales pedidoTotales = vistaPedidoTotalesRepository
            .findByIdPedido(idPedido);

    List lineas = vistaDetallePedidoRepository.findByIdPedido(idPedido)
            .stream().map(VistaDetallePedidoDTOId::new).toList();

    return new PedidoCompletoDTOId(pedidoTotales, lineas);
}
```

### Contexto

- VistaPedidoTotales: información del pedido.
- VistaDetallePedidoDTOId: información de los elementos del pedido.

## OBJETIVO

Verificar que se obtiene la información completa del pedido base al identificador.


## ESCENARIOS

### Escenario 1: Obtener pedido exitosamente - Caso exitoso
- **GIVEN**:
  - Un pedido con ID 1 y datos válidos.
  - `pedidoRepository.findById(1)` retorna `Optional.of(pedido)`.
  - `vistaPedidoTotalesRepository.findByIdPedido(1)` retorna `vistaPedidoTotales`.
  - `vistaDetallePedidoRepository.findByIdPedido(1)` retorna una lista de `VistaDetallePedidoDTOId`.
- **WHEN**:
  - `pedidoServiceImpl.obtenerPedidoEnAdminPorId(1)` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(pedidoRepository, times(1)).findById(1)`
  - `verify(vistaPedidoTotalesRepository, times(1)).findByIdPedido(1)`
  - `verify(vistaDetallePedidoRepository, times(1)).findByIdPedido(1)`

### Escenario 2: Obtener pedido - ID nulo
- **GIVEN**:
  - `pedidoRepository.findById(null)` retorna `Optional.empty()`.
- **WHEN**:
  - `pedidoServiceImpl.obtenerPedidoEnAdminPorId(null)` es invocado.
- **THEN**:
  - `assertThrows(PedidoNotFoundException.class, () -> pedidoServiceImpl.obtenerPedidoEnAdminPorId(null))`
  - `assertEquals("El pedido no existe", exception.getMessage())`
  - `verify(pedidoRepository, times(1)).findById(null)`
  - `verifyNoInteractions(vistaPedidoTotalesRepository)`
  - `verifyNoInteractions(vistaDetallePedidoRepository)`

### Escenario 3: Obtener pedido - No encontrado
- **GIVEN**:
  - `pedidoRepository.findById(999)` retorna `Optional.empty()`.
- **WHEN**:
  - `pedidoServiceImpl.obtenerPedidoEnAdminPorId(999)` es invocado.
- **THEN**:
  - `assertThrows(PedidoNotFoundException.class, () -> pedidoServiceImpl.obtenerPedidoEnAdminPorId(999))`
  - `assertEquals("El pedido no existe", exception.getMessage())`
  - `verify(pedidoRepository, times(1)).findById(999)`
  - `verifyNoInteractions(vistaPedidoTotalesRepository)`
  - `verifyNoInteractions(vistaDetallePedidoRepository)`
