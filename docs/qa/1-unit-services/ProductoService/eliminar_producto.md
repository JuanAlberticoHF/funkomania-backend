---
estado: pendiente de revisar
---

## DESCRIPCIÓN

Elimina un producto del catálogo por su ID.

## CODIGO

### Interfaz

```java
void deleteProducto(Long idProducto);
```

### Implementación

```java
public void deleteProducto(Long idProducto) {
    log.info("Eliminando producto con ID: {}.", idProducto);
    // Verificar si el producto existe
    if (!productoRepository.existsById(idProducto)) {
        throw new ProductoNotFoundException("No se puede actualizar el producto. Producto con ID " + idProducto + " no encontrado.");
    }

    // Eliminar el producto de la base de datos
    productoRepository.eliminarLogicamenteProductoByIdProducto(idProducto);

    // Verificar que el producto se ha eliminado correctamente
    if (productoRepository.existsByIdAndActivoTrue(idProducto))
        throw new ProductoNoEliminadoException("El producto con ID " + idProducto + " no pudo ser eliminado.");
}
```

### Contexto

- `productoRepository.eliminarLogicamenteProductoByIdProducto`: ejecuta una consulta que deshabilita el producto en la base de datos.

## OBJETIVO

Verificar que un producto en especifico se elimina lógicamente exitosamente.

## ESCENARIOS

### Escenario 1: Éxito - Eliminado exitoso
- **GIVEN**:
  - `idProducto` = 1L
  - `productoRepository.existsById(1L)` returns `true`
  - `productoRepository.eliminarLogicamenteProductoByIdProducto(1L)`
  - `productoRepository.existsByIdAndActivoTrue(1L)` returns `false`
- **WHEN**:
  - `productoService.deleteProducto(1L)`
- **THEN**:
  - `verify(productoRepository, times(1)).existsById(1L)`
  - `verify(productoRepository, times(1)).eliminarLogicamenteProductoByIdProducto(1L)`
  - `verify(productoRepository, times(1)).existsByIdAndActivoTrue(1L)`

### Escenario 2: Error - Producto no encontrado
- **GIVEN**:
  - `idProducto` = 1L
  - `productoRepository.existsById(1L)` returns `false`
- **WHEN**:
  - `productoService.deleteProducto(1L)`
- **THEN**:
  - `assertThrows(ProductoNotFoundException.class, () -> productoService.deleteProducto(1L))`
  - `assertEquals("No se puede actualizar el producto. Producto con ID 1 no encontrado.", exception.getMessage())`
  - `verify(productoRepository, times(1)).existsById(1L)`
  - `verify(productoRepository, never()).eliminarLogicamenteProductoByIdProducto(any())`

### Escenario 3: Error - Producto no eliminado
- **GIVEN**:
  - `idProducto` = 1L
  - `productoRepository.existsById(1L)` returns `true`
  - `productoRepository.eliminarLogicamenteProductoByIdProducto(1L)`
  - `productoRepository.existsByIdAndActivoTrue(1L)` returns `true`
- **WHEN**:
  - `productoService.deleteProducto(1L)`
- **THEN**:
  - `assertThrows(ProductoNoEliminadoException.class, () -> productoService.deleteProducto(1L))`
  - `assertEquals("El producto con ID 1 no pudo ser eliminado.", exception.getMessage())`
  - `verify(productoRepository, times(1)).existsById(1L)`
  - `verify(productoRepository, times(1)).eliminarLogicamenteProductoByIdProducto(1L)`
  - `verify(productoRepository, times(1)).existsByIdAndActivoTrue(1L)`

### Escenario 4: Error - Parámetro nulo
- **GIVEN**:
  - `idProducto` = `null`
- **WHEN**:
  - `productoService.deleteProducto(null)`
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> productoService.deleteProducto(null))`
  - `verify(productoRepository, times(1)).existsById(null)`

### Escenario 5: Error - Fallo en persistencia
- **GIVEN**:
  - `idProducto` = 1L
  - `productoRepository.existsById(1L)` returns `true`
  - `productoRepository.eliminarLogicamenteProductoByIdProducto(1L)` throws `RuntimeException`
- **WHEN**:
  - `productoService.deleteProducto(1L)`
- **THEN**:
  - `assertThrows(RuntimeException.class, () -> productoService.deleteProducto(1L))`
  - `verify(productoRepository, times(1)).existsById(1L)`
  - `verify(productoRepository, times(1)).eliminarLogicamenteProductoByIdProducto(1L)`
  - `verify(productoRepository, never()).existsByIdAndActivoTrue(any())`
