# Planificación de Pruebas: existsUsuarioByEmail

## Descripción
Indica si el email corresponde a un Usuario.

## Código
### Interfaz
```java
boolean existsUsuarioByEmail(String email);
```

### Implementación
```java
@Override
public boolean existsUsuarioByEmail(String email) {
    return IUsuarioRepository.existsByEmail(email);
}
```

## Outputs
- True, en caso de existir.
- False, en caso de no existir.
- Error por fallo en el repositorio.

## Inputs
- Cadena con longitud ≥ 1
- Cadena con longitud = 0
- Nulo

## Objetivo
Verificar que al recibir un mail y buscarlo en el repositorio indica que exista o no.

## Resumen de Escenarios
- **Escenario 1**: El email existe en la base de datos.
    - **Given**: Al configurar el mock para `IUsuarioRepository.existsByEmail("usuario@ejemplo.com")` devuelva True.
    - **When**: Se invoca `existsUsuarioByEmail("usuario@ejemplo.com")`.
    - **Then**: Se evalúa que `existsUsuarioByEmail` devuelva true y se verifica con `verify()` que el repositorio fue llamado exactamente una vez.
- **Escenario 2**: El email no existe en la base de datos.
    - **Given**: Al configurar el mock para `IUsuarioRepository.existsByEmail("usuario2@ejemplo.com")` devuelva False.
    - **When**: Se invoca `existsUsuarioByEmail("usuario2@ejemplo.com")`.
    - **Then**: Se evalúa que `existsUsuarioByEmail` devuelva False y se verifica con `verify()` que el repositorio fue llamado exactamente una vez.
- **Escenario 3**: Manejo de entrada nula o vacía.
    - **Given**: Al configurar el mock para cuando `IUsuarioRepository.existsByEmail(email)` email sea "" o null, devuelva False.
    - **When**: Se invoca `existsUsuarioByEmail(null)`.
    - **Then**: Se evalúa que `existsUsuarioByEmail` devuelva False y se verifica con `verify()` que el repositorio fue llamado exactamente una vez y no lanzó ninguna excepción (para futuras modificaciones).
- **Escenario 4**: Manejo de entrada nula o vacía (lanzar excepción).
    - **Given**: Al configurar el mock para cuando `IUsuarioRepository.existsByEmail(email)` email sea cualquier valor, lance RuntimeException.
    - **When**: Se invoca `existsUsuarioByEmail(any)`.
    - **Then**: Se verifica con `assertThrows()` que `existsUsuarioByEmail` lance RuntimeException, se verifica con `verify()` que el repositorio fue llamado exactamente una vez y se haya propagado la excepción.
