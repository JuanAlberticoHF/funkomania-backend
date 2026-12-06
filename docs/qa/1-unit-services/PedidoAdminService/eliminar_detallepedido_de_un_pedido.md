---
estado: revisado
---

## DESCRIPCIÓN

Elimina una línea de pedido específica de un pedido existente.

## CODIGO

### Interfaz

```java
void eliminarDetallePedido(Long idPedido, Long idProducto);
```

### Implementación

```java
public void eliminarDetallePedido(Long idPedido, Long idProducto) {
    DetallePedidoId detalleId = new DetallePedidoId(idPedido, idProducto);
    DetallePedido detalle = detallePedidoRepository.findById(detalleId)
            .orElseThrow(() -> new DetallePedidoNotFoundException("Línea de pedido no encontrada"));

    Producto producto = detalle.getProducto();
    producto.setStock(producto.getStock() + detalle.getCantidad());

    detallePedidoRepository.delete(detalle);

    productoRepository.save(producto);
    
    Pedido pedido = pedidoRepository.findById(idPedido)
            .orElseThrow(() -> new PedidoNotFoundException("Pedido no encontrado"));
    pedido.setUltimaModificacion(LocalDateTime.now());
    pedidoRepository.save(pedido);
    
    entityManager.flush();
    entityManager.clear();
}
```

## OBJETIVO

Verificar que un detalle especifico en un pedido es eliminado exitosamente. 


## ESCENARIOS

### Escenario 1: Eliminar detalle exitosamente
- **GIVEN**:
  - Detalle con ID 1 y producto con stock 100.
  - `detallePedidoRepository.findById(detalleId)` retorna `Optional.of(detalle)`.
  - `pedidoRepository.findById(1)` retorna `Optional.of(pedido)`.
- **WHEN**:
  - `pedidoServiceImpl.eliminarDetallePedido(1, 10)` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(detallePedidoRepository, times(1)).findById(any())`
  - `verify(detallePedidoRepository, times(1)).delete(any())`
  - `verify(productoRepository, times(1)).save(any())`
  - `verify(pedidoRepository, times(1)).findById(1)`
  - `verify(pedidoRepository, times(1)).save(any())`
  - `verify(entityManager, times(1)).flush()`
  - `verify(entityManager, times(1)).clear()`

### Escenario 2: Eliminar detalle - Detalle no encontrado
- **GIVEN**:
  - `detallePedidoRepository.findById(detalleId)` retorna `Optional.empty()`.
- **WHEN**:
  - `pedidoServiceImpl.eliminarDetallePedido(1, 999)` es invocado.
- **THEN**:
  - `assertThrows(DetallePedidoNotFoundException.class, () -> pedidoServiceImpl.eliminarDetallePedido(1, 999))`
  - `assertEquals("Línea de pedido no encontrada", exception.getMessage())`
  - `verify(detallePedidoRepository, times(1)).findById(any())`
  - `verifyNoInteractions(productoRepository)`
  - `verifyNoInteractions(pedidoRepository)`
  - `verifyNoInteractions(entityManager)`

### Escenario 3: Eliminar detalle - Pedido no encontrado
- **GIVEN**:
  - `detallePedidoRepository.findById(detalleId)` retorna `Optional.of(detalle)`.
  - `pedidoRepository.findById(1)` retorna `Optional.empty()`.
- **WHEN**:
  - `pedidoServiceImpl.eliminarDetallePedido(1, 10)` es invocado.
- **THEN**:
  - `assertThrows(PedidoNotFoundException.class, () -> pedidoServiceImpl.eliminarDetallePedido(1, 10))`
  - `assertEquals("Pedido no encontrado", exception.getMessage())`
  - `verify(detallePedidoRepository, times(1)).findById(any())`
  - `verify(detallePedidoRepository, times(1)).delete(any())`
  - `verify(productoRepository, times(1)).save(any())`
  - `verify(pedidoRepository, times(1)).findById(1)`
  - `verifyNoInteractions(entityManager)`

### Escenario 4: Eliminar detalle - Fallo en persistencia de producto
- **GIVEN**:
  - `detallePedidoRepository.findById(detalleId)` retorna `Optional.of(detalle)`.
  - `productoRepository.save(any())` lanza `RuntimeException`.
- **WHEN**:
  - `pedidoServiceImpl.eliminarDetallePedido(1, 10)` es invocado.
- **THEN**:
  - `assertThrows(RuntimeException.class, () -> pedidoServiceImpl.eliminarDetallePedido(1, 10))`
  - `verify(detallePedidoRepository, times(1)).findById(any())`
  - `verify(detallePedidoRepository, times(1)).delete(any())`
  - `verify(productoRepository, times(1)).save(any())`
  - `verifyNoInteractions(pedidoRepository)`
  - `verifyNoInteractions(entityManager)`

### Escenario 5: Eliminar detalle - Fallo en persistencia de pedido
- **GIVEN**:
  - `detallePedidoRepository.findById(detalleId)` retorna `Optional.of(detalle)`.
  - `productoRepository.save(any())` retorna correctamente.
  - `pedidoRepository.save(any())` lanza `RuntimeException`.
- **WHEN**:
  - `pedidoServiceImpl.eliminarDetallePedido(1, 10)` es invocado.
- **THEN**:
  - `assertThrows(RuntimeException.class, () -> pedidoServiceImpl.eliminarDetallePedido(1, 10))`
  - `verify(detallePedidoRepository, times(1)).findById(any())`
  - `verify(detallePedidoRepository, times(1)).delete(any())`
  - `verify(productoRepository, times(1)).save(any())`
  - `verify(pedidoRepository, times(1)).findById(1)`
  - `verify(pedidoRepository, times(1)).save(any())`
  - `verifyNoInteractions(entityManager)`
