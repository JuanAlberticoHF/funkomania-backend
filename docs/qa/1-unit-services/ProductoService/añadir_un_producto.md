---
estado: pendiente de revisar
---

## DESCRIPCIÓN

Agrega un nuevo producto al catálogo.

## CODIGO

### Interfaz

```java
void addProducto(ProductoDTOIdCategoria productoDTOIdCategoria);
```

### Implementación

```java
public void addProducto(ProductoDTOIdCategoria productoDTOIdCategoria) {
    Categoria categoria = categoriaRepository.findById(productoDTOIdCategoria.getIdCategoria()).orElseThrow(
            () -> new CategoriaNotFoundException("Categoría no encontrada con ID: " + productoDTOIdCategoria.getIdCategoria())
    );

    // Crear una nueva entidad Producto a partir del DTO
    Producto productoNuevo = new Producto(productoDTOIdCategoria);
    productoNuevo.setCategoria(categoria);
    
    // Guardar el nuevo producto en la base de datos
    productoRepository.save(productoNuevo);
}
```

## OBJETIVO

Verificar que al añadir un producto con su información este se añade exitosamente.

## ESCENARIOS

### Escenario 1: Éxito - Añadido exitoso
- **GIVEN**:
  - `productoDTOIdCategoria` = `new ProductoDTOIdCategoria(10L)`
  - `categoriaRepository.findById(10L)` returns `Optional.of(new Categoria(10L, "Nombre"))`
- **WHEN**:
  - `productoService.addProducto(productoDTOIdCategoria)`
- **THEN**:
  - `verify(categoriaRepository, times(1)).findById(10L)`
  - `verify(productoRepository, times(1)).save(any(Producto.class))`

### Escenario 2: Error - Categoría no encontrada
- **GIVEN**:
  - `productoDTOIdCategoria` = `new ProductoDTOIdCategoria(99L)`
  - `categoriaRepository.findById(99L)` returns `Optional.empty()`
- **WHEN**:
  - `productoService.addProducto(productoDTOIdCategoria)`
- **THEN**:
  - `assertThrows(CategoriaNotFoundException.class, () -> productoService.addProducto(productoDTOIdCategoria))`
  - `assertEquals("Categoría no encontrada con ID: 99", exception.getMessage())`
  - `verify(productoRepository, never()).save(any(Producto.class))`

### Escenario 3: Error - Parámetro nulo
- **GIVEN**:
  - `productoDTOIdCategoria` = `null`
- **WHEN**:
  - `productoService.addProducto(null)`
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> productoService.addProducto(null))`
  - `verifyNoInteractions(categoriaRepository)`
  - `verify(productoRepository, never()).save(any(Producto.class))`

### Escenario 4: Error - Fallo en persistencia
- **GIVEN**:
  - `productoDTOIdCategoria` = `new ProductoDTOIdCategoria(10L)`
  - `categoriaRepository.findById(10L)` returns `Optional.of(new Categoria(10L, "Nombre"))`
  - `productoRepository.save(any(Producto.class))` throws `RuntimeException`
- **WHEN**:
  - `productoService.addProducto(productoDTOIdCategoria)`
- **THEN**:
  - `assertThrows(RuntimeException.class, () -> productoService.addProducto(productoDTOIdCategoria))`
  - `verify(categoriaRepository, times(1)).findById(10L)`
  - `verify(productoRepository, times(1)).save(any(Producto.class))`
