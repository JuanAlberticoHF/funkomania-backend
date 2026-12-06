---
estado: finalizado
---

## DESCRIPCIÓN

Obtiene los datos del perfil del cliente autenticado.

## CODIGO

### Interfaz

```java
VistaUsuarioPerfilClienteDTOId obtenerPerfilClienteAutenticado()
```

### Implementación

```java
public VistaUsuarioPerfilClienteDTOId obtenerPerfilClienteAutenticado() {
	String email = SecurityContextHolder.getContext().getAuthentication().getName();

    if (email == null) throw new NullEmailAutenticationException("El email obtenido es nulo por problemas de autenticación, no se puede obtener el perfil del cliente autenticado");

	VistaUsuarioPerfilCliente vistaUsuarioPerfilCliente = vistaUsuarioPerfilClienteRepository.findVistaUsuarioPerfilClienteByEmail(email)
                .orElseThrow(() -> new UsuarioNotFoundException(
                "No se encontró un perfil de cliente con el email del usuario autenticado: " + email));

	return new VistaUsuarioPerfilClienteDTOId(vistaUsuarioPerfilCliente);
}
```

### Contexto

- **VistaUsuarioPerfilClienteDTOId**: DTO de la VistaUsuarioPerfilCliente.
- **NullEmailAutenticationException**: error personalizado al ser `email = null`.
- **UsuarioNotFoundException**: error personalizado al no encontrar al usuario.

## OUTPUTs

Los outputs posibles son:

1. 🟢 VistaUsuarioPerfilClienteDTOId con sus datos.
2. 🔴 Error usuario no autenticado lanzando NullEmailAutenticationException
3. 🔴 Error contexto de Spring Security
4. 🔴 Error de base de datos.

## INPUTs

Los inputs posibles son: Ninguno

## OBJETIVO

Verificar que Spring Security devuelva el email del usuario autenticado, obtener sus datos del repositorio de la vista de perfil de cliente y devolver el DTO con los datos del Cliente.

## ESCENARIOS

1. Escenario 1: Obtención exitosa del perfil del cliente
2. Escenario 2: Email nulo por problemas de autenticación
3. Escenario 3: Perfil no encontrado en la base de datos
4. Escenario 4: Error de base de datos

### **🔳 Escenario 1: Obtención exitosa del perfil del cliente**

1. **Given (Dado)**:
   - Mock de `SecurityContextHolder` devuelve el email `"cliente@ejemplo.com"`.
   - Mock `vistaUsuarioPerfilClienteRepository.findVistaUsuarioPerfilClienteByEmail("cliente@ejemplo.com")` devuelve `Optional.of(vistaCliente)`.
2. **When (Cuando)**:
   - Se invoca `usuarioService.obtenerPerfilClienteAutenticado()`.
3. **Then (Entonces)**:
   - Se evalúa que el DTO devuelto no sea nulo y contenga los datos mapeados de la entidad.
   - Se verifica con `verify()` que el repositorio fue consultado exactamente 1 vez.

---

### **🔳 Escenario 2: Email nulo por problemas de autenticación ( NullEmailAutenticationException )**

1. **Given (Dado)**:
   - Contexto de seguridad configurado para devolver `getName() = null`.
2. **When (Cuando)**:
   - Se invoca `usuarioService.obtenerPerfilClienteAutenticado()`.
3. **Then (Entonces)**:
   - Se valida con `assertThrows()` que se lance `NullEmailAutenticationException`.
   - **Aislamiento**: Se verifica con `verifyNoInteractions(vistaUsuarioPerfilClienteRepository)` que no se haya realizado ninguna consulta ni intento de guardado en la base de datos.

---

### **🔳 Escenario 3: Perfil no encontrado en la base de datos ( UsuarioNotFoundException )**

1. **Given (Dado)**:
   - Contexto de seguridad devuelve `"sinperfil@ejemplo.com"`.
   - Mock `vistaUsuarioPerfilClienteRepository.findVistaUsuarioPerfilClienteByEmail(...)` devuelve `Optional.empty()`.
2. **When (Cuando)**:
   - Se invoca `usuarioService.obtenerPerfilClienteAutenticado()`.
3. **Then (Entonces)**:
   - Se valida con `assertThrows()` que se lance `UsuarioNotFoundException`.
   - Se verifica con `verify()` que el repositorio fue consultado 1 vez.

---

### **🔳 Escenario 4: Error de base de datos ( RuntimeException )**

1. **Given (Dado)**:
   - Contexto de seguridad con email válido.
   - Mock del repositorio lanza `RuntimeException` al consultar.
2. **When (Cuando)**:
   - Se invoca `usuarioService.obtenerPerfilClienteAutenticado()`.
3. **Then (Entonces)**:
   - Se valida con `assertThrows()` la propagación de la excepción de infraestructura.
