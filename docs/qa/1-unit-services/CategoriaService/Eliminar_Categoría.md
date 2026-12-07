---
estado: revisado
---

## DESCRIPCIÓN

Elimina una categoría del sistema por su ID.

## CODIGO

### Interfaz

```java
void eliminarCategoria(Long idCategoria);
```

### Implementación

```java
public void eliminarCategoria(Long idCategoria) {
    Categoria categoria = categoriaRepository.findById(idCategoria)
            .orElseThrow(() -> new CategoriaNotFoundException("La categoría con ID " + idCategoria + " no existe."));

    if (categoriaRepository.tieneProductosAsociados(idCategoria)) {
        throw new CategoriaConProductosException("No se puede eliminar la categoría con ID " + idCategoria + " porque tiene productos asociados.");
    }

    categoriaRepository.delete(categoria);
}
```

## OBJETIVO

Verificar que al proporcionar el identificador de una categoría sin productos asociados, esta se elimina.

### Context

- ICategoriaRepository:
  - `findById(Long id)`: Returns `Optional<Categoria>`.
  - `tieneProductosAsociados(Long id)`: Returns `boolean`.
  - `delete(Categoria entity)`: Deletes the entity.

## ESCENARIOS

### Escenario 1: Eliminar categoría exitosamente - Camino feliz
- **GIVEN**:
  - `idCategoria` = 1L
  - `categoriaRepository.findById(1L)` returns `Optional.of(new Categoria(1L, "Nom", null, null))`
  - `categoriaRepository.tieneProductosAsociados(1L)` returns `false`
- **WHEN**:
  - `categoriaService.eliminarCategoria(1L)` is invoked.
- **THEN**:
  - `verify(categoriaRepository, times(1)).findById(1L)`
  - `verify(categoriaRepository, times(1)).tieneProductosAsociados(1L)`
  - `verify(categoriaRepository, times(1)).delete(any(Categoria.class))`

### Escenario 2: Categoría no existe
- **GIVEN**:
  - `idCategoria` = 1L
  - `categoriaRepository.findById(1L)` returns `Optional.empty()`
- **WHEN**:
  - `categoriaService.eliminarCategoria(1L)` is invoked.
- **THEN**:
  - `assertThrows(CategoriaNotFoundException.class, () -> categoriaService.eliminarCategoria(1L))`
  - `assertEquals("La categoría con ID 1 no existe.", exception.getMessage())`
  - `verify(categoriaRepository, times(1)).findById(1L)`
  - `verify(categoriaRepository, never()).tieneProductosAsociados(anyLong())`
  - `verify(categoriaRepository, never()).delete(any(Categoria.class))`

### Escenario 3: Categoría tiene productos asociados
- **GIVEN**:
  - `idCategoria` = 1L
  - `categoriaRepository.findById(1L)` returns `Optional.of(new Categoria(1L, "Nom", null, null))`
  - `categoriaRepository.tieneProductosAsociados(1L)` returns `true`
- **WHEN**:
  - `categoriaService.eliminarCategoria(1L)` is invoked.
- **THEN**:
  - `assertThrows(CategoriaConProductosException.class, () -> categoriaService.eliminarCategoria(1L))`
  - `assertEquals("No se puede eliminar la categoría con ID 1 porque tiene productos asociados.", exception.getMessage())`
  - `verify(categoriaRepository, times(1)).findById(1L)`
  - `verify(categoriaRepository, times(1)).tieneProductosAsociados(1L)`
  - `verify(categoriaRepository, never()).delete(any(Categoria.class))`

### Escenario 4: Fallo en persistencia al eliminar
- **GIVEN**:
  - `idCategoria` = 1L
  - `categoriaRepository.findById(1L)` returns `Optional.of(new Categoria(1L, "Nom", null, null))`
  - `categoriaRepository.tieneProductosAsociados(1L)` returns `false`
  - `categoriaRepository.delete(any(Categoria.class))` throws `RuntimeException`
- **WHEN**:
  - `categoriaService.eliminarCategoria(1L)` is invoked.
- **THEN**:
  - `assertThrows(RuntimeException.class, () -> categoriaService.eliminarCategoria(1L))`
  - `verify(categoriaRepository, times(1)).findById(1L)`
  - `verify(categoriaRepository, times(1)).tieneProductosAsociados(1L)`
  - `verify(categoriaRepository, times(1)).delete(any(Categoria.class))`
