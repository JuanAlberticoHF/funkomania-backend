---
estado: revisado
---

## DESCRIPCIÓN

Agrega una nueva línea de pedido a un pedido existente.

## CODIGO

### Interfaz

```java
PedidoCompletoDTOId agregarUnNuevoProductoAlPedido(Long idPedido, AdminAgregarLineaPedidoRequestDTO datosAgregarLineaPedido);
```

### Implementación

```java
public PedidoCompletoDTOId agregarUnNuevoProductoAlPedido(Long idPedido, AdminAgregarLineaPedidoRequestDTO datosAgregarLineaPedido) {
    Pedido pedido = pedidoRepository.findById(idPedido)
            .orElseThrow(() -> new PedidoNotFoundException("Pedido no encontrado"));
    Producto producto = productoRepository.findById(datosAgregarLineaPedido.idProducto())
            .orElseThrow(() -> new ProductoNotFoundException("Producto no encontrado"));

    DetallePedidoId detalleId = new DetallePedidoId(pedido.getIdPedido(), producto.getId());
    DetallePedido detalle = detallePedidoRepository.findById(detalleId).orElse(
            DetallePedido.builder()
                    .id(detalleId)
                    .pedido(pedido)
                    .producto(producto)
                    .iva(producto.getIva())
                    .build()
    );

    if (producto.getStock() < datosAgregarLineaPedido.cantidad()) {
        throw new InsufficientStockException("No hay suficiente stock para el producto: " + producto.getNombre());
    }
    
    detalle.setCantidad(detalle.getCantidad() == null ? datosAgregarLineaPedido.cantidad() : detalle.getCantidad() + datosAgregarLineaPedido.cantidad());
    detalle.setPrecioUnitario(producto.getPrecio());

    producto.setStock(producto.getStock() - datosAgregarLineaPedido.cantidad());
    
    detallePedidoRepository.save(detalle);

    productoRepository.save(producto);

    pedido.setUltimaModificacion(LocalDateTime.now());
    pedidoRepository.save(pedido);

    entityManager.flush();
    entityManager.clear();
    
    return obtenerPedidoEnAdminPorId(pedido.getIdPedido());
}
```

## OBJETIVO

Verificar que se añade un producto a un pedido existente exitosamente.


## ESCENARIOS

### Escenario 1: Agregar producto exitosamente - Nuevo detalle
- **GIVEN**:
  - Un pedido con ID 1 y un producto con ID 10 y stock 100.
  - `pedidoRepository.findById(1)` retorna `Optional.of(pedido)`.
  - `productoRepository.findById(10)` retorna `Optional.of(producto)`.
  - `detallePedidoRepository.findById(detalleId)` retorna `Optional.empty()`.
  - `datosAgregarLineaPedido.cantidad()` es 5.
- **WHEN**:
  - `pedidoServiceImpl.agregarUnNuevoProductoAlPedido(1, datos)` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(pedidoRepository, times(1)).findById(1)`
  - `verify(productoRepository, times(1)).findById(10)`
  - `verify(detallePedidoRepository, times(1)).findById(any())`
  - `verify(detallePedidoRepository, times(1)).save(any())`
  - `verify(productoRepository, times(1)).save(any())`
  - `verify(pedidoRepository, times(1)).save(any())`

### Escenario 2: Agregar producto exitosamente - Detalle existente
- **GIVEN**:
  - Un pedido con ID 1 y un producto con ID 10 y stock 100.
  - `pedidoRepository.findById(1)` retorna `Optional.of(pedido)`.
  - `productoRepository.findById(10)` retorna `Optional.of(producto)`.
  - `detallePedidoRepository.findById(detalleId)` retorna `Optional.of(detalle)`.
  - `detalle.getCantidad()` es 5.
  - `datosAgregarLineaPedido.cantidad()` es 5 (total 10).
- **WHEN**:
  - `pedidoServiceImpl.agregarUnNuevoProductoAlPedido(1, datos)` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(pedidoRepository, times(1)).findById(1)`
  - `verify(productoRepository, times(1)).findById(10)`
  - `verify(detallePedidoRepository, times(1)).findById(any())`
  - `verify(detallePedidoRepository, times(1)).save(any())`
  - `verify(productoRepository, times(1)).save(any())`
  - `verify(pedidoRepository, times(1)).save(any())`

