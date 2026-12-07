---
estado: revisado
---

## DESCRIPCIÓN

Obtiene todos los pedidos de administrador que coinciden con los criterios de búsqueda proporcionados.

## CODIGO

### Interfaz

```java
List getAllPedidosAdmin(
            Long idPedido, String codigoPedido, String usuario, LocalDateTime fechaPedido, EstadoPedidoEnum estadoPedido,
            EstadoPagoEnum estadoPago, String metodoPago);
```

### Implementación

```java
@Override
public List getAllPedidosAdmin(Long idPedido, String codigoPedido, String usuario, LocalDateTime fechaPedido, EstadoPedidoEnum estadoPedido, EstadoPagoEnum estadoPago, String metodoPago) {
    Specification spec = Specification.anyOf();

    if (idPedido != null && idPedido > 0) {
        spec = spec.and(PedidosAdminSpecification.busquedaPorIdPedido(idPedido));
    }
    if (codigoPedido != null && !codigoPedido.isEmpty()) {
        spec = spec.and(PedidosAdminSpecification.busquedaPorCodigoPedido(codigoPedido));
    }
    if (usuario != null && !usuario.isEmpty()) {
        spec = spec.and(PedidosAdminSpecification.busquedaContiene(usuario));
    }
    if (fechaPedido != null) {
        spec = spec.and(PedidosAdminSpecification.busquedaPorFechaPedido(fechaPedido));
    }
    if (estadoPedido != null) {
        spec = spec.and(PedidosAdminSpecification.busquedaPorEstadoPedido(estadoPedido));
    }
    if (estadoPago != null) {
        spec = spec.and(PedidosAdminSpecification.busquedaPorEstadoPago(estadoPago));
    }
    if (metodoPago != null && !metodoPago.isEmpty()) {
        spec = spec.and(PedidosAdminSpecification.busquedaPorMetodoPago(metodoPago));
    }

    return vistaPedidosAdminRepository.findAll(spec)
            .stream().map(VistaPedidosAdminDTOId::new).toList();
}

```

### Contexto

- Las especificaciones sirve para añadir filtros a la búsqueda en repositorios que implementan JpaSpecificationExecutor.

## OBJETIVO

Verificar que se obtiene todos los pedidos, tanto con filtros como sin filtros.


## ESCENARIOS

### Escenario 1: Obtener todos los pedidos - Sin filtros
- **GIVEN**:
  - Todos los parámetros de búsqueda son nulos o vacíos.
  - `vistaPedidosAdminRepository.findAll(Specification.anyOf())` retorna una lista de `VistaPedidosAdmin`.
- **WHEN**:
  - `pedidoServiceImpl.getAllPedidosAdmin(null, null, null, null, null, null, null)` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `assertFalse(resultado.isEmpty())` (o `assertTrue` si se espera que haya datos)
  - `verify(vistaPedidosAdminRepository, times(1)).findAll(any())`

### Escenario 2: Obtener todos los pedidos - Con filtros específicos
- **GIVEN**:
  - Parámetros de búsqueda: `idPedido = 1`, `codigoPedido = "PED-123"`.
  - `vistaPedidosAdminRepository.findAll(spec)` retorna una lista de `VistaPedidosAdmin`.
- **WHEN**:
  - `pedidoServiceImpl.getAllPedidosAdmin(1L, "PED-123", null, null, null, null, null)` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(vistaPedidosAdminRepository, times(1)).findAll(any())`

### Escenario 3: Obtener todos los pedidos - Parámetro idPedido nulo
- **GIVEN**:
  - `idPedido` es nulo.
  - `vistaPedidosAdminRepository.findAll(Specification.anyOf())` retorna una lista de `VistaPedidosAdmin`.
- **WHEN**:
  - `pedidoServiceImpl.getAllPedidosAdmin(null, "PED-123", null, null, null, null, null)` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(vistaPedidosAdminRepository, times(1)).findAll(any())`

### Escenario 4: Obtener todos los pedidos - Parámetro codigoPedido nulo
- **GIVEN**:
  - `codigoPedido` es nulo.
  - `vistaPedidosAdminRepository.findAll(Specification.anyOf())` retorna una lista de `VistaPedidosAdmin`.
- **WHEN**:
  - `pedidoServiceImpl.getAllPedidosAdmin(1L, null, null, null, null, null, null)` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(vistaPedidosAdminRepository, times(1)).findAll(any())`

### Escenario 5: Obtener todos los pedidos - Parámetro usuario nulo
- **GIVEN**:
  - `usuario` es nulo.
  - `vistaPedidosAdminRepository.findAll(Specification.anyOf())` retorna una lista de `VistaPedidosAdmin`.
- **WHEN**:
  - `pedidoServiceImpl.getAllPedidosAdmin(1L, "PED-123", null, null, null, null, null)` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(vistaPedidosAdminRepository, times(1)).findAll(any())`

### Escenario 6: Obtener todos los pedidos - Parámetro fechaPedido nulo
- **GIVEN**:
  - `fechaPedido` es nulo.
  - `vistaPedidosAdminRepository.findAll(Specification.anyOf())` retorna una lista de `VistaPedidosAdmin`.
- **WHEN**:
  - `pedidoServiceImpl.getAllPedidosAdmin(1L, "PED-123", null, null, null, null, null)` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(vistaPedidosAdminRepository, times(1)).findAll(any())`

### Escenario 7: Obtener todos los pedidos - Parámetro estadoPedido nulo
- **GIVEN**:
  - `estadoPedido` es nulo.
  - `vistaPedidosAdminRepository.findAll(Specification.anyOf())` retorna una lista de `VistaPedidosAdmin`.
- **WHEN**:
  - `pedidoServiceImpl.getAllPedidosAdmin(1L, "PED-123", null, null, null, null, null)` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(vistaPedidosAdminRepository, times(1)).findAll(any())`

### Escenario 8: Obtener todos los pedidos - Parámetro estadoPago nulo
- **GIVEN**:
  - `estadoPago` es nulo.
  - `vistaPedidosAdminRepository.findAll(Specification.anyOf())` retorna una lista de `VistaPedidosAdmin`.
- **WHEN**:
  - `pedidoServiceImpl.getAllPedidosAdmin(1L, "PED-123", null, null, null, null, null)` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(vistaPedidosAdminRepository, times(1)).findAll(any())`

### Escenario 9: Obtener todos los pedidos - Parámetro metodoPago nulo
- **GIVEN**:
  - `metodoPago` es nulo.
  - `vistaPedidosAdminRepository.findAll(Specification.anyOf())` retorna una lista de `VistaPedidosAdmin`.
- **WHEN**:
  - `pedidoServiceImpl.getAllPedidosAdmin(1L, "PED-123", null, null, null, null, null)` es invocado.
- **THEN**:
  - `assertNotNull(resultado)`
  - `verify(vistaPedidosAdminRepository, times(1)).findAll(any())`
