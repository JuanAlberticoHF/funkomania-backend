---
estado: revisado
---

## DESCRIPCIÓN

Actualiza el estado de un pedido específico, utilizando el ID del pedido para identificar cuál pedido se desea actualizar.

## CODIGO

### Interfaz

```java
void crearPedidoParaUsuario(CrearPedidoAdminRequestDTO datosCrearPedido);
```

### Implementación

```java
public void crearPedidoParaUsuario(CrearPedidoAdminRequestDTO datosCrearPedido) {
    Usuario usuario = usuarioRepository.findById(datosCrearPedido.idUsuario())
            .orElseThrow(() -> new UsuarioNotFoundException("Usuario no encontrado"));
    Direccion direccion = direccionRepository.findById(datosCrearPedido.idDireccion())
            .orElseThrow(() -> new DireccionNotFoundException("Dirección no encontrada"));
    MetodoPago metodoPago = metodoPagoRepository.findById(datosCrearPedido.idMetodoPago())
            .orElseThrow(() -> new MetodoPagoNotFoundException("Método de pago no encontrado"));

    if (!Objects.equals(direccion.getUsuario().getIdUsuario(), usuario.getIdUsuario())) {
        throw new NotNotificationOwnerException("La dirección no pertenece al usuario especificado");
    }

    Pedido nuevoPedido = Pedido.builder()
            .usuario(usuario)
            .fechaPedido(LocalDateTime.now())
            .ultimaModificacion(LocalDateTime.now())
            .estadoPedido(datosCrearPedido.estadoPedido())
            .estadoPago(datosCrearPedido.estadoPago())
            .direccion(direccion)
            .metodoPago(metodoPago)
            .comentarios(datosCrearPedido.comentarios())
            .codigoPedido("PED-" + System.currentTimeMillis())
            .build();

    pedidoRepository.save(nuevoPedido);
    
    for (var productoDTO : datosCrearPedido.productos()) {
        Producto producto = productoRepository.findById(productoDTO.getIdProducto())
                .orElseThrow(() -> new ProductoNotFoundException("Producto no encontrado"));

        if (productoDTO.getCantidad() > producto.getStock()) {
            throw new InsufficientStockException("No hay suficiente stock para el producto: " + producto.getNombre());
        }
        
        DetallePedidoId id = new DetallePedidoId(nuevoPedido.getIdPedido(), producto.getId());
        DetallePedido detalle = DetallePedido.builder()
                .id(id)
                .pedido(nuevoPedido)
                .producto(producto)
                .precioUnitario(producto.getPrecio())
                .cantidad(productoDTO.getCantidad())
                .iva(producto.getIva())
                .build();
        
        detallePedidoRepository.save(detalle);

        producto.setStock(producto.getStock() - productoDTO.getCantidad());
        productoRepository.save(producto);
    }

    notificacionServiceImpl.generarNotificacion(nuevoPedido.getUsuario().getIdUsuario(), TipoNotificacionEnum.ESTADO_PEDIDO);
}
```

## Contexto

- CrearPedidoAdminRequestDTO: DTO que contiene la información del id del usuario, dirección, método de pago, estado del pedido, estado del pago, comentarios y el listado del producto.

## OBJETIVO

Verificar que al proporcionar la información del pedido necesaria este se crea.


## ESCENARIOS

### Escenario 1: Crear pedido exitosamente - Caso exitoso
- **GIVEN**:
  - Un usuario con ID 1, una dirección con el ID del usuario 1, y un método de pago válido.
  - `usuarioRepository.findById(1)` retorna `Optional.of(usuario)`.
  - `direccionRepository.findById(2)` retorna `Optional.of(direccion)` (donde `direccion.getUsuario().getIdUsuario()` es 1).
  - `metodoPagoRepository.findById(3)` retorna `Optional.of(metodoPago)`.
  - Un producto con stock suficiente.
  - `productoRepository.findById(4)` retorna `Optional.of(producto)`.
