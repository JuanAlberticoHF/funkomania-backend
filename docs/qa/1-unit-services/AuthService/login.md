# Planificación de Pruebas: login

## Descripción
Autentica las credenciales de un usuario ya registrado en la aplicación.

## Código
### Interfaz
```java
TokenResponse login(LoginRequest loginRequest);
```

### Implementación
```java
public TokenResponse login(LoginRequest loginRequest) {
    try {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.username(),
                        loginRequest.password()
                )
        );
    } catch (AuthenticationException e) {
        log.error("Error de autenticación para el usuario: {}", loginRequest.username(), e);
        log.error(e.getMessage());
        throw new AutenticacionFallidaException("Credenciales inválidas para el usuario: " + loginRequest.username());
    }

    Usuario usuario = IUsuarioRepository.findUsuarioByEmail(loginRequest.username())
            .orElseThrow(() -> new UsuarioNotFoundException("El usuario con username '" + loginRequest.username() + "' no esta registrado en el sistema"));

    String tokenJWT = jwtUtils.generateAccessToken(usuario.getEmail());

    if (usuario.getUltimoLogin() == null) {
        notificacionServiceImpl.generarNotificacion(usuario.getIdUsuario(), TipoNotificacionEnum.BIENVENIDA);
    }

    usuario.setUltimoLogin(LocalDateTime.now());
    IUsuarioRepository.save(usuario);

    return new TokenResponse(tokenJWT, usuario.getEmail(), usuario.getNombre(), usuario.getRol());
}
```

## Outputs
- TokenResponse con los datos del usuario.
- Error AutenticacionFallidaException al fallar la autenticación del usuario (credenciales incorrectas).
- Error UsuarioNotFoundException al no encontrar al usuario ya autenticado.
- Error RuntimeException al invocar al repositorio.

## Inputs
- LoginRequest con credenciales correctas.
- LoginRequest con credenciales incorrectas.
- LoginRequest nulo o con datos nulos.

## Objetivo
Verificar que enviar credenciales correctas el servicio opera y devuelve el token de autenticación junto al resto de datos.

## Resumen de Escenarios
- **Escenario 1a**: Credenciales correctas & Primer Login (ultimoLogin = null)
    - **Given**: 
        - Instancia de LoginRequest con credenciales de prueba.
        - Entidad Usuario con `ultimoLogin = null`.
        - Mock `authenticationManager.authenticate(...)` configurado para no lanzar excepción.
        - Mock `IUsuarioRepository.findUsuarioByEmail(...)` devuelve Optional.of(usuario).
        - Mock `jwtUtils.generateAccessToken` devuelve un Token.
        - Mock `notificacionServiceImpl.generarNotificacion(...)` configurado para no realizar ninguna operación.
        - Mock `IUsuarioRepository.save(usuario)` configurado que devuelva la entidad usuario.
    - **When**: Se invoca `authService.login(loginRequest)`.
    - **Then**: 
        - Se evalúa TokenResponse no nulo, conteniendo el token generado y los datos del usuario.
        - Se verifica con `verify()` que `authenticationManager.authenticate(...)`, `IUsuarioRepository.findUsuarioByEmail(...)`, `jwtUtils.generateAccessToken(usuario.getEmail())`, `IUsuarioRepository.save(usuario)` y `notificacionServiceImpl.generarNotificacion(...)` se hayan ejecutado una vez.
- **Escenario 1b**: Credenciales correctas & Login recurrente
    - **Given**: 
        - Instancia de LoginRequest con credenciales de prueba.
        - Entidad Usuario con `ultimoLogin = LocalDateTime.now().minusDays(1)`.
        - Mock `authenticationManager.authenticate(...)` configurado para no lanzar excepción.
        - Mock `IUsuarioRepository.findUsuarioByEmail(...)` devuelve Optional.of(usuario).
        - Mock `jwtUtils.generateAccessToken` devuelve un Token.
        - Mock `notificacionServiceImpl.generarNotificacion(...)` configurado para no realizar ninguna operación.
        - Mock `IUsuarioRepository.save(usuario)` configurado que devuelva la entidad usuario.
    - **When**: Se invoca `authService.login(loginRequest)`.
    - **Then**: 
        - Se evalúa TokenResponse no nulo, conteniendo el token generado y los datos del usuario.
        - Se verifica con `verify()` que `authenticationManager.authenticate(...)`, `IUsuarioRepository.findUsuarioByEmail(...)`, `jwtUtils.generateAccessToken(usuario.getEmail())`, y `IUsuarioRepository.save(usuario)` se hayan ejecutado una vez.
        - Se verifica con `verify()` que `notificacionServiceImpl.generarNotificacion(...)` no se haya ejecutado.
