---
estado: revisado
---

## DESCRIPCIÓN

Obtiene una categoría por su ID, incluyendo los productos asociados a esa categoría.

## CODIGO

### Interfaz

```java
List<VistaProductosCatalogoDTOId> obtenerProductosAsociadosDeUnaCategoria(Long idCategoria);
```

### Implementación

```java
public List<VistaProductosCatalogoDTOId> obtenerProductosAsociadosDeUnaCategoria(Long idCategoria) {
    return categoriaRepository.findCategoriaByIdConProductosParaAdmin(idCategoria)
            .map(categoria -> categoria.getProductosAsociados().stream()
                    .map(VistaProductosCatalogoDTOId::new)
                    .toList())
            .orElseThrow(() -> new CategoriaNotFoundException("No se encontró la categoría con ID: " + idCategoria));
}
```

## OBJETIVO

Verificar que se obtiene los productos asociados a una categoría.

### Context

- ICategoriaRepository:
  - `findCategoriaByIdConProductosParaAdmin(Long id)`: Returns `Optional<Categoria>`.

## ESCENARIOS

### Escenario 1: Obtener productos asociados - Camino feliz
- **GIVEN**:
  - `idCategoria` = 1L
  - `categoriaRepository.findCategoriaByIdConProductosParaAdmin(1L)` returns `Optional.of(new Categoria(1L, "Nom", null, null))` where `categoria.getProductosAsociados()` returns a list of 2 products.
- **WHEN**:
  - `categoriaService.obtenerProductosAsociadosDeUnaCategoria(1L)` is invoked.
- **THEN**:
  - `assertNotNull(result)`
  - `assertEquals(2, result.size())`
  - `verify(categoriaRepository, times(1)).findCategoriaByIdConProductosParaAdmin(1L)`

### Escenario 2: Categoría no existe
- **GIVEN**:
  - `idCategoria` = 1L
  - `categoriaRepository.findCategoriaByIdConProductosParaAdmin(1L)` returns `Optional.empty()`
- **WHEN**:
  - `categoriaService.obtenerProductosAsociadosDeUnaCategoria(1L)` is invoked.
- **THEN**:
  - `assertThrows(CategoriaNotFoundException.class, () -> categoriaService.obtenerProductosAsociadosDeUnaCategoria(1L))`
  - `assertEquals("No se encontró la categoría con ID: 1", exception.getMessage())`
  - `verify(categoriaRepository, times(1)).findCategoriaByIdConProductosParaAdmin(1L)`

### Escenario 3: idCategoria es nulo
- **GIVEN**:
  - `idCategoria` = null
  - `categoriaRepository.findCategoriaByIdConProductosParaAdmin(null)` returns `Optional.empty()`
- **WHEN**:
  - `categoriaService.obtenerProductosAsociadosDeUnaCategoria(null)` is invoked.
- **THEN**:
  - `assertThrows(CategoriaNotFoundException.class, () -> categoriaService.obtenerProductosAsociadosDeUnaCategoria(null))`
  - `assertEquals("No se encontró la categoría con ID: null", exception.getMessage())`
  - `verify(categoriaRepository, times(1)).findCategoriaByIdConProductosParaAdmin(null)`
