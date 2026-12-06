---
estado: pendiente de revisar
---

## DESCRIPCIÓN

Obtiene una lista de productos en oferta, con paginación y ordenamiento.

## CODIGO

### Interfaz

```java
Page<VistaProductosCatalogoDTOId> getAllProductosEnOfertaActivos(String search, Long idCategoria, Double precioMin, Double precioMax, Pageable pageable);
```

### Implementación

```java
public Page<VistaProductosCatalogoDTOId> getAllProductosEnOfertaActivos(
        String search, Long idCategoria, Double precioMin, Double precioMax, Pageable pageable) {
    log.info("Obteniendo catálogo de productos en oferta.");
    Specification<VistaProductosCatalogo> spec = ServiceUtils.getVistaProductosCatalogoSpecifications
            (search, idCategoria, precioMin, precioMax, null);

    // Ejecutar la consulta con la especificación y mapear los resultados a DTO
    if (spec != null) {
        return vistaProductoRepository.findAllEnOfertaVigenteYActivo(spec, pageable)
                .map(VistaProductosCatalogoDTOId::new);
    } else {
        return vistaProductoRepository.findAllEnOfertaVigenteYActivo(pageable)
                .map(VistaProductosCatalogoDTOId::new);
    }
}
```

### Contexto

- `ServiceUtils.getVistaProductosCatalogoSpecifications`: Metodo auxiliar que permite construir la especificación para aplicar búsquedas con filtros. El repositorio implementa JpaSpecificationExecutor para poder utilizar especificaciones.

## OBJETIVO

Verificar que al obtener todos los productos en ofertas con o sin filtros, se obtiene el listado exitosamente.

## ESCENARIOS

### Escenario 1: Éxito - Con filtros aplicados
- **GIVEN**:
  - `search` = "nombre"
  - `idCategoria` = 1L
  - `precioMin` = 10.0
  - `precioMax` = 100.0
  - `pageable` = `PageRequest.of(0, 10)`
  - `ServiceUtils.getVistaProductosCatalogoSpecifications` returns a non-null `Specification`
  - `vistaProductoRepository.findAllEnOfertaVigenteYActivo(spec, pageable)` returns a `Page` of products
- **WHEN**:
  - `productoService.getAllProductosEnOfertaActivos("nombre", 1L, 10.0, 100.0, pageable)`
- **THEN**:
  - `verify(vistaProductoRepository, times(1)).findAllEnOfertaVigenteYActivo(any(Specification.class), eq(pageable))`
  - `assertNotNull(result)`

### Escenario 2: Éxito - Sin filtros (spec nulo)
- **GIVEN**:
  - `search` = "nombre"
  - `idCategoria` = 1L
  - `precioMin` = 10.0
  - `precioMax` = 100.0
  - `pageable` = `PageRequest.of(0, 10)`
  - `ServiceUtils.getVistaProductosCatalogoSpecifications` returns `null`
  - `vistaProductoRepository.findAllEnOfertaVigenteYActivo(pageable)` returns a `Page` of products
- **WHEN**:
  - `productoService.getAllProductosEnOfertaActivos("nombre", 1L, 10.0, 100.0, pageable)`
- **THEN**:
  - `verify(vistaProductoRepository, times(1)).findAllEnOfertaVigenteYActivo(eq(pageable))`
  - `assertNotNull(result)`

### Escenario 3: Error - Parámetro search nulo
- **GIVEN**:
  - `search` = `null`
  - `idCategoria` = 1L
  - `precioMin` = 10.0
  - `precioMax` = 100.0
  - `pageable` = `PageRequest.of(0, 10)`
- **WHEN**:
  - `productoService.getAllProductosEnOfertaActivos(null, 1L, 10.0, 100.0, pageable)`
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> productoService.getAllProductosEnOfertaActivos(null, 1L, 10.0, 100.0, pageable))`
  - `verifyNoInteractions(vistaProductoRepository)`

### Escenario 4: Error - Parámetro idCategoria nulo
- **GIVEN**:
  - `search` = "nombre"
  - `idCategoria` = `null`
  - `precioMin` = 10.0
  - `precioMax` = 100.0
  - `pageable` = `PageRequest.of(0, 10)`
- **WHEN**:
  - `productoService.getAllProductosEnOfertaActivos("nombre", null, 10.0, 100.0, pageable)`
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> productoService.getAllProductosEnOfertaActivos("nombre", null, 10.0, 100.0, pageable))`
  - `verifyNoInteractions(vistaProductoRepository)`

### Escenario 5: Error - Parámetro precioMin nulo
- **GIVEN**:
  - `search` = "nombre"
  - `idCategoria` = 1L
  - `precioMin` = `null`
  - `precioMax` = 100.0
  - `pageable` = `PageRequest.of(0, 10)`
- **WHEN**:
  - `productoService.getAllProductosEnOfertaActivos("nombre", 1L, null, 100.0, pageable)`
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> productoService.getAllProductosEnOfertaActivos("nombre", 1L, null, 100.0, pageable))`
  - `verifyNoInteractions(vistaProductoRepository)`

### Escenario 6: Error - Parámetro precioMax nulo
- **GIVEN**:
  - `search` = "nombre"
  - `idCategoria` = 1L
  - `precioMin` = 10.0
  - `precioMax` = `null`
  - `pageable` = `PageRequest.of(0, 10)`
- **WHEN**:
  - `productoService.getAllProductosEnOfertaActivos("nombre", 1L, 10.0, null, pageable)`
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> productoService.getAllProductosEnOfertaActivos("nombre", 1L, 10.0, null, pageable))`
  - `verifyNoInteractions(vistaProductoRepository)`

### Escenario 7: Error - Parámetro pageable nulo
- **GIVEN**:
  - `search` = "nombre"
  - `idCategoria` = 1L
  - `precioMin` = 10.0
  - `precioMax` = 100.0
  - `pageable` = `null`
- **WHEN**:
  - `productoService.getAllProductosEnOfertaActivos("nombre", 1L, 10.0, 100.0, null)`
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> productoService.getAllProductosEnOfertaActivos("nombre", 1L, 10.0, 100.0, null))`
  - `verifyNoInteractions(vistaProductoRepository)`

### Escenario 8: Error - Fallo en persistencia
- **GIVEN**:
  - `search` = "nombre"
  - `idCategoria` = 1L
  - `precioMin` = 10.0
  - `precioMax` = 100.0
  - `pageable` = `PageRequest.of(0, 10)`
  - `ServiceUtils.getVistaProductosCatalogoSpecifications` returns a non-null `Specification`
  - `vistaProductoRepository.findAllEnOfertaVigenteYActivo(spec, pageable)` throws `RuntimeException`
- **WHEN**:
  - `productoService.getAllProductosEnOfertaActivos("nombre", 1L, 10.0, 100.0, pageable)`
- **THEN**:
  - `assertThrows(RuntimeException.class, () -> productoService.getAllProductosEnOfertaActivos("nombre", 1L, 10.0, 100.0, pageable))`
  - `verify(vistaProductoRepository, times(1)).findAllEnOfertaVigenteYActivo(any(Specification.class), eq(pageable))`
