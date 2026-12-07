---
estado: revisado
---

## DESCRIPCIÓN

Crea una nueva categoría en el sistema a partir de un objeto CategoriaDTORequest.

## CODIGO

### Interfaz

```java
void crearCategoria(CategoriaDTORequest categoriaDTORequest);
```

### Implementación

```java
public void crearCategoria(CategoriaDTORequest categoriaDTORequest) {
    Categoria categoriaPadre = null;

    if (categoriaDTORequest.idCategoriaPadre() != null && categoriaDTORequest.idCategoriaPadre() != 0L) {
        categoriaPadre = categoriaRepository.findById(categoriaDTORequest.idCategoriaPadre())
                .orElseThrow(() -> new CategoriaNotFoundException("La categoría padre con ID " + categoriaDTORequest.idCategoriaPadre() + " no existe."));
    }

    categoriaRepository.save(new Categoria(null, categoriaDTORequest.nombre(), categoriaPadre, null));
}
```

## OBJETIVO

Verificar que al proporcionar un CategoriaDTORequest

### Context

- ICategoriaRepository:
  - `findById(Long id)`: Returns `Optional<Categoria>`.
  - `save(Categoria entity)`: Saves the entity.

## ESCENARIOS

### Escenario 1: Crear categoría exitosamente - Camino feliz
- **GIVEN**:
  - `categoriaDTORequest` = {nombre: "Nueva Cat", idCategoriaPadre: 2L}
  - `categoriaRepository.findById(2L)` returns `Optional.of(new Categoria(2L, "Padre Nom", null, null))`
- **WHEN**:
  - `categoriaService.crearCategoria(categoriaDTORequest)` is invoked.
- **THEN**:
  - `verify(categoriaRepository, times(1)).findById(2L)`
  - `verify(categoriaRepository, times(1)).save(any(Categoria.class))`

### Escenario 2: Parámetro idCategoriaPadre es nulo
- **GIVEN**:
  - `categoriaDTORequest` = {nombre: "Nueva Cat", idCategoriaPadre: null}
- **WHEN**:
  - `categoriaService.crearCategoria(categoriaDTORequest)` is invoked.
- **THEN**:
  - `verify(categoriaRepository, times(1)).save(any(Categoria.class))`
  - `verifyNoInteractions(categoriaRepository)`

### Escenario 3: Parámetro categoriaDTORequest es nulo
- **GIVEN**:
  - `categoriaDTORequest` = null
- **WHEN**:
  - `categoriaService.crearCategoria(null)` is invoked.
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> categoriaService.crearCategoria(null))`

### Escenario 4: Categoría padre no existe
- **GIVEN**:
  - `categoriaDTORequest` = {nombre: "Nueva Cat", idCategoriaPadre: 2L}
  - `categoriaRepository.findById(2L)` returns `Optional.empty()`
- **WHEN**:
  - `categoriaService.crearCategoria(categoriaDTORequest)` is invoked.
- **THEN**:
  - `assertThrows(CategoriaNotFoundException.class, () -> categoriaService.crearCategoria(categoriaDTORequest))`
  - `assertEquals("La categoría padre con ID 2 no existe.", exception.getMessage())`
  - `verify(categoriaRepository, times(1)).findById(2L)`
  - `verify(categoriaRepository, never()).save(any(Categoria.class))`

### Escenario 5: Fallo en persistencia al guardar
- **GIVEN**:
  - `categoriaDTORequest` = {nombre: "Nueva Cat", idCategoriaPadre: 2L}
  - `categoriaRepository.findById(2L)` returns `Optional.of(new Categoria(2L, "Padre Nom", null, null))`
  - `categoriaRepository.save(any(Categoria.class))` throws `RuntimeException`
- **WHEN**:
  - `categoriaService.crearCategoria(categoriaDTORequest)` is invoked.
- **THEN**:
  - `assertThrows(RuntimeException.class, () -> categoriaService.crearCategoria(categoriaDTORequest))`
  - `verify(categoriaRepository, times(1)).findById(2L)`
  - `verify(categoriaRepository, times(1)).save(any(Categoria.class))`
