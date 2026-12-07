# Planificación de Pruebas: register

## Descripción
Registra un usuario en el sistema y devuelve los datos de vuelta.

## Código
### Interfaz
```java
Usuario register(Usuario usuario);
```

### Implementación
```java
public Usuario register(Usuario usuario) {
    if (existsUsuarioByEmail(usuario.getEmail())) {
        throw new UsuarioAlreadyExistsException("El email "+usuario.getEmail()+" ya está registrado en el sistema.");
    }

    String passwordHash = passwordEncoder.encode(usuario.getPassword());
    usuario.setPassword(passwordHash);
    usuario.setRol(RoleEnum.CLIENTE);
    usuario.setFechaRegistro(LocalDateTime.now());
    usuario.setActivo(true);

    return IUsuarioRepository.save(usuario);
}
```

## Outputs
- Usuario con identificador.
- Error por fallo en el repositorio (RuntimeException).

## Inputs
- Usuario con datos sin identificador
- Usuario con datos con identificador
- Null

## Objetivo
Verificar que al registrar un usuario no tenga un email ya registrado y al crearlo devuela el usuario con ID generado por la base de datos.

## Resumen de Escenarios
- **Escenario 1**: Repositorio simula retornar el usuario con el ID generado.
    - **Given**: El repositorio simula retornar el usuario con el ID generado.
    - **When**: Se llama a `IUsuarioRepository.save(usuario)`.
    - **Then**: El usuario devuelto no es nulo, contiene todos sus datos introducidos, la contraseña encriptada y el ID no es nulo; se verifica que se haya ejecutado `existsUsuarioByEmail()` y `IUsuarioRepository.save(usuario)` una vez.
- **Escenario 2**: Repositorio simula que el email existe.
    - **Given**: El repositorio simula que el email existe y devuelve true.
    - **When**: Se llama a `existsUsuarioByEmail(usuario.getEmail())`.
    - **Then**: Se lanza `UsuarioAlreadyExistsException` una vez; se verifica que `IUsuarioRepository.save(usuario)` se ejecute 0 veces.
- **Escenario 3**: Repositorio lanza RuntimeException.
    - **Given**: El repositorio simula lanzar RuntimeException.
    - **When**: Se llama a `IUsuarioRepository.save(usuario)`.
    - **Then**: Se verifica que se lanza la excepción RuntimeException una vez.
