---
estado: pendiente de revisar
---
# Activar una dirección
 
## DESCRIPCIÓN
Activa una dirección específica para el usuario autenticado, desactivando las demás.
 
## CODIGO
### Interfaz
```java
void activarDireccion(Long idDireccion);
```
 
### Implementación
```java
public void activarDireccion(Long idDireccion) {
    if (!direccionRepository.existsDireccionById(idDireccion))
        throw new DireccionNotFoundException("No se encontró una dirección con el id: " + idDireccion);

    final String email = SecurityContextHolder.getContext().getAuthentication().getName();

    if (email == null) throw new NullEmailAutenticationException(
            "El email obtenido es nulo por problemas de autenticación, no se puede activar la dirección");

    final Long idUsuario = usuarioRepository.findUsuarioByEmail(email)
            .orElseThrow(() -> new UsuarioNotFoundException(
                    "No se encontró un usuario con el email del usuario autenticado: " + email)).getIdUsuario();

    direccionRepository.activarDireccion(idDireccion, idUsuario);
}
```
 
### Contexto
- —
 
## OBJETIVO
Verificar que se la dirección es valida, se obtiene el usuario y se activa la dirección.
 
### Escenario 1: Éxito - Se activa la dirección correctamente
- **GIVEN**:
  - `idDireccion` = 1L
  - `direccionRepository.existsDireccionById(1L)` returns `true`
  - `SecurityContextHolder` context returns authentication with name "user@example.com"
  - `usuarioRepository.findUsuarioByEmail("user@example.com")` returns `Optional.of(new Usuario(10L, "user@example.com"))`
- **WHEN**:
  - Se invoca `direccionService.activarDireccion(1L)`.
- **THEN**:
  - `verify(direccionRepository, times(1)).existsDireccionById(1L)`
  - `verify(usuarioRepository, times(1)).findUsuarioByEmail("user@example.com")`
  - `verify(direccionRepository, times(1)).activarDireccion(1L, 10L)`

### Escenario 2: Fallo - No existe la dirección
- **GIVEN**:
  - `idDireccion` = 1L
  - `direccionRepository.existsDireccionById(1L)` returns `false`
- **WHEN**:
  - Se invoca `direccionService.activarDireccion(1L)`.
- **THEN**:
  - `assertThrows(DireccionNotFoundException.class, () -> direccionService.activarDireccion(1L))`
  - `assertEquals("No se encontró una dirección con el id: 1", exception.getMessage())`
  - `verify(direccionRepository, times(1)).existsDireccionById(1L)`
  - `verifyNoInteractions(usuarioRepository)`
  - `verify(direccionRepository, never()).activarDireccion(any(), any())`

### Escenario 3: Fallo - Autenticación nula
- **GIVEN**:
  - `idDireccion` = 1L
  - `direccionRepository.existsDireccionById(1L)` returns `true`
  - `SecurityContextHolder.getContext().getAuthentication()` returns `null`
- **WHEN**:
  - Se invoca `direccionService.activarDireccion(1L)`.
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> direccionService.activarDireccion(1L))`
  - `verify(direccionRepository, times(1)).existsDireccionById(1L)`
  - `verifyNoInteractions(usuarioRepository)`
  - `verify(direccionRepository, never()).activarDireccion(any(), any())`

### Escenario 4: Fallo - Email nulo
- **GIVEN**:
  - `idDireccion` = 1L
  - `direccionRepository.existsDireccionById(1L)` returns `true`
  - `SecurityContextHolder.getContext().getAuthentication().getName()` returns `null`
- **WHEN**:
  - Se invoca `direccionService.activarDireccion(1L)`.
- **THEN**:
  - `assertThrows(NullEmailAutenticationException.class, () -> direccionService.activarDireccion(1L))`
  - `assertEquals("El email obtenido es nulo por problemas de autenticación, no se puede activar la dirección", exception.getMessage())`
  - `verify(direccionRepository, times(1)).existsDireccionById(1L)`
  - `verifyNoInteractions(usuarioRepository)`
  - `verify(direccionRepository, never()).activarDireccion(any(), any())`

### Escenario 5: Fallo - Usuario no encontrado
- **GIVEN**:
  - `idDireccion` = 1L
  - `direccionRepository.existsDireccionById(1L)` returns `true`
  - `SecurityContextHolder` context returns authentication with name "unknown@example.com"
  - `usuarioRepository.findUsuarioByEmail("unknown@example.com")` returns `Optional.empty()`
- **WHEN**:
  - Se invoca `direccionService.activarDireccion(1L)`.
- **THEN**:
  - `assertThrows(UsuarioNotFoundException.class, () -> direccionService.activarDireccion(1L))`
  - `assertEquals("No se encontró un usuario con el email del usuario autenticado: unknown@example.com", exception.getMessage())`
  - `verify(direccionRepository, times(1)).existsDireccionById(1L)`
  - `verify(usuarioRepository, times(1)).findUsuarioByEmail("unknown@example.com")`
  - `verify(direccionRepository, never()).activarDireccion(any(), any())`

### Escenario 6: Fallo - Id de dirección nulo
- **GIVEN**:
  - `idDireccion` = null
  - `direccionRepository.existsDireccionById(null)` returns `false`
- **WHEN**:
  - Se invoca `direccionService.activarDireccion(null)`.
- **THEN**:
  - `assertThrows(DireccionNotFoundException.class, () -> direccionService.activarDireccion(null))`
  - `assertEquals("No se encontró una dirección con el id: null", exception.getMessage())`
  - `verify(direccionRepository, times(1)).existsDireccionById(null)`
  - `verifyNoInteractions(usuarioRepository)`
  - `verify(direccionRepository, never()).activarDireccion(any(), any())`

### Escenario 7: Fallo de persistencia
- **GIVEN**:
  - `idDireccion` = 1L
  - `direccionRepository.existsDireccionById(1L)` returns `true`
  - `SecurityContextHolder` context returns authentication with name "user@example.com"
  - `usuarioRepository.findUsuarioByEmail("user@example.com")` returns `Optional.of(new Usuario(10L, "user@example.com"))`
  - `direccionRepository.activarDireccion(1L, 10L)` lanza `RuntimeException`
- **WHEN**:
  - Se invoca `direccionService.activarDireccion(1L)`.
- **THEN**:
  - `assertThrows(RuntimeException.class, () -> direccionService.activarDireccion(1L))`
  - `verify(direccionRepository, times(1)).existsDireccionById(1L)`
  - `verify(usuarioRepository, times(1)).findUsuarioByEmail("user@example.com")`
  - `verify(direccionRepository, times(1)).activarDireccion(1L, 10L)`

