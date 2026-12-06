---
estado: finalizado
---

## DESCRIPCIÓN

Obtiene una lista de todos los usuarios registrados en el sistema, con la opción de filtrar por un término de búsqueda.

## CODIGO

### Interfaz

```java
List<UsuarioDTOId> obtenerTodosLosUsuarios(String search)
```

### Implementación

```java
public List<UsuarioDTOId> obtenerTodosLosUsuarios(String search) {
	Specification<Usuario> spec = null;

	if (search != null && !search.isEmpty()) {
		spec = UsuarioSpecification.busquedaContiene(search);
	}
	
	List<Usuario> usuarioList;
	
	if (spec == null) usuarioList = usuarioRepository.findAll();
	else usuarioList = usuarioRepository.findAll(spec);
	
	return usuarioList.stream().map(UsuarioDTOId::new).toList();
}
```

### Contexto

- UsuarioDTOId: DTO de la entidad Usuario.

## OUTPUTs

Los outputs posibles son:

1. 🟢 Lista de usuarios.
2. 🟢 Lista vacía de usuarios
3. 🔴 Error de base de datos.

## INPUTs

Los inputs posibles son:

1. 🟢 Cadena con datos de búsqueda
2. 🟢 Cadena vacía
3. 🟢 Nulo

## OBJETIVO

Verificar que al buscar todos los usuarios incluyendo una búsqueda el método devuelva los usuarios.

## ESCENARIOS

1. Escenario 1: Obtención usuarios
   1. Obtención general sin filtro
   2. Obtención filtrada con parámetro
   3. Búsqueda sin coincidencias
2. Escenario 2: Error en la base de datos

### **🔳 Escenario 1a: Obtención general sin filtro ( search = null o \"\" )**

1. **Given (Dado)**:
   - Parámetro <code>search = null</code> (o <code>\"\"</code>).
   - Mock <code>usuarioRepository.findAll()</code> configurado para devolver una lista con entidades <code>Usuario</code>.
2. **When (Cuando)**:
   - Se invoca <code>usuarioService.obtenerTodosLosUsuarios(null)</code>.
3. **Then (Entonces)**:
   - Se evalúa que la lista devuelta no sea nula, coincida en tamaño y contenga los DTOs mapeados.
   - Se verifica con <code>verify()</code> que <code>usuarioRepository.findAll()</code> se ejecutó 1 vez.
   - **Aislamiento de rama**: Se verifica con <code>verify(usuarioRepository, never()).findAll(any(Specification.class))</code> que no se llamó a la búsqueda global.

---

### **🔳 Escenario 1b: Obtención filtrada con parámetro ( search = \"Juan\" )**

1. **Given (Dado)**:
   - Parámetro <code>search = \"Juan\"</code>.
   - Mock <code>usuarioRepository.findAll(any(Specification.class))</code> configurado para devolver una lista filtrada de entidades <code>Usuario</code>.
2. **When (Cuando)**:
   - Se invoca <code>usuarioService.obtenerTodosLosUsuarios(\"Juan\")</code>.
3. **Then (Entonces)**:
   - Se evalúa que la lista devuelta contenga los DTOs filtrados.
   - Se verifica con <code>verify()</code> que <code>findAll(any(Specification.class))</code> se ejecutó 1 vez.
   - **Aislamiento de rama**: Se verifica con <code>verify(usuarioRepository, never()).findAll()</code> que no se llamó a la búsqueda global.

---

### **🔳 Escenario 1c: Búsqueda sin coincidencias (Lista vacía)**

1. **Given (Dado)**:
   - Parámetro <code>search</code> con un término sin registros asociados.
   - Mock del repositorio configurado para devolver <code>Collections.emptyList()</code>.
2. **When (Cuando)**:
   - Se invoca <code>usuarioService.obtenerTodosLosUsuarios(search)</code>.
3. **Then (Entonces)**:
   - Se evalúa que el resultado no sea nulo y que <code>assertTrue(resultado.isEmpty())</code> sea verdadero.
   - Se verifica la invocación correspondiente al repositorio.

---

### **🔳 Escenario 2: Error en la base de datos ( RuntimeException )**

1. **Given (Dado)**:
   - Parámetro <code>search</code> (nulo o con datos).
   - Mock <code>usuarioRepository.findAll()</code> o <code>findAll(spec)</code> configurado para lanzar <code>RuntimeException</code>.
2. **When (Cuando)**:
   - Se invoca <code>usuarioService.obtenerTodosLosUsuarios(search)</code>.
3. **Then (Entonces)**:
   - Se valida con <code>assertThrows()</code> que la excepción sea propagada.
