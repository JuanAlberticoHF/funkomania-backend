---
estado: pendiente de revisar
---
# Obtener todas las direcciones
 
## DESCRIPCIÓN
Obtiene todas las direcciones del usuario autenticado.
 
## CODIGO
### Interfaz
```java
List<DireccionDTOId> getDirecciones();
```
 
### Implementación
```java
public List<DireccionDTOId> getDirecciones() {
    final String email = SecurityContextHolder.getContext().getAuthentication().getName();

    if (email == null) throw new NullEmailAutenticationException(
            "El email obtenido es nulo por problemas de autenticación, no se puede obtener las direcciones");

    final Long idUsuario = usuarioRepository.findUsuarioByEmail(email)
            .orElseThrow(() -> new UsuarioNotFoundException(
                    "No se encontró un usuario con el email del usuario autenticado: " + email)).getIdUsuario();

    return direccionRepository.findDireccionsByUsuario_IdUsuario(idUsuario).stream().map(DireccionDTOId::new).toList();
}
```
 
### Contexto
- Configurar para todos los escenarios un mock de SecurityContext y Authentication para añadir el contexto de seguridad al SecurityContextHolder y que al obtener la autenticación de SecurityContext devuelva un mock de Authentication.
 
## OBJETIVO
Verificar que se obtiene las direcciones del usuario.
 
### Escenario 1: Éxito - Se obtienen las direcciones del usuario
- **GIVEN**:
  - `SecurityContextHolder` context returns authentication with name "user@example.com"
  - `usuarioRepository.findUsuarioByEmail("user@example.com")` returns `Optional.of(new Usuario(10L, "user@example.com"))`
  - `direccionRepository.findDireccionsByUsuario_IdUsuario(10L)` returns a list of 2 `Direccion` objects
- **WHEN**:
  - Se invoca `direccionService.getDirecciones()`.
- **THEN**:
  - `assertNotNull(resultado)`
  - `assertEquals(2, resultado.size())`
  - `verify(usuarioRepository, times(1)).findUsuarioByEmail("user@example.com")`
  - `verify(direccionRepository, times(1)).findDireccionsByUsuario_IdUsuario(10L)`

### Escenario 2: Éxito - Se obtiene una lista vacía de direcciones
- **GIVEN**:
  - `SecurityContextHolder` context returns authentication with name "user@example.com"
  - `usuarioRepository.findUsuarioByEmail("user@example.com")` returns `Optional.of(new Usuario(10L, "user@example.com"))`
  - `direccionRepository.findDireccionsByUsuario_IdUsuario(10L)` returns an empty list
- **WHEN**:
  - Se invoca `direccionService.getDirecciones()`.
- **THEN**:
  - `assertNotNull(resultado)`
  - `assertTrue(resultado.isEmpty())`
  - `verify(usuarioRepository, times(1)).findUsuarioByEmail("user@example.com")`
  - `verify(direccionRepository, times(1)).findDireccionsByUsuario_IdUsuario(10L)`

### Escenario 3: Fallo - Autenticación nula
- **GIVEN**:
  - `SecurityContextHolder.getContext().getAuthentication()` returns `null`
- **WHEN**:
  - Se invoca `direccionService.getDirecciones()`.
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> direccionService.getDirecciones())`
  - `verifyNoInteractions(usuarioRepository)`
  - `verifyNoInteractions(direccionRepository)`

### Escenario 4: Fallo - Email nulo
- **GIVEN**:
  - `SecurityContextHolder` context returns authentication with name `null`
- **WHEN**:
  - Se invoca `direccionService.getDirecciones()`.
- **THEN**:
  - `assertThrows(NullEmailAutenticationException.class, () -> direccionService.getDirecciones())`
  - `assertEquals("El email obtenido es nulo por problemas de autenticación, no se puede obtener las direcciones", exception.getMessage())`
  - `verifyNoInteractions(usuarioRepository)`
  - `verifyNoInteractions(direccionRepository)`

### Escenario 5: Fallo - Usuario no encontrado
- **GIVEN**:
  - `SecurityContextHolder` context returns authentication with name "unknown@example.com"
  - `usuarioRepository.findUsuarioByEmail("unknown@example.com")` returns `Optional.empty()`
- **WHEN**:
  - Se invoca `direccionService.getDirecciones()`.
- **THEN**:
  - `assertThrows(UsuarioNotFoundException.class, () -> direccionService.getDirecciones())`
  - `assertEquals("No se encontró un usuario con el email del usuario autenticado: unknown@example.com", exception.getMessage())`
  - `verify(usuarioRepository, times(1)).findUsuarioByEmail("unknown@example.com")`
  - `verifyNoInteractions(direccionRepository)`
