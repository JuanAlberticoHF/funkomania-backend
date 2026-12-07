---
estado: revisado
---

## DESCRIPCIÓN

Actualiza una línea de pedido específica de un pedido existente.

## CODIGO

### Interfaz

```java
PedidoCompletoDTOId actualizarDatosDetallePedido(Long idPedido, Long idProducto, AdminUpdateProductoPedidoRequestDTO datosActualizarDetallePedido);
```

### Implementación

```java
public PedidoCompletoDTOId actualizarDatosDetallePedido(Long idPedido, Long idProducto, AdminUpdateProductoPedidoRequestDTO datosActualizarDetallePedido) {
    DetallePedidoId detalleId = new DetallePedidoId(idPedido, idProducto);
    DetallePedido detalle = detallePedidoRepository.findById(detalleId)
            .orElseThrow(() -> new DetallePedidoNotFoundException("Línea de pedido no encontrada"));

    Producto producto = detalle.getProducto();

    if (datosActualizarDetallePedido.cantidad() != null) {
        boolean stockInsuficiente = datosActualizarDetallePedido.cantidad() > producto.getStock();
        boolean aumentoCantidad = datosActualizarDetallePedido.cantidad()  new PedidoNotFoundException("Pedido no encontrado");
    pedido.setUltimaModificacion(LocalDateTime.now());
    pedidoRepository.save(pedido);

    entityManager.flush();
    entityManager.clear();

    return obtenerPedidoEnAdminPorId(idPedido);
}
```

### Contexto

- AdminUpdateProductoPedidoRequestDTO: DTO que representa la información necesaria para actualizar una línea de pedido por un administrador.
- obtenerPedidoEnAdminPorId(): función que devuelve el pedido completo actualizado.

## OBJETIVO

Verificar que se actualiza los datos de un producto en un pedido se actualizan exitosamente.


## ESCENARIOS

### Escenario 1: Actualizar detalle exitosamente - Aumento de cantidad
- **GIVEN**:
  - Detalle con ID 1 y producto con stock 100.
  - `detallePedidoRepository.findById(detalleId)` retorna `Optional.of(detalle)` (donde `detalle.getCantidad()` es 5).
  - `datosActualizarDetallePedido.cantidad()` es 3.
- **WHEN**:
  - `pedidoServiceImpl.actualizarDatosDetallePedido(1, 10, datos)` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(detallePedidoRepository, times(1)).findById(any())`
  - `verify(detallePedidoRepository, times(1)).save(any())`
  - `verify(pedidoRepository, times(1)).findById(any())`
  - `verify(pedidoRepository, times(1)).save(any())`
  - `verify(entityManager, times(1)).flush()`
  - `verify(entityManager, times(1)).clear()`

### Escenario 2: Actualizar detalle exitosamente - Reducción de cantidad
- **GIVEN**:
  - Detalle con ID 1 y producto con stock 100.
  - `detallePedidoRepository.findById(detalleId)` retorna `Optional.of(detalle)` (donde `detalle.getCantidad()` es 5).
  - `datosActualizarDetallePedido.cantidad()` es 10.
- **WHEN**:
  - `pedidoServiceImpl.actualizarDatosDetallePedido(1, 10, datos)` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(detallePedidoRepository, times(1)).findById(any())`
  - `verify(productoRepository, times(1)).findById(any())`
  - `verify(productoRepository, times(1)).save(any())`
  - `verify(detallePedidoRepository, times(1)).save(any())`
  - `verify(pedidoRepository, times(1)).findById(any())`
  - `verify(pedidoRepository, times(1)).save(any())`
  - `verify(entityManager, times(1)).flush()`
  - `verify(entityManager, times(1)).clear()`

### Escenario 3: Actualizar detalle - Detalle no encontrado
- **GIVEN**:
  - `detallePedidoRepository.findById(detalleId)` retorna `Optional.empty()`.
- **WHEN**:
  - `pedidoServiceImpl.actualizarDatosDetallePedido(1, 999, datos)` es invocado.
- **THEN**:
  - `assertThrows(DetallePedidoNotFoundException.class, () -> pedidoServiceImpl.actualizarDatosDetallePedido(1, 999, datos))`
  - `assertEquals("Línea de pedido no encontrada", exception.getMessage())`
  - `verify(detallePedidoRepository, times(1)).findById(any())`
  - `verifyNoInteractions(productoRepository)`
  - `verifyNoInteractions(pedidoRepository)`
  - `verifyNoInteractions(entityManager)`

### Escenario 4: Actualizar detalle - Stock insuficiente
- **GIVEN**:
  - Detalle con ID 1 y producto con stock 5.
  - `detallePedidoRepository.findById(detalleId)` retorna `Optional.of(detalle)` (donde `detalle.getCantidad()` es 10).
  - `datosActualizarDetallePedido.cantidad()` es 20.
- **WHEN**:
  - `pedidoServiceImpl.actualizarDatosDetallePedido(1, 10, datos)` es invocado.
- **THEN**:
  - `assertThrows(InsufficientStockException.class, () -> pedidoServiceImpl.actualizarDatosDetallePedido(1, 10, datos))`
  - `assertEquals("No hay suficiente stock para el producto: 5", exception.getMessage())`
  - `verify(detallePedidoRepository, times(1)).findById(any())`
  - `verifyNoInteractions(productoRepository)`
  - `verifyNoInteractions(pedidoRepository)`
  - `verifyNoInteractions(entityManager)`

### Escenario 5: Actualizar detalle - Fallo en persistencia de detalle
- **GIVEN**:
  - Detalle con ID 1 y producto con stock 100.
  - `detallePedidoRepository.findById(detalleId)` retorna `Optional.of(detalle)`.
  - `detallePedidoRepository.save(any())` lanza `RuntimeException`.
- **WHEN**:
  - `pedidoServiceImpl.actualizarDatosDetallePedido(1, 10, datos)` es invocado.
- **THEN**:
  - `assertThrows(RuntimeException.class, () -> pedidoServiceImpl.actualizarDatosDetallePedido(1, 10, datos))`
  - `verify(detallePedidoRepository, times(1)).findById(any())`
  - `verify(detallePedidoRepository, times(1)).save(any())`
  - `verifyNoInteractions(pedidoRepository)`
  - `verifyNoInteractions(entityManager)`
