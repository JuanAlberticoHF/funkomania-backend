---
estado: pendiente de revisar
---

## DESCRIPCIÓN

Obtiene un producto por su ID.

## CODIGO

### Interfaz

```java
VistaProductosCatalogoDTOId getProductoById(Long id);
```

### Implementación

```java
public VistaProductosCatalogoDTOId getProductoById(Long id) {
    log.info("Obteniendo producto con ID: {}.", id);
    return vistaProductoRepository.findById(id)
            .map(VistaProductosCatalogoDTOId::new)
            .orElseThrow(() -> new ProductoNotFoundException("Producto solicitado no encontrado con ID: " + id));
}
```

## OBJETIVO

Verificar que se obtiene la información de un producto base a su identificador.

## ESCENARIOS

### Escenario 1: Éxito - Producto encontrado
- **GIVEN**:
  - `id` = 1L
  - `vistaProductoRepository.findById(1L)` returns `Optional.of(new VistaProductosCatalogo(1L, ...))`
- **WHEN**:
  - `productoService.getProductoById(1L)`
- **THEN**:
  - `verify(vistaProductoRepository, times(1)).findById(1L)`
  - `assertNotNull(result)`

### Escenario 2: Error - Producto no encontrado
- **GIVEN**:
  - `id` = 1L
  - `vistaProductoRepository.findById(1L)` returns `Optional.empty()`
- **WHEN**:
  - `productoService.getProductoById(1L)`
- **THEN**:
  - `assertThrows(ProductoNotFoundException.class, () -> productoService.getProductoById(1L))`
  - `assertEquals("Producto solicitado no encontrado con ID: 1", exception.getMessage())`
  - `verify(vistaProductoRepository, times(1)).findById(1L)`

### Escenario 3: Error - Parámetro id nulo
- **GIVEN**:
  - `id` = `null`
- **WHEN**:
  - `productoService.getProductoById(null)`
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> productoService.getProductoById(null))`
  - `verify(vistaProductoRepository, times(1)).findById(null)`