- **WHEN**:
  - `pedidoServiceImpl.crearPedidoParaUsuario(datos)` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(usuarioRepository, times(1)).findById(1)`
  - `verify(direccionRepository, times(1)).findById(2)`
  - `verify(metodoPagoRepository, times(1)).findById(3)`
  - `verify(pedidoRepository, times(1)).save(any())`
  - `verify(productoRepository, times(1)).findById(4)`
  - `verify(detallePedidoRepository, times(1)).save(any())`
  - `verify(productoRepository, times(1)).save(any())`
  - `verify(notificacionServiceImpl, times(1)).generarNotificacion(1, TipoNotificacionEnum.ESTADO_PEDIDO)`

### Escenario 2: Crear pedido - Usuario no encontrado
- **GIVEN**:
  - `usuarioRepository.findById(999)` retorna `Optional.empty()`.
- **WHEN**:
  - `pedidoServiceImpl.crearPedidoParaUsuario(datos)` es invocado (con `idUsuario = 999`).
- **THEN**:
  - `assertThrows(UsuarioNotFoundException.class, () -> pedidoServiceImpl.crearPedidoParaUsuario(datos))`
  - `assertEquals("Usuario no encontrado", exception.getMessage())`
  - `verify(usuarioRepository, times(1)).findById(999)`
  - `verifyNoInteractions(direccionRepository)`
  - `verifyNoInteractions(metodoPagoRepository)`

### Escenario 3: Crear pedido - Dirección no encontrada
- **GIVEN**:
  - `usuarioRepository.findById(1)` retorna `Optional.of(usuario)`.
  - `direccionRepository.findById(999)` retorna `Optional.empty()`.
- **WHEN**:
  - `pedidoServiceImpl.crearPedidoParaUsuario(datos)` es invocado (con `idDireccion = 999`).
- **THEN**:
  - `assertThrows(DireccionNotFoundException.class, () -> pedidoServiceImpl.crearPedidoParaUsuario(datos))`
  - `assertEquals("Dirección no encontrada", exception.getMessage())`
  - `verify(usuarioRepository, times(1)).findById(1)`
  - `verify(direccionRepository, times(1)).findById(999)`
  - `verifyNoInteractions(metodoPagoRepository)`

### Escenario 4: Crear pedido - Método de pago no encontrado
- **GIVEN**:
  - `usuarioRepository.findById(1)` retorna `Optional.of(usuario)`.
  - `direccionRepository.findById(2)` retorna `Optional.of(direccion)`.
  - `metodoPagoRepository.findById(999)` retorna `Optional.empty()`.
- **WHEN**:
  - `pedidoServiceImpl.crearPedidoParaUsuario(datos)` es invocado (con `idMetodoPago = 999`).
- **THEN**:
  - `assertThrows(MetodoPagoNotFoundException.class, () -> pedidoServiceImpl.crearPedidoParaUsuario(datos))`
  - `assertEquals("Método de pago no encontrado", exception.getMessage())`
  - `verify(usuarioRepository, times(1)).findById(1)`
  - `verify(direccionRepository, times(1)).findById(2)`
  - `verify(metodoPagoRepository, times(1)).findById(999)`
  - `verifyNoInteractions(pedidoRepository)`

### Escenario 5: Crear pedido - Dirección no pertenece al usuario
- **GIVEN**:
  - `usuarioRepository.findById(1)` retorna `Optional.of(usuario)`.
  - `direccionRepository.findById(2)` retorna `Optional.of(direccion)` (donde `direccion.getUsuario().getIdUsuario()` es 2).
  - `metodoPagoRepository.findById(3)` retorna `Optional.of(metodoPago)`.
- **WHEN**:
  - `pedidoServiceImpl.crearPedidoParaUsuario(datos)` es invocado.
- **THEN**:
  - `assertThrows(NotNotificationOwnerException.class, () -> pedidoServiceImpl.crearPedidoParaUsuario(datos))`
  - `assertEquals("La dirección no pertenece al usuario especificado", exception.getMessage())`
  - `verify(usuarioRepository, times(1)).findById(1)`
  - `verify(direccionRepository, times(1)).findById(2)`
  - `verify(metodoPagoRepository, times(1)).findById(3)`
  - `verifyNoInteractions(pedidoRepository)`

### Escenario 6: Crear pedido - Producto no encontrado
- **GIVEN**:
  - `usuarioRepository.findById(1)` retorna `Optional.of(usuario)`.
  - `direccionRepository.findById(2)` retorna `Optional.of(direccion)`.
  - `metodoPagoRepository.findById(3)` retorna `Optional.of(metodoPago)`.
  - `pedidoRepository.save(nuevoPedido)` se ejecuta.
  - `productoRepository.findById(4)` retorna `Optional.empty()`.
- **WHEN**:
  - `pedidoServiceImpl.crearPedidoParaUsuario(datos)` es invocado (con producto ID 4).
- **THEN**:
  - `assertThrows(ProductoNotFoundException.class, () -> pedidoServiceImpl.crearPedidoParaUsuario(datos))`
  - `assertEquals("Producto no encontrado", exception.getMessage())`
  - `verify(usuarioRepository, times(1)).findById(1)`
  - `verify(direccionRepository, times(1)).findById(2)`
  - `verify(metodoPagoRepository, times(1)).findById(3)`
  - `verify(pedidoRepository, times(1)).save(any())`
  - `verify(productoRepository, times(1)).findById(4)`
  - `verifyNoInteractions(detallePedidoRepository)`

### Escenario 7: Crear pedido - Stock insuficiente
- **GIVEN**:
  - `usuarioRepository.findById(1)` retorna `Optional.of(usuario)`.
  - `direccionRepository.findById(2)` retorna `Optional.of(direccion)`.
  - `metodoPagoRepository.findById(3)` retorna `Optional.of(metodoPago)`.
  - `pedidoRepository.save(nuevoPedido)` se ejecuta.
  - `productoRepository.findById(4)` retorna `Optional.of(producto)` (con stock 5).
  - `datosCrearPedido.productos()` contiene un producto con cantidad 10.
- **WHEN**:
  - `pedidoServiceImpl.crearPedidoParaUsuario(datos)` es invocado.
- **THEN**:
  - `assertThrows(InsufficientStockException.class, () -> pedidoServiceImpl.crearPedidoParaUsuario(datos))`
  - `assertEquals("No hay suficiente stock para el producto: " + producto.getNombre(), exception.getMessage())`
  - `verify(usuarioRepository, times(1)).findById(1)`
  - `verify(direccionRepository, times(1)).findById(2)`
  - `verify(metodoPagoRepository, times(1)).findById(3)`
  - `verify(pedidoRepository, times(1)).save(any())`
  - `verify(productoRepository, times(1)).findById(4)`
  - `verifyNoInteractions(detallePedidoRepository)`

### Escenario 8: Crear pedido - Fallo en persistencia de pedido
- **GIVEN**:
  - `usuarioRepository.findById(1)` retorna `Optional.of(usuario)`.
  - `direccionRepository.findById(2)` retorna `Optional.of(direccion)`.
  - `metodoPagoRepository.findById(3)` retorna `Optional.of(metodoPago)`.
  - `pedidoRepository.save(nuevoPedido)` lanza `RuntimeException`.
- **WHEN**:
  - `pedidoServiceImpl.crearPedidoParaUsuario(datos)` es invocado.
- **THEN**:
  - `assertThrows(RuntimeException.class, () -> pedidoServiceImpl.crearPedidoParaUsuario(datos))`
  - `verify(usuarioRepository, times(1)).findById(1)`
  - `verify(direccionRepository, times(1)).findById(2)`
  - `verify(metodoPagoRepository, times(1)).findById(3)`
  - `verify(pedidoRepository, times(1)).save(any())`
  - `verifyNoInteractions(detallePedidoRepository)`
  - `verifyNoInteractions(productoRepository)`
