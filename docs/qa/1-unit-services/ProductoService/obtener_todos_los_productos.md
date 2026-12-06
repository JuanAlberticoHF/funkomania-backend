---
estado: pendiente de revisar
---

## DESCRIPCIÓN

Obtiene una lista de productos.

## CODIGO

### Interfaz

```java
List<VistaProductosCatalogoDTOId> getAllProductos(String search);
```

### Implementación

```java
public List<VistaProductosCatalogoDTOId> getAllProductos(String search) {
    log.info("Obteniendo listado de productos.");
    Specification<VistaProductosCatalogo> spec = ServiceUtils.getVistaProductosCatalogoSpecifications
            (search, null, null, null, null);

    // Ejecutar la consulta con la especificación y mapear los resultados a DTO
    if (spec != null) {
        return vistaProductoRepository.findAll(spec).stream()
                .map(VistaProductosCatalogoDTOId::new).toList();
    } else {
        return vistaProductoRepository.findAll().stream()
                .map(VistaProductosCatalogoDTOId::new).toList();
    }
}
```

### Contexto

- `ServiceUtils.getVistaProductosCatalogoSpecifications`: Metodo auxiliar que permite construir la especificación para aplicar búsquedas con filtros. El repositorio implementa JpaSpecificationExecutor para poder utilizar especificaciones.

## OBJETIVO

Verificar que al obtener todos los productos aplicando únicamente una búsqueda, se obtiene el listado exitosamente.

## ESCENARIOS

### Escenario 1: Éxito - Con filtros aplicados
- **GIVEN**:
  - `search` = "nombre"
  - `ServiceUtils.getVistaProductosCatalogoSpecifications` returns a non-null `Specification`
  - `vistaProductoRepository.findAll(spec)` returns a `List` of products
- **WHEN**:
  - `productoService.getAllProductos("nombre")`
- **THEN**:
  - `verify(vistaProductoRepository, times(1)).findAll(any(Specification.class))`
  - `assertNotNull(result)`

### Escenario 2: Éxito - Sin filtros (spec nulo)
- **GIVEN**:
  - `search` = "nombre"
  - `ServiceUtils.getVistaProductosCatalogoSpecifications` returns `null`
  - `vistaProductoRepository.findAll()` returns a `List` of products
- **WHEN**:
  - `productoService.getAllProductos("nombre")`
- **THEN**:
  - `verify(vistaProductoRepository, times(1)).findAll()`
  - `assertNotNull(result)`

### Escenario 3: Error - Parámetro search nulo
- **GIVEN**:
  - `search` = `null`
- **WHEN**:
  - `productoService.getAllProductos(null)`
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> productoService.getAllProductos(null))`
  - `verifyNoInteractions(vistaProductoRepository)`

### Escenario 4: Error - Fallo en persistencia
- **GIVEN**:
  - `search` = "nombre"
  - `ServiceUtils.getVistaProductosCatalogoSpecifications` returns a non-null `Specification`
  - `vistaProductoRepository.findAll(spec)` throws `RuntimeException`
- **WHEN**:
  - `productoService.getAllProductos("nombre")`
- **THEN**:
  - `assertThrows(RuntimeException.class, () -> productoService.getAllProductos("nombre"))`
  - `verify(vistaProductoRepository, times(1)).findAll(any(Specification.class))`
