---
estado: pendiente de revisar
---
# Añadir una direccion
 
## DESCRIPCIÓN
Crea una nueva dirección para el usuario autenticado.
 
## CODIGO
### Interfaz
```java
void addDireccion(DireccionDTO direccion);
```
 
### Implementación
```java
public void addDireccion(DireccionDTO direccionDTO) {
    final String email = SecurityContextHolder.getContext().getAuthentication().getName();

    if (email == null) throw new NullEmailAutenticationException(
            "El email obtenido es nulo por problemas de autenticación, no se puede añadir la dirección");

    final Usuario usuario = usuarioRepository.findUsuarioByEmail(email)
            .orElseThrow(() -> new UsuarioNotFoundException(
                    "No se encontró un usuario con el email del usuario autenticado: " + email));

    final Direccion direccion = new Direccion(direccionDTO);
    direccion.setUsuario(usuario);

    Direccion direccionNueva = direccionRepository.save(direccion);

    entityManager.flush();
    entityManager.clear();

    direccionRepository.activarDireccion(direccionNueva.getId(), usuario.getIdUsuario());
}
```
 
### Contexto
- —
 
## OBJETIVO
Verificar que se guarda correctamente la dirección y se activa para el usuario.
 
### Escenario 1: Éxito - Se añade y activa la dirección correctamente
- **GIVEN**:
  - `direccionDTO` = `new DireccionDTO("Calle Nueva", "20", "2", "Puerta2", "Ciudad", "Mun", "Prov", "12345", true)`
  - `SecurityContextHolder` context returns authentication with name "user@example.com"
  - `usuarioRepository.findUsuarioByEmail("user@example.com")` returns `Optional.of(new Usuario(10L, "user@example.com"))`
- **WHEN**:
  - Se invoca `direccionService.addDireccion(direccionDTO)`.
- **THEN**:
  - `ArgumentCaptor<Direccion> captor = ArgumentCaptor.forClass(Direccion.class)`
  - `verify(direccionRepository, times(1)).save(captor.capture())`
  - `assertEquals(10L, captor.getValue().getUsuario().getIdUsuario())`
  - `verify(direccionRepository, times(1)).activarDireccion(captor.getValue().getId(), 10L)`
  - `verify(usuarioRepository, times(1)).findUsuarioByEmail("user@example.com")`

### Escenario 2: Fallo - Autenticación nula
- **GIVEN**:
  - `direccionDTO` = `new DireccionDTO("Calle Nueva", "20", "2", "Puerta2", "Ciudad", "Mun", "Prov", "12345", true)`
  - `SecurityContextHolder.getContext().getAuthentication()` returns `null`
- **WHEN**:
  - Se invoca `direccionService.addDireccion(direccionDTO)`.
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> direccionService.addDireccion(direccionDTO))`
  - `verifyNoInteractions(usuarioRepository)`
  - `verifyNoInteractions(direccionRepository)`

### Escenario 3: Fallo - Email nulo
- **GIVEN**:
  - `direccionDTO` = `new DireccionDTO("Calle Nueva", "20", "2", "Puerta2", "Ciudad", "Mun", "Prov", "12345", true)`
  - `SecurityContextHolder` context returns authentication with name `null`
- **WHEN**:
  - Se invoca `direccionService.addDireccion(direccionDTO)`.
- **THEN**:
  - `assertThrows(NullEmailAutenticationException.class, () -> direccionService.addDireccion(direccionDTO))`
  - `assertEquals("El email obtenido es nulo por problemas de autenticación, no se puede añadir la dirección", exception.getMessage())`
  - `verifyNoInteractions(usuarioRepository)`
  - `verifyNoInteractions(direccionRepository)`

### Escenario 4: Fallo - Usuario no encontrado
- **GIVEN**:
  - `direccionDTO` = `new DireccionDTO("Calle Nueva", "20", "2", "Puerta2", "Ciudad", "Mun", "Prov", "12345", true)`
  - `SecurityContextHolder` context returns authentication with name "unknown@example.com"
  - `usuarioRepository.findUsuarioByEmail("unknown@example.com")` returns `Optional.empty()`
- **WHEN**:
  - Se invoca `direccionService.addDireccion(direccionDTO)`.
- **THEN**:
  - `assertThrows(UsuarioNotFoundException.class, () -> direccionService.addDireccion(direccionDTO))`
  - `assertEquals("No se encontró un usuario con el email del usuario autenticado: unknown@example.com", exception.getMessage())`
  - `verify(usuarioRepository, times(1)).findUsuarioByEmail("unknown@example.com")`
  - `verifyNoInteractions(direccionRepository)`

### Escenario 6: Fallo de persistencia - save
- **GIVEN**:
  - `direccionDTO` = `new DireccionDTO("Calle Nueva", "20", "2", "Puerta2", "Ciudad", "Mun", "Prov", "12345", true)`
  - `SecurityContextHolder` context returns authentication with name "user@example.com"
  - `usuarioRepository.findUsuarioByEmail("user@example.com")` returns `Optional.of(new Usuario(10L, "user@example.com"))`
  - `direccionRepository.save(any(Direccion.class))` lanza `RuntimeException`
- **WHEN**:
  - Se invoca `direccionService.addDireccion(direccionDTO)`.
- **THEN**:
  - `assertThrows(RuntimeException.class, () -> direccionService.addDireccion(direccionDTO))`
  - `verify(usuarioRepository, times(1)).findUsuarioByEmail("user@example.com")`
  - `verify(direccionRepository, times(1)).save(any(Direccion.class))`
  - `verify(direccionRepository, never()).activarDireccion(any(), any())`

### Escenario 7: Fallo de persistencia - activarDireccion
- **GIVEN**:
  - `direccionDTO` = `new DireccionDTO("Calle Nueva", "20", "2", "Puerta2", "Ciudad", "Mun", "Prov", "12345", true)`
  - `SecurityContextHolder` context returns authentication with name "user@example.com"
  - `usuarioRepository.findUsuarioByEmail("user@example.com")` returns `Optional.of(new Usuario(10L, "user@example.com"))`
  - `direccionRepository.save(any(Direccion.class))` returns a `Direccion` entity with ID 1L
  - `direccionRepository.activarDireccion(1L, 10L)` lanza `RuntimeException`
- **WHEN**:
  - Se invoca `direccionService.addDireccion(direccionDTO)`.
- **THEN**:
  - `assertThrows(RuntimeException.class, () -> direccionService.addDireccion(direccionDTO))`
  - `verify(usuarioRepository, times(1)).findUsuarioByEmail("user@example.com")`
  - `verify(direccionRepository, times(1)).save(any(Direccion.class))`
  - `verify(direccionRepository, times(1)).activarDireccion(1L, 10L)`

