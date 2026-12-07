---
estado: revisado
---

## DESCRIPCIÓN

Obtiene todas las categorías incluyendo los productos asociados a cada categoría.

## CODIGO

### Interfaz

```java
List<CategoriaDTOIdProductosAsociados> obtenerListadoCategoriasConProductosAsociados();
```

### Implementación

```java
public List<CategoriaDTOIdProductosAsociados> obtenerListadoCategoriasConProductosAsociados() {
    return categoriaRepository.findAllConProductos().stream()
            .map(CategoriaDTOIdProductosAsociados::new)
            .toList();
}
```

## OBJETIVO

Verificar que se obtiene un listado de categorías con productos asociados.

### Context

- ICategoriaRepository:
  - `findAllConProductos()`: Returns `List<Categoria>`.

## ESCENARIOS

### Escenario 1: Obtener listado con productos - Camino feliz
- **GIVEN**:
  - `categoriaRepository.findAllConProductos()` returns a list of 2 categories.
- **WHEN**:
  - `categoriaService.obtenerListadoCategoriasConProductosAsociados()` is invoked.
- **THEN**:
  - `assertNotNull(result)`
  - `assertEquals(2, result.size())`
  - `verify(categoriaRepository, times(1)).findAllConProductos()`

### Escenario 2: Lista vacía
- **GIVEN**:
  - `categoriaRepository.findAllConProductos()` returns an empty list.
- **WHEN**:
  - `categoriaService.obtenerListadoCategoriasConProductosAsociados()` is invoked.
- **THEN**:
  - `assertNotNull(result)`
  - `assertTrue(result.isEmpty())`
  - `verify(categoriaRepository, times(1)).findAllConProductos()`
