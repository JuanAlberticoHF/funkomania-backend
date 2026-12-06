---
estado: revisado
---

## DESCRIPCIÓN

Obtiene una lista de todas las categorías disponibles en el sistema.

## CODIGO

### Interfaz

```java
List<Categoria> getAllCategorias();
```

### Implementación

```java
public List<Categoria> getAllCategorias() {
    return categoriaRepository.findAll();
}
```

## OBJETIVO

Verificar que se obtiene todas las categorías existentes.

### Context

- ICategoriaRepository:
  - `findAll()`: Returns `List<Categoria>`.

## ESCENARIOS

### Escenario 1: Obtener todas las categorías - Camino feliz
- **GIVEN**:
  - `categoriaRepository.findAll()` returns a list of 3 categories.
- **WHEN**:
  - `categoriaService.getAllCategorias()` is invoked.
- **THEN**:
  - `assertNotNull(result)`
  - `assertEquals(3, result.size())`
  - `verify(categoriaRepository, times(1)).findAll()`

### Escenario 2: Lista vacía
- **GIVEN**:
  - `categoriaRepository.findAll()` returns an empty list.
- **WHEN**:
  - `categoriaService.getAllCategorias()` is invoked.
- **THEN**:
  - `assertNotNull(result)`
  - `assertTrue(result.isEmpty())`
  - `verify(categoriaRepository, times(1)).findAll()`
