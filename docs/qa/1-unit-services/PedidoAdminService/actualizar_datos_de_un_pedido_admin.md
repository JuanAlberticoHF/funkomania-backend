---
estado: revisado
---

## DESCRIPCIÓN

Actualiza los datos de un pedido específico.

## CODIGO

### Interfaz

```java
PedidoCompletoDTOId actualizarDatosPedido(Long idPedido, AdminUpdatePedidoRequestDTO datosActualizarPedido);
```

### Implementación

```java
public PedidoCompletoDTOId actualizarDatosPedido(Long idPedido, AdminUpdatePedidoRequestDTO datosActualizarPedido) {
    Pedido pedido = pedidoRepository.findById(idPedido)
            .orElseThrow(() -> new PedidoNotFoundException("Pedido no encontrado"));
    
    EstadoPedidoEnum estadoAnterior = pedido.getEstadoPedido();
    
    if (datosActualizarPedido.estadoPedido() != null) pedido.setEstadoPedido(datosActualizarPedido.estadoPedido());
    if (datosActualizarPedido.estadoPago() != null) pedido.setEstadoPago(datosActualizarPedido.estadoPago());
    if (datosActualizarPedido.comentarios() != null) pedido.setComentarios(datosActualizarPedido.comentarios());
    pedido.setUltimaModificacion(LocalDateTime.now());
    
    pedidoRepository.save(pedido);
    
    if (datosActualizarPedido.estadoPedido() != null && !datosActualizarPedido.estadoPedido().equals(estadoAnterior)) {
        notificacionServiceImpl.generarNotificacion(pedido.getUsuario().getIdUsuario(), TipoNotificacionEnum.ESTADO_PEDIDO);
    }
    
    entityManager.flush();
    entityManager.clear();
    
    return obtenerPedidoEnAdminPorId(idPedido);
}
```

### Contexto

- AdminUpdatePedidoRequestDTO: DTO que representa la información necesaria para actualizar un pedido por un administrador
- obtenerPedidoEnAdminPorId(): función que devuelve el pedido completo actualizado.

## OBJETIVO

Verificar que se actualiza los datos de un pedido exitosamente.


## ESCENARIOS

### Escenario 1: Actualizar datos exitosamente - Cambio de estado
- **GIVEN**:
  - Un pedido con ID 1 y estado anterior `PENDIENTE`.
  - `pedidoRepository.findById(1)` retorna `Optional.of(pedido)`.
  - `datosActualizarPedido` tiene `estadoPedido = APROBADO`.
- **WHEN**:
  - `pedidoServiceImpl.actualizarDatosPedido(1, datos)` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(pedidoRepository, times(1)).findById(1)`
  - `verify(pedidoRepository, times(1)).save(any())`
  - `verify(notificacionServiceImpl, times(1)).generarNotificacion(any(), TipoNotificacionEnum.ESTADO_PEDIDO)`
  - `verify(entityManager, times(1)).flush()`
  - `verify(entityManager, times(1)).clear()`

### Escenario 2: Actualizar datos exitosamente - Sin cambio de estado
- **GIVEN**:
  - Un pedido con ID 1 y estado `PENDIENTE`.
  - `pedidoRepository.findById(1)` retorna `Optional.of(pedido)`.
  - `datosActualizarPedido` tiene `estadoPedido = PENDIENTE`.
- **WHEN**:
  - `pedidoServiceImpl.actualizarDatosPedido(1, datos)` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(pedidoRepository, times(1)).findById(1)`
  - `verify(pedidoRepository, times(1)).save(any())`
  - `verifyNoInteractions(notificacionServiceImpl)`
  - `verify(entityManager, times(1)).flush()`
  - `verify(entityManager, times(1)).clear()`

### Escenario 3: Actualizar datos - Pedido no encontrado
- **GIVEN**:
  - `pedidoRepository.findById(999)` retorna `Optional.empty()`.
- **WHEN**:
  - `pedidoServiceImpl.actualizarDatosPedido(999, datos)` es invocado.
- **THEN**:
  - `assertThrows(PedidoNotFoundException.class, () -> pedidoServiceImpl.actualizarDatosPedido(999, datos))`
  - `assertEquals("Pedido no encontrado", exception.getMessage())`
  - `verify(pedidoRepository, times(1)).findById(999)`
  - `verifyNoInteractions(notificacionServiceImpl)`
  - `verifyNoInteractions(entityManager)`

### Escenario 4: Actualizar datos - Datos nulos
- **GIVEN**:
  - `pedidoRepository.findById(1)` retorna `Optional.of(pedido)`.
- **WHEN**:
  - `pedidoServiceImpl.actualizarDatosPedido(1, null)` es invocado.
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> pedidoServiceImpl.actualizarDatosPedido(1, null))`
  - `verify(pedidoRepository, times(1)).findById(1)`
  - `verifyNoInteractions(notificacionServiceImpl)`
  - `verifyNoInteractions(entityManager)`

### Escenario 5: Actualizar datos - Fallo en persistencia
- **GIVEN**:
  - `pedidoRepository.findById(1)` retorna `Optional.of(pedido)`.
  - `pedidoRepository.save(any())` lanza `RuntimeException`.
- **WHEN**:
  - `pedidoServiceImpl.actualizarDatosPedido(1, datos)` es invocado.
- **THEN**:
  - `assertThrows(RuntimeException.class, () -> pedidoServiceImpl.actualizarDatosPedido(1, datos))`
  - `verify(pedidoRepository, times(1)).findById(1)`
  - `verify(pedidoRepository, times(1)).save(any())`
  - `verifyNoInteractions(notificacionServiceImpl)`
  - `verifyNoInteractions(entityManager)`