### Escenario 3: Agregar producto - Pedido no encontrado
- **GIVEN**:
  - `pedidoRepository.findById(999)` retorna `Optional.empty()`.
- **WHEN**:
  - `pedidoServiceImpl.agregarUnNuevoProductoAlPedido(999, datos)` es invocado.
- **THEN**:
  - `assertThrows(PedidoNotFoundException.class, () -> pedidoServiceImpl.agregarUnNuevoProductoAlPedido(999, datos))`
  - `assertEquals("Pedido no encontrado", exception.getMessage())`
  - `verify(pedidoRepository, times(1)).findById(999)`
  - `verifyNoInteractions(productoRepository)`
  - `verifyNoInteractions(detallePedidoRepository)`

### Escenario 4: Agregar producto - Producto no encontrado
- **GIVEN**:
  - `pedidoRepository.findById(1)` retorna `Optional.of(pedido)`.
  - `productoRepository.findById(999)` retorna `Optional.empty()`.
- **WHEN**:
  - `pedidoServiceImpl.agregarUnNuevoProductoAlPedido(1, datos)` es invocado (con producto ID 999).
- **THEN**:
  - `assertThrows(ProductoNotFoundException.class, () -> pedidoServiceImpl.agregarUnNuevoProductoAlPedido(1, datos))`
  - `assertEquals("Producto no encontrado", exception.getMessage())`
  - `verify(pedidoRepository, times(1)).findById(1)`
  - `verify(productoRepository, times(1)).findById(999)`
  - `verifyNoInteractions(detallePedidoRepository)`

### Escenario 5: Agregar producto - Stock insuficiente
- **GIVEN**:
  - Un pedido con ID 1 y un producto con ID 10 y stock 5.
  - `pedidoRepository.findById(1)` retorna `Optional.of(pedido)`.
  - `productoRepository.findById(10)` retorna `Optional.of(producto)`.
  - `datosAgregarLineaPedido.cantidad()` es 10.
- **WHEN**:
  - `pedidoServiceImpl.agregarUnNuevoProductoAlPedido(1, datos)` es invocado.
- **THEN**:
  - `assertThrows(InsufficientStockException.class, () -> pedidoServiceImpl.agregarUnNuevoProductoAlPedido(1, datos))`
  - `assertEquals("No hay suficiente stock para el producto: " + producto.getNombre(), exception.getMessage())`
  - `verify(pedidoRepository, times(1)).findById(1)`
  - `verify(productoRepository, times(1)).findById(10)`
  - `verifyNoInteractions(detallePedidoRepository)`

### Escenario 6: Agregar producto - Fallo en persistencia de detalle
- **GIVEN**:
  - Un pedido con ID 1 y un producto con ID 10 y stock 100.
  - `pedidoRepository.findById(1)` retorna `Optional.of(pedido)`.
  - `productoRepository.findById(10)` retorna `Optional.of(producto)`.
  - `detallePedidoRepository.save(any())` lanza `RuntimeException`.
- **WHEN**:
  - `pedidoServiceImpl.agregarUnNuevoProductoAlPedido(1, datos)` es invocado.
- **THEN**:
  - `assertThrows(RuntimeException.class, () -> pedidoServiceImpl.agregarUnNuevoProductoAlPedido(1, datos))`
  - `verify(pedidoRepository, times(1)).findById(1)`
  - `verify(productoRepository, times(1)).findById(10)`
  - `verify(detallePedidoRepository, times(1)).save(any())`
  - `verify(pedidoRepository, never()).save(any())`
  - `verify(productoRepository, never()).save(any())`
