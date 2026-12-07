---
estado: pendiente de revisar
---

## DESCRIPCIÓN

Actualiza un producto existente en el catálogo.

## CODIGO

### Interfaz

```java
void updateProducto(Long idProducto, ProductoDTOIdCategoria productoDTOIdCategoria);
```

### Implementación

```java
public void updateProducto(Long idProducto, ProductoDTOIdCategoria productoDTOIdCategoria) {
    if (!productoRepository.existsById(idProducto)) {
        throw new ProductoNotFoundException("No se puede actualizar el producto. Producto con ID " + idProducto + " no encontrado.");
    }

    Categoria categoria = categoriaRepository.findById(productoDTOIdCategoria.getIdCategoria()).orElseThrow(
            () -> new CategoriaNotFoundException("Categoría no encontrada con ID: " + productoDTOIdCategoria.getIdCategoria())
    );

    Producto productoNuevo = new Producto(productoDTOIdCategoria);
    productoNuevo.setId(idProducto);
    productoNuevo.setCategoria(categoria);

    productoRepository.save(productoNuevo);
}
```

## OBJETIVO

Verificar que al proporcionar un producto y información nueva este se actualiza exitosamente.

## ESCENARIOS

### Escenario 1: Éxito - Actualización exitosa
- **GIVEN**:
  - `idProducto` = 1L
  - `productoDTOIdCategoria` = `new ProductoDTOIdCategoria(10L)`
  - `productoRepository.existsById(1L)` returns `true`
  - `categoriaRepository.findById(10L)` returns `Optional.of(new Categoria(10L, "Nombre"))`
- **WHEN**:
  - `productoService.updateProducto(1L, productoDTOIdCategoria)`
- **THEN**:
  - `verify(productoRepository, times(1)).existsById(1L)`
  - `verify(categoriaRepository, times(1)).findById(10L)`
  - `verify(productoRepository, times(1)).save(any(Producto.class))`

### Escenario 2: Error - Producto no encontrado
- **GIVEN**:
  - `idProducto` = 1L
  - `productoDTOIdCategoria` = `new ProductoDTOIdCategoria(10L)`
  - `productoRepository.existsById(1L)` returns `false`
- **WHEN**:
  - `productoService.updateProducto(1L, productoDTOIdCategoria)`
- **THEN**:
  - `assertThrows(ProductoNotFoundException.class, () -> productoService.updateProducto(1L, productoDTOIdCategoria))`
  - `assertEquals("No se puede actualizar el producto. Producto con ID 1 no encontrado.", exception.getMessage())`
  - `verify(productoRepository, times(1)).existsById(1L)`
  - `verifyNoInteractions(categoriaRepository)`
  - `verify(productoRepository, never()).save(any(Producto.class))`

### Escenario 3: Error - Categoría no encontrada
- **GIVEN**:
  - `idProducto` = 1L
  - `productoDTOIdCategoria` = `new ProductoDTOIdCategoria(99L)`
  - `productoRepository.existsById(1L)` returns `true`
  - `categoriaRepository.findById(99L)` returns `Optional.empty()`
- **WHEN**:
  - `productoService.updateProducto(1L, productoDTOIdCategoria)`
- **THEN**:
  - `assertThrows(CategoriaNotFoundException.class, () -> productoService.updateProducto(1L, productoDTOIdCategoria))`
  - `assertEquals("Categoría no encontrada con ID: 99", exception.getMessage())`
  - `verify(productoRepository, times(1)).existsById(1L)`
  - `verify(categoriaRepository, times(1)).findById(99L)`
  - `verify(productoRepository, never()).save(any(Producto.class))`

### Escenario 4: Error - Parámetro idProducto nulo
- **GIVEN**:
  - `idProducto` = `null`
  - `productoDTOIdCategoria` = `new ProductoDTOIdCategoria(10L)`
- **WHEN**:
  - `productoService.updateProducto(null, productoDTOIdCategoria)`
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> productoService.updateProducto(null, productoDTOIdCategoria))`
  - `verify(productoRepository, times(1)).existsById(null)`
  - `verifyNoInteractions(categoriaRepository)`
  - `verify(productoRepository, never()).save(any(Producto.class))`

### Escenario 5: Error - Parámetro productoDTOIdCategoria nulo
- **GIVEN**:
  - `idProducto` = 1L
  - `productoDTOIdCategoria` = `null`
- **WHEN**:
  - `productoService.updateProducto(1L, null)`
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> productoService.updateProducto(1L, null))`
  - `verify(productoRepository, times(1)).existsById(1L)`
  - `verifyNoInteractions(categoriaRepository)`
  - `verify(productoRepository, never()).save(any(Producto.class))`

### Escenario 6: Error - Fallo en persistencia
- **GIVEN**:
  - `idProducto` = 1L
  - `productoDTOIdCategoria` = `new ProductoDTOIdCategoria(10L)`
  - `productoRepository.existsById(1L)` returns `true`
  - `categoriaRepository.findById(10L)` returns `Optional.of(new Categoria(10L, "Nombre"))`
  - `productoRepository.save(any(Producto.class))` throws `RuntimeException`
- **WHEN**:
  - `productoService.updateProducto(1L, productoDTOIdCategoria)`
- **THEN**:
  - `assertThrows(RuntimeException.class, () -> productoService.updateProducto(1L, productoDTOIdCategoria))`
  - `verify(productoRepository, times(1)).existsById(1L)`
  - `verify(categoriaRepository, times(1)).findById(10L)`
  - `verify(productoRepository, times(1)).save(any(Producto.class))`
