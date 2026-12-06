---
estado: finalizado
---

## DESCRIPCIÓN

Actualiza los datos del usuario autenticado con la información proporcionada en el DTO de actualización.

## CODIGO

### Interfaz

```java
void actualizarUsuarioAutenticado(UsuarioUpdateRequestDTO usuarioUpdateRequestDTO)
```

### Implementación

```java
public void actualizarUsuarioAutenticado(UsuarioUpdateRequestDTO usuarioUpdateRequestDTO) {
	
	if (UsuarioUpdateRequestDTO.isNullOrEmpty(usuarioUpdateRequestDTO)) {
		throw new IllegalArgumentException("Todos los parámetros de actualización no pueden ser nulos o el nombre no puede estar vacío");
	}

    String email = SecurityContextHolder.getContext().getAuthentication().getName();

    if (email == null) throw new NullEmailAutenticationException("El email obtenido es nulo por problemas de autenticación, no se puede actualizar el usuario autenticado");

    Usuario usuario = usuarioRepository.findUsuarioByEmail(email).orElseThrow(() -> new UsuarioNotFoundException(
                        "No se encontró un usuario con el email del usuario autenticado: " + email));

    if (usuarioUpdateRequestDTO.getNombre() != null) {
	    usuario.setNombre(usuarioUpdateRequestDTO.getNombre());
    }

    if(usuarioUpdateRequestDTO.getApellido1() != null) {
	    if (usuarioUpdateRequestDTO.getApellido1().isEmpty()) {
		usuario.setApellido1(null);
        } else {
            usuario.setApellido1(usuarioUpdateRequestDTO.getApellido1());
        }
    }

    if(usuarioUpdateRequestDTO.getApellido2() != null) {
	    if (usuarioUpdateRequestDTO.getApellido2().isEmpty()) {
            usuario.setApellido2(null);
        } else {
            usuario.setApellido2(usuarioUpdateRequestDTO.getApellido2());
        }
    }

    if(usuarioUpdateRequestDTO.getTelefono() != null) {
        if (usuarioUpdateRequestDTO.getTelefono().isEmpty()) {
            usuario.setTelefono(null);
        } else {
            usuario.setTelefono(usuarioUpdateRequestDTO.getTelefono());
        }
    }

    usuarioRepository.save(usuario);
}
```

### Contexto

- **UsuarioUpdateRequestDTO**: DTO de UsuarioUpdateRequest.
- **UsuarioUpdateRequest**: Clase que contiene los datos unicamente actualizable de un Usuario.
- **NullEmailAutenticationException**: error personalizado al ser `email = null`.
- **UsuarioNotFoundException**: error personalizado al no encontrar al usuario.

## OUTPUTs

Los outputs y efectos esperados posibles son:

1. 🟢 <i>Efecto Secundario (Éxito)</i>: - Modificación de los campos permitidos en la entidad <code>Usuario</code> y persistencia en base de datos mediante <code>usuarioRepository.save()</code>. - Conversión de campos opcionales vacíos (<code>""</code>) a <code>null.</code>
2. 🔴 Excepción de validación (<code>IllegalArgumentException</code>): Se dispara cuando el DTO es nulo o el nombre viene vacío o nulo.
3. 🔴 Excepción de autenticación (<code>NullEmailAutenticationException</code>): Se dispara si el email obtenido del <code>SecurityContextHolder</code> es nulo.
4. 🔴 Excepción de negocio (<code>UsuarioNotFoundException</code>): Se dispara cuando no existe un usuario en base de datos registrado con el email autenticado.
5. 🔴 Excepción de Infraestructura (<code>RuntimeException</code>): Ocurre ante fallos de conexión o errores en la capa del repositorio.

## INPUTs

Los inputs posibles son:

1. 🟢 UsuarioUpdateRequestDTO con todos los atributos con valor asignado.
2. 🟢 UsuarioUpdateRequestDTO con algún atributo vacío.
3. 🟢 UsuarioUpdateRequestDTO con algún atributo nulo.
4. 🔴 UsuarioUpdateRequestDTO con nombre nulo.
5. 🔴 UsuarioUpdateRequestDTO con todos los atributos nulos.
6. 🔴 UsuarioUpdateRequestDTO nulo.

## OBJETIVO

Verificar que los datos del usuario a actualizar sean correctos, que el contexto devuelva el email del usuario autenticado, que el repositorio devuelva la información del usuario y actualizar sus datos.

## ESCENARIOS

1. Escenario 1: Actualización exitosa
   1. Actualización exitosa con todos los datos poblados
   2. Actualización exitosa convirtiendo cadenas vacías a null
2. Escenario 2: Parámetros nulos o nombre vacío
3. Escenario 3: Email nulo en el contexto de seguridad
4. Escenario 4: Usuario no encontrado por email
5. Escenario 5: Error en la base de datos al guardar

### **🔳 Escenario 1a: Actualización exitosa con todos los datos poblados**

