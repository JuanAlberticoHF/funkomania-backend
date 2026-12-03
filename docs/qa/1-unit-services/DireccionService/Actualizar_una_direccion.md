---
estado: pendiente de revisar
---
# Actualizar una dirección
 
## DESCRIPCIÓN
Actualiza una dirección existente del usuario autenticado.
 
## CODIGO
### Interfaz
```java
void updateDireccion(Long idDireccion, DireccionDTO direccion);
```
 
### Implementación
```java
public void updateDireccion(Long idDireccion, DireccionDTO direccionDTO) {
    Direccion direccion = direccionRepository.findById(idDireccion)
            .orElseThrow(() -> new DireccionNotFoundException(
                    "No se encontró una dirección con el id: " + idDireccion));

    direccion.setCalle(direccionDTO.getCalle());
    direccion.setNumero(direccionDTO.getNumero());
    direccion.setPiso(direccionDTO.getPiso());
    direccion.setPuerta(direccionDTO.getPuerta());
    direccion.setCiudad(direccionDTO.getCiudad());
    direccion.setMunicipio(direccionDTO.getMunicipio());
    direccion.setProvincia(direccionDTO.getProvincia());
    direccion.setCodigoPostal(direccionDTO.getCodigoPostal());
    direccion.setActivo(direccionDTO.getActivo());

    direccionRepository.save(direccion);
}
```
 
### Contexto
- —
 
## OBJETIVO
Verificar que al recibir el identificador y nuevos datos se actualice la dirección.
 
### Escenario 1: Éxito - Se actualiza la dirección correctamente
- **GIVEN**:
  - `idDireccion` = 1L
  - `direccionRepository.findById(1L)` returns `Optional.of(new Direccion(1L, "Calle Antigua", "10", "1", "P", "Puerta", "Ciudad", "Mun", "Prov", "12345", true))`
  - `direccionDTO` = `new DireccionDTO("Calle Nueva", "20", "2", "Puerta2", "Ciudad", "Mun", "Prov", "12345", true)`
- **WHEN**:
  - Se invoca `direccionService.updateDireccion(1L, direccionDTO)`.
- **THEN**:
  - `verify(direccionRepository, times(1)).findById(1L)`
  - `verify(direccionRepository, times(1)).save(direccion)`
  - `assertEquals("Calle Nueva", direccion.getCalle())`
  - `assertEquals("20", direccion.getNumero())`
  - `assertEquals("2", direccion.getPiso())`
  - `assertEquals("Puerta2", direccion.getPuerta())`
  - `assertEquals("Ciudad", direccion.getCiudad())`
  - `assertEquals("Mun", direccion.getMunicipio())`
  - `assertEquals("Prov", direccion.getProvincia())`
  - `assertEquals("12345", direccion.getCodigoPostal())`
  - `assertTrue(direccion.isActivo())`

### Escenario 2: Fallo - No existe la dirección
- **GIVEN**:
  - `idDireccion` = 1L
  - `direccionRepository.findById(1L)` returns `Optional.empty()`
- **WHEN**:
  - Se invoca `direccionService.updateDireccion(1L, direccionDTO)`.
- **THEN**:
  - `assertThrows(DireccionNotFoundException.class, () -> direccionService.updateDireccion(1L, direccionDTO))`
  - `assertEquals("No se encontró una dirección con el id: 1", exception.getMessage())`
  - `verify(direccionRepository, times(1)).findById(1L)`
  - `verify(direccionRepository, never()).save(any())`

### Escenario 3: Fallo - Parámetro idDireccion nulo
- **GIVEN**:
  - `idDireccion` = null
  - `direccionRepository.findById(null)` returns `Optional.empty()`
- **WHEN**:
  - Se invoca `direccionService.updateDireccion(null, direccionDTO)`.
- **THEN**:
  - `assertThrows(DireccionNotFoundException.class, () -> direccionService.updateDireccion(null, direccionDTO))`
  - `assertEquals("No se encontró una dirección con el id: null", exception.getMessage())`
  - `verify(direccionRepository, times(1)).findById(null)`
  - `verify(direccionRepository, never()).save(any())`

### Escenario 4: Fallo - Parámetro direccionDTO nulo
- **GIVEN**:
  - `idDireccion` = 1L
  - `direccionRepository.findById(1L)` returns `Optional.of(direccion)`
  - `direccionDTO` = `null`
- **WHEN**:
  - Se invoca `direccionService.updateDireccion(1L, null)`.
- **THEN**:
  - `assertThrows(NullPointerException.class, () -> direccionService.updateDireccion(1L, null))`
  - `verify(direccionRepository, times(1)).findById(1L)`
  - `verify(direccionRepository, never()).save(any())`

### Escenario 5: Fallo de persistencia
- **GIVEN**:
  - `idDireccion` = 1L
  - `direccionRepository.findById(1L)` returns `Optional.of(direccion)`
  - `direccionRepository.save(any(Direccion.class))` lanza `RuntimeException`
- **WHEN**:
  - Se invoca `direccionService.updateDireccion(1L, direccionDTO)`.
- **THEN**:
  - `assertThrows(RuntimeException.class, () -> direccionService.updateDireccion(1L, direccionDTO))`
  - `verify(direccionRepository, times(1)).findById(1L)`
  - `verify(direccionRepository, times(1)).save(any(Direccion.class))`

