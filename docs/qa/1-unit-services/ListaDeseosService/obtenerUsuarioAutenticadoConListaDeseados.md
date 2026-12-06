---
estado: finalizado
---

# Planificación: AUX - Obtener Usuario Autenticado Con Lista de Deseados

## DESCRIPCIÓN
Método auxiliar para obtener el usuario autenticado con su lista de deseados.

## CÓDIGO

### Interfaz
No aplica (Método privado)

### Implementación
```java
private Usuario obtenerUsuarioAutenticadoConListaDeseados() {
    final String email = SecurityContextHolder.getContext().getAuthentication().getName();

    if (email == null) throw new NullEmailAutenticationException(
            "El email obtenido es nulo por problemas de autenticación, no se puede obtener las direcciones");

    final Long idUsuario = usuarioRepository.findUsuarioByEmail(email)
            .orElseThrow(() -> new UsuarioNotFoundException(
                    "No se encontró un usuario con el email del usuario autenticado: " + email)).getIdUsuario();

    return usuarioRepository.findUsuarioByIdConListaDeseos(idUsuario).orElseThrow(
            () -> new UsuarioNotFoundException("No se encontró un usuario con el email del usuario autenticado: " + email));
}
```

## OBJETIVO
Verificar la funcionalidad del método auxiliar y sus casos de uso.

### Escenario 1: Usuario obtenido exitosamente.
- **Given (dado)**: 
  - Mock de `Authentication` para devolver el email del usuario (`usuario@ejemplo.com`).
  - Mock `usuarioRepository.findUsuarioByEmail(email)` que devuelve un usuario simulado con dicho email.
  - Mock `usuarioRepository.findUsuarioByIdConListaDeseos(idUsuario)` que devuelve al usuario simulado con su contenido.
- **When (cuando)**: 
  - Se invoca `obtenerUsuarioAutenticadoConListaDeseados()`.
- **Then (entonces)**: 
  - Se evalúa con `verify()` que `usuarioRepository.findUsuarioByEmail(...)` y `usuarioRepository.findUsuarioByIdConListaDeseos(...)` se hayan ejecutado 1 vez.
  - Se evalúa que el usuario devuelto no sea nulo, que tenga lista de deseos con productos y el mapeo sea correcto.

### Escenario 2: Email nulo (NullEmailAutenticationException)
- **Given (dado)**: 
  - Mock de `Authentication` para devolver el email nulo.
- **When (cuando)**: 
  - Se invoca `obtenerUsuarioAutenticadoConListaDeseados()`.
- **Then (entonces)**: 
  - Se evalúa con `verifyNoInteractions(...)` que ningún método de `usuarioRepository` se haya ejecutado.
  - Se evalúa con `assertThrows()` que se haya propagado `NullEmailAutenticationException`.
  - Se verifica que el mensaje de la excepción sea el esperable.

### Escenario 3a: Usuario con email no existe (UsuarioNotFoundException)
- **Given (dado)**: 
  - Mock de `Authentication` para devolver el email del usuario (`usuario@ejemplo.com`).
  - Mock `usuarioRepository.findUsuarioByEmail(email)` que devuelve `Optional.empty()`.
- **When (cuando)**: 
  - Se invoca `obtenerUsuarioAutenticadoConListaDeseados()`.
- **Then (entonces)**: 
  - Se evalúa con `verify()` que `usuarioRepository.findUsuarioByEmail(...)` se haya ejecutado 1 vez.
  - Se evalúa con `verify()` que `usuarioRepository.findUsuarioByIdConListaDeseos(idUsuario)` no se haya ejecutado.
  - Se evalúa con `assertThrows()` que se haya propagado `UsuarioNotFoundException`.
  - Se verifica que el mensaje de la excepción sea el esperable.

### Escenario 3b: Usuario con id no existe (UsuarioNotFoundException)
- **Given (dado)**: 
  - Mock de `Authentication` para devolver el email del usuario (`usuario@ejemplo.com`).
  - Mock `usuarioRepository.findUsuarioByEmail(email)` que devuelve un usuario simulado con dicho email.
  - Mock `usuarioRepository.findUsuarioByIdConListaDeseos(idUsuario)` que devuelve `Optional.empty()`.
- **When (cuando)**: 
  - Se invoca `obtenerUsuarioAutenticadoConListaDeseados()`.
- **Then (entonces)**: 
  - Se evalúa con `verify()` que `usuarioRepository.findUsuarioByEmail(...)` y `usuarioRepository.findUsuarioByIdConListaDeseos(...)` se hayan ejecutado 1 vez.
  - Se evalúa con `assertThrows()` que se haya propagado `UsuarioNotFoundException`.
  - Se verifica que el mensaje de la excepción sea el esperable.

### Escenario 4: Fallo base de datos (RuntimeException)
- **Given (dado)**: 
  - Mock de `Authentication` configurado para devolver el email del usuario (`usuario@ejemplo.com`).
  - Mock `usuarioRepository.findUsuarioByEmail(email)` configurado para lanzar `RuntimeException` (ej. `DataAccessException`).
- **When (cuando)**: 
  - Se invoca `obtenerUsuarioAutenticadoConListaDeseados()`.
- **Then (entonces)**: 
  - Se evalúa con `assertThrows()` que se haya propagado `RuntimeException`.
  - Se evalúa con `verify(usuarioRepository, never()).findUsuarioByIdConListaDeseos(any())` que no se realizó la segunda consulta a base de datos.
