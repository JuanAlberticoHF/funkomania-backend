---
estado: revisado
---

## DESCRIPCIÓN

Actualiza una categoría existente en el sistema a partir de su ID y un objeto CategoriaDTORequest.

## CODIGO

### Interfaz

```java
void actualizarCategoria(Long idCategoria, CategoriaDTORequest categoriaDTORequest);
```

### Implementación

```java
public void actualizarCategoria(Long idCategoria, CategoriaDTORequest categoriaDTORequest) {
    Categoria categoria = categoriaRepository.findById(idCategoria)
            .orElseThrow(() -> new CategoriaNotFoundException("La categoría con ID " + idCategoria + " no existe."));

    Categoria categoriaPadre = null;

    if (categoriaDTORequest.idCategoriaPadre() != null && categoriaDTORequest.idCategoriaPadre() != 0L) {
        categoriaPadre = categoriaRepository.findById(categoriaDTORequest.idCategoriaPadre())
                .orElseThrow(() -> new CategoriaNotFoundException("La categoría padre con ID " + categoriaDTORequest.idCategoriaPadre() + " no existe."));
    }

    categoria.setNombre(categoriaDTORequest.nombre());
    categoria.setCategoriaPadre(categoriaPadre);

    categoriaRepository.save(categoria);
}
```

## OBJETIVO

Verificar que se actualiza una categoría con datos nuevos.

### Context

- ICategoriaRepository:
  - `findById(Long id)`: Returns `Optional<Categoria>`.
  - `save(Categoria entity)`: Saves the entity.

## ESCENARIOS

### Escenario 1: Actualizar categoría exitosamente - Camino feliz
- **GIVEN**:
  - `idCategoria` = 1L
  - `categoriaDTORequest` = {nombre: "Nueva Nom", idCategoriaPadre: 2L}
  - `categoriaRepository.findById(1L)` returns `Optional.of(new Categoria(1L, "Old Nom", null, null))`
  - `categoriaRepository.findById(2L)` returns `Optional.of(new Categoria(2L, "Padre Nom", null, null))`
- **WHEN**:
  - `categoriaService.actualizarCategoria(1L, categoriaDTORequest)` is invoked.
- **THEN**:
  - `verify(categoriaRepository, times(1)).findById(1L)`
  - `verify(categoriaRepository, times(1)).findById(2L)`
  - `verify(categoriaRepository, times(1)).save(any(Categoria.class))`

### Escenario 2: Parámetro idCategoria es nulo
- **GIVEN**:
  - `idCategoria` = null
  - `categoriaDTORequest` = {nombre: "Nueva Nom", idCategoriaPadre: 2L}
  - `categoriaRepository.findById(null)` returns `Optional.empty()`
- **WHEN**:
  - `categoriaService.actualizarCategoria(null, categoriaDTORequest)` is invoked.
- **THEN**:
  - `assertThrows(CategoriaNotFoundException.class, () -> categoriaService.actualizarCategoria(null, categoriaDTORequest))`
  - `assertEquals("La categoría con ID null no existe.", exception.getMessage())`
  - `verify(categoriaRepository, times(1)).findById(null)`
  - `verify(categoriaRepository, never()).findById(2L)`
  - `verify(categoriaRepository, never()).save(any(Categoria.class))`

### Escenario 3: Parámetro categoriaDTORequest es nulo
- **GIVEN**:
  - `idCategoria` = 1L
  - `categoriaDTORequest` = null
- **WHEN**:
  - `categoriaService.actualizarCategoria(1L, null)` is invoked.
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> categoriaService.actualizarCategoria(1L, null))`

### Escenario 4: Categoría con ID no existe
- **GIVEN**:
  - `idCategoria` = 1L
  - `categoriaDTORequest` = {nombre: "Nueva Nom", idCategoriaPadre: 2L}
  - `categoriaRepository.findById(1L)` returns `Optional.empty()`
- **WHEN**:
  - `categoriaService.actualizarCategoria(1L, categoriaDTORequest)` is invoked.
- **THEN**:
  - `assertThrows(CategoriaNotFoundException.class, () -> categoriaService.actualizarCategoria(1L, categoriaDTORequest))`
  - `assertEquals("La categoría con ID 1 no existe.", exception.getMessage())`
  - `verify(categoriaRepository, times(1)).findById(1L)`
  - `verify(categoriaRepository, never()).findById(2L)`
  - `verify(categoriaRepository, never()).save(any(Categoria.class))`

### Escenario 5: Categoría padre no existe
- **GIVEN**:
  - `idCategoria` = 1L
  - `categoriaDTORequest` = {nombre: "Nueva Nom", idCategoriaPadre: 2L}
  - `categoriaRepository.findById(1L)` returns `Optional.of(new Categoria(1L, "Old Nom", null, null))`
  - `categoriaRepository.findById(2L)` returns `Optional.empty()`
- **WHEN**:
  - `categoriaService.actualizarCategoria(1L, categoriaDTORequest)` is invoked.
- **THEN**:
  - `assertThrows(CategoriaNotFoundException.class, () -> categoriaService.actualizarCategoria(1L, categoriaDTORequest))`
  - `assertEquals("La categoría padre con ID 2 no existe.", exception.getMessage())`
  - `verify(categoriaRepository, times(1)).findById(1L)`
  - `verify(categoriaRepository, times(1)).findById(2L)`
  - `verify(categoriaRepository, never()).save(any(Categoria.class))`

### Escenario 6: Fallo en persistencia al guardar
- **GIVEN**:
  - `idCategoria` = 1L
  - `categoriaDTORequest` = {nombre: "Nueva Nom", idCategoriaPadre: 2L}
  - `categoriaRepository.findById(1L)` returns `Optional.of(new Categoria(1L, "Old Nom", null, null))`
  - `categoriaRepository.findById(2L)` returns `Optional.of(new Categoria(2L, "Padre Nom", null, null))`
  - `categoriaRepository.save(any(Categoria.class))` throws `RuntimeException`
- **WHEN**:
  - `categoriaService.actualizarCategoria(1L, categoriaDTORequest)` is invoked.
- **THEN**:
  - `assertThrows(RuntimeException.class, () -> categoriaService.actualizarCategoria(1L, categoriaDTORequest))`
  - `verify(categoriaRepository, times(1)).findById(1L)`
  - `verify(categoriaRepository, times(1)).findById(2L)`
  - `verify(categoriaRepository, times(1)).save(any(Categoria.class))`
