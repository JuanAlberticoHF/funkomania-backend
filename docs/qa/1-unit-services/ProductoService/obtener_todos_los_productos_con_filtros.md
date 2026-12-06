---
estado: pendiente de revisar
---

## DESCRIPCIÓN

Obtiene una lista de productos.

## CODIGO

### Interfaz

```java
Page<VistaProductosCatalogoDTOId> getAllProductos(String search, Long idCategoria, Double precioMin, Double precioMax, Boolean oferta, Pageable pageable);
```

### Implementación

```java
public Page<VistaProductosCatalogoDTOId> getAllProductos(
        String search, Long idCategoria, Double precioMin, Double precioMax, Boolean oferta, Pageable pageable) {
    log.info("Obteniendo catálogo de productos paginado.");
    Specification<VistaProductosCatalogo> spec = ServiceUtils.getVistaProductosCatalogoSpecifications
            (search, idCategoria, precioMin, precioMax, oferta);

    // Ejecutar la consulta con la especificación y mapear los resultados a DTO
    if (spec != null) {
        return vistaProductoRepository.findAll(spec, pageable)
                .map(VistaProductosCatalogoDTOId::new);
    } else {
        return vistaProductoRepository.findAll(pageable)
                .map(VistaProductosCatalogoDTOId::new);
    }
}
```

### Contexto

- `ServiceUtils.getVistaProductosCatalogoSpecifications`: Método auxiliar que permite construir la especificación para aplicar búsquedas con filtros. El repositorio implementa JpaSpecificationExecutor para poder utilizar especificaciones.

## OBJETIVO

Verificar que al obtener todos los productos con o sin filtros, se obtiene el listado exitosamente.

## ESCENARIOS

### Escenario 1: Éxito - Con filtros aplicados
- **GIVEN**:
  - `search` = "nombre"
  - `idCategoria` = 1L
  - `precioMin` = 10.0
  - `precioMax` = 100.0
  - `oferta` = true
  - `pageable` = `PageRequest.of(0, 10)`
  - `ServiceUtils.getVistaProductosCatalogoSpecifications` returns a non-null `Specification`
  - `vistaProductoRepository.findAll(spec, pageable)` returns a `Page` of products
- **WHEN**:
  - `productoService.getAllProductos("nombre", 1L, 10.0, 100.0, true, pageable)`
- **THEN**:
  - `verify(vistaProductoRepository, times(1)).findAll(any(Specification.class), eq(pageable))`
  - `assertNotNull(result)`

### Escenario 2: Éxito - Sin filtros (spec nulo)
- **GIVEN**:
  - `search` = "nombre"
  - `idCategoria` = 1L
  - `precioMin` = 10.0
  - `precioMax` = 100.0
  - `oferta` = true
  - `pageable` = `PageRequest.of(0, 10)`
  - `ServiceUtils.getVistaProductosCatalogoSpecifications` returns `null`
  - `vistaProductoRepository.findAll(pageable)` returns a `Page` of products
- **WHEN**:
  - `productoService.getAllProductos("nombre", 1L, 10.0, 100.0, true, pageable)`
- **THEN**:
  - `verify(vistaProductoRepository, times(1)).findAll(eq(pageable))`
  - `assertNotNull(result)`

### Escenario 3: Error - Parámetro search nulo
- **GIVEN**:
  - `search` = `null`
  - `idCategoria` = 1L
  - `precioMin` = 10.0
  - `precioMax` = 100.0
  - `oferta` = true
  - `pageable` = `PageRequest.of(0, 10)`
- **WHEN**:
  - `productoService.getAllProductos(null, 1L, 10.0, 100.0, true, pageable)`
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> productoService.getAllProductos(null, 1L, 10.0, 100.0, true, pageable))`
  - `verifyNoInteractions(vistaProductoRepository)`

### Escenario 4: Error - Parámetro idCategoria nulo
- **GIVEN**:
  - `search` = "nombre"
  - `idCategoria` = `null`
  - `precioMin` = 10.0
  - `precioMax` = 100.0
  - `oferta` = true
  - `pageable` = `PageRequest.of(0, 10)`
- **WHEN**:
  - `productoService.getAllProductos("nombre", null, 10.0, 100.0, true, pageable)`
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> productoService.getAllProductos("nombre", null, 10.0, 100.0, true, pageable))`
  - `verifyNoInteractions(vistaProductoRepository)`

### Escenario 5: Error - Parámetro precioMin nulo
- **GIVEN**:
  - `search` = "nombre"
  - `idCategoria` = 1L
  - `precioMin` = `null`
  - `precioMax` = 100.0
  - `oferta` = true
  - `pageable` = `PageRequest.of(0, 10)`
- **WHEN**:
  - `productoService.getAllProductos("nombre", 1L, null, 100.0, true, pageable)`
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> productoService.getAllProductos("nombre", 1L, null, 100.0, true, pageable))`
  - `verifyNoInteractions(vistaProductoRepository)`

### Escenario 6: Error - Parámetro precioMax nulo
- **GIVEN**:
  - `search` = "nombre"
  - `idCategoria` = 1L
  - `precioMin` = 10.0
  - `precioMax` = `null`
  - `oferta` = true
  - `pageable` = `PageRequest.of(0, 10)`
- **WHEN**:
  - `productoService.getAllProductos("nombre", 1L, 10.0, null, true, pageable)`
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> productoService.getAllProductos("nombre", 1L, 10.0, null, true, pageable))`
  - `verifyNoInteractions(vistaProductoRepository)`

### Escenario 7: Error - Parámetro oferta nulo
- **GIVEN**:
  - `search` = "nombre"
  - `idCategoria` = 1L
  - `precioMin` = 10.0
  - `precioMax` = 100.0
  - `oferta` = `null`
  - `pageable` = `PageRequest.of(0, 10)`
- **WHEN**:
  - `productoService.getAllProductos("nombre", 1L, 10.0, 100.0, null, pageable)`
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> productoService.getAllProductos("nombre", 1L, 10.0, 100.0, null, pageable))`
  - `verifyNoInteractions(vistaProductoRepository)`

### Escenario 8: Error - Parámetro pageable nulo
- **GIVEN**:
  - `search` = "nombre"
  - `idCategoria` = 1L
  - `precioMin` = 10.0
  - `precioMax` = 100.0
  - `oferta` = true
  - `pageable` = `null`
- **WHEN**:
  - `productoService.getAllProductos("nombre", 1L, 10.0, 100.0, true, null)`
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> productoService.getAllProductos("nombre", 1L, 10.0, 100.0, true, null))`
  - `verifyNoInteractions(vistaProductoRepository)`

### Escenario 9: Error - Fallo en persistencia
- **GIVEN**:
  - `search` = "nombre"
  - `idCategoria` = 1L
  - `precioMin` = 10.0
  - `precioMax` = 100.0
  - `oferta` = true
  - `pageable` = `PageRequest.of(0, 10)`
  - `ServiceUtils.getVistaProductosCatalogoSpecifications` returns a non-null `Specification`
  - `vistaProductoRepository.findAll(spec, pageable)` throws `RuntimeException`
- **WHEN**:
  - `productoService.getAllProductos("nombre", 1L, 10.0, 100.0, true, pageable)`
- **THEN**:
  - `assertThrows(RuntimeException.class, () -> productoService.getAllProductos("nombre", 1L, 10.0, 100.0, true, pageable))`
  - `verify(vistaProductoRepository, times(1)).findAll(any(Specification.class), eq(pageable))`