1. **Given (Dado)**:
   - Instancia de <code>UsuarioUpdateRequestDTO</code> con <code>nombre</code>, <code>apellido1</code>, <code>apellido2</code> y <code>telefono</code> con datos.
   - Mock del contexto de seguridad (<code>SecurityContextHolder</code>) configurado para devolver el email <code>\"usuario@ejemplo.com\"</code>.
   - Mock <code>usuarioRepository.findUsuarioByEmail(\"usuario@ejemplo.com\")</code> configurado para devolver <code>Optional.of(usuario)</code>.
   - Mock <code>usuarioRepository.save(usuario)</code> configurado para devolver la entidad <code>usuario</code>.
2. **When (Cuando)**:
   - Se invoca <code>usuarioService.actualizarUsuarioAutenticado(dto)</code>.
3. **Then (Entonces)**:
   - Se evalúa que los atributos del objeto <code>usuario</code> hayan adoptado los nuevos valores del DTO.
   - Se verifica con <code>verify()</code> que <code>findUsuarioByEmail(...)</code> y <code>save(...)</code> se hayan ejecutado exactamente 1 vez.

---

### **🔳 Escenario 1b: Actualización exitosa convirtiendo cadenas vacías a null**

1. **Given (Dado)**:
   - Instancia de <code>UsuarioUpdateRequestDTO</code> con <code>nombre</code> válido, pero con <code>apellido1 = \"\"</code>, <code>apellido2 = \"\"</code> y <code>telefono = \"\"</code> (cadenas vacías).
   - Contexto de seguridad y <code>findUsuarioByEmail(...)</code> configurados exitosamente.
   - Mock <code>usuarioRepository.save(...)</code> configurado para devolver la entidad.
2. **When (Cuando)**:
   - Se invoca <code>usuarioService.actualizarUsuarioAutenticado(dto)</code>.
3. **Then (Entonces)**:
   - Se evalúa que los campos vacíos hayan sido transformados explícitamente a <code>null</code> en la entidad <code>usuario</code>.
   - Se verifica con <code>verify()</code> la llamada a <code>save(usuario)</code>.

---

### **🔳 Escenario 2: Parámetros nulos o nombre vacío ( IllegalArgumentException )**

1. **Given (Dado)**:
   - Instancia de <code>dto</code> donde <code>UsuarioUpdateRequestDTO.isNullOrEmpty(dto)</code> evalúa a <code>true</code> (por ejemplo, <code>dto = null</code> o con <code>nombre = null</code>).
2. **When (Cuando)**:
   - Se invoca <code>usuarioService.actualizarUsuarioAutenticado(dto)</code>.
3. **Then (Entonces)**:
   - Se valida con <code>assertThrows()</code> que se lance <code>IllegalArgumentException</code>.
   - **Aislamiento**: Se verifica con <code>verifyNoInteractions(usuarioRepository)</code> que no se haya realizado ninguna consulta ni intento de guardado en la base de datos.

---

### **🔳 Escenario 3: Email nulo en el contexto de seguridad ( NullEmailAutenticationException )**

1. **Given (Dado)**:
   - <code>UsuarioUpdateRequestDTO</code> válido.
   - Mock del contexto de seguridad configurado para devolver <code>getName() = null</code>.
2. **When (Cuando)**:
   - Se invoca <code>usuarioService.actualizarUsuarioAutenticado(dto)</code>.
3. **Then (Entonces)**:
   - Se valida con <code>assertThrows()</code> que se lance <code>NullEmailAutenticationException</code>.
   - **Aislamiento**: Se verifica con <code>verifyNoInteractions(usuarioRepository)</code>.

---

### **🔳 Escenario 4: Usuario no encontrado por email ( UsuarioNotFoundException )**

1. **Given (Dado)**:
   - <code>UsuarioUpdateRequestDTO</code> válido.
   - Contexto de seguridad con email <code>\"noexiste@ejemplo.com\"</code>.
   - Mock <code>usuarioRepository.findUsuarioByEmail(\"noexiste@ejemplo.com\")</code> devuelve <code>Optional.empty()</code>.
2. **When (Cuando)**:
   - Se invoca <code>usuarioService.actualizarUsuarioAutenticado(dto)</code>.
3. **Then (Entonces)**:
   - Se valida con <code>assertThrows()</code> que se lance <code>UsuarioNotFoundException</code>.
   - Se verifica con <code>verify()</code> que <code>findUsuarioByEmail(...)</code> se haya ejecutado 1 vez.
   - **Aislamiento**: Se verifica con <code>verify(usuarioRepository, never()).save(...)</code> que jamás se intentó guardar.

---

### **🔳 Escenario 5: Error en la base de datos al guardar ( RuntimeException )**

1. **Given (Dado)**:
   - <code>UsuarioUpdateRequestDTO</code> y contexto de seguridad válidos.
   - Mock <code>findUsuarioByEmail</code> devuelve <code>Optional.of(usuario)</code>.
   - Mock <code>usuarioRepository.save(usuario)</code> configurado para lanzar <code>RuntimeException</code>.
2. **When (Cuando)**:
   - Se invoca <code>usuarioService.actualizarUsuarioAutenticado(dto)</code>.
3. **Then (Entonces)**:
   - Se valida con <code>assertThrows()</code> la propagación de la <code>RuntimeException</code>.