- **Escenario 2**: Credenciales incorrectas
    - **Given**: 
        - Instancia de LoginRequest con credenciales de prueba “invalidas”.
        - Mock `authenticationManager.authenticate(...)` configurado para lanzar excepción `AuthenticationException`.
    - **When**: Se invoca `authService.login(loginRequest)`.
    - **Then**: 
        - Se verifica con `assertThrows()` que `AutenticacionFallidaException` se haya lanzado.
        - Se verifica con `verify()` que `authenticationManager.authenticate(...)` se haya ejecutado una vez.
        - Se verifica con `verifyNoInteractions()` que no haya existido ninguna interacción posterior con `IUsuarioRepository`, `jwtUtils` ni `notificacionServiceImpl`.
- **Escenario 3**: Autenticación correcta + usuario no encontrado
    - **Given**: 
        - Instancia de LoginRequest con credenciales de prueba.
        - Mock `authenticationManager.authenticate(...)` configurado para no lanzar excepción.
        - Mock `IUsuarioRepository.findUsuarioByEmail(...)` para devuelva `Optional.empty()`.
    - **When**: Se invoca `authService.login(loginRequest)`.
    - **Then**: 
        - Se verifica con `assertThrows()` que `UsuarioNotFoundException` se haya lanzado.
        - Se verifica con `verify()` que `authenticationManager.authenticate(...)` y `IUsuarioRepository.findUsuarioByEmail(...)` se hayan ejecutado una vez.
        - Se verifica con `verifyNoInteractions()` que no haya existido ninguna interacción posterior, `jwtUtils` ni `notificacionServiceImpl`.
        - Se verifica con `verify()` que `IUsuarioRepository.save(usuario)` no se haya ejecutado.
- **Escenario 4a**: Error base de datos (fallo lectura)
    - **Given**: 
        - Instancia de LoginRequest con credenciales de prueba.
        - Mock `authenticationManager.authenticate(...)` configurado para no lanzar excepción.
        - Mock de `IUsuarioRepository.findUsuarioByEmail` lance RuntimeException.
    - **When**: Se invoca `authService.login(loginRequest)`.
    - **Then**: 
        - Se verifica con `assertThrows()` que `RuntimeException` se haya lanzado.
        - Se verifica con `verify()` que `IUsuarioRepository.findUsuarioByEmail` se haya ejecutado una vez.
        - Se verifica con `verifyNoInteractions()` que no haya existido ninguna interacción posterior, `jwtUtils` ni `notificacionServiceImpl`.
        - Se verifica con `verify()` que `IUsuarioRepository.save(usuario)` no se haya ejecutado.
- **Escenario 4b**: Error base de datos (fallo escritura)
    - **Given**: 
        - Instancia de LoginRequest con credenciales de prueba.
        - Mock `authenticationManager.authenticate(...)` configurado para no lanzar excepción.
        - Mock de `IUsuarioRepository.save(usuario)` lance RuntimeException.
    - **When**: Se invoca `authService.login(loginRequest)`.
    - **Then**: 
        - Se verifica con `verify()` que `RuntimeException` se haya lanzado una vez.
        - Se verifica con `verify()` que `authenticationManager.authenticate(...)`, `IUsuarioRepository.findUsuarioByEmail(...)`, `jwtUtils.generateAccessToken(usuario.getEmail())`, `notificacionServiceImpl.generarNotificacion` y `IUsuarioRepository.save(usuario)` se hayan ejecutado una vez.
