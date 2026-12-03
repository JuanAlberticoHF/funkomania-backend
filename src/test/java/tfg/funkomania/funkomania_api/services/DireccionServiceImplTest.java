package tfg.funkomania.funkomania_api.services;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import tfg.funkomania.funkomania_api.dtos.direccion_dtos.DireccionDTO;
import tfg.funkomania.funkomania_api.dtos.direccion_dtos.DireccionDTOId;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.DireccionNotFoundException;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.NullEmailAutenticationException;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.UsuarioNotFoundException;
import tfg.funkomania.funkomania_api.persistence.entities.Direccion;
import tfg.funkomania.funkomania_api.persistence.entities.Usuario;
import tfg.funkomania.funkomania_api.persistence.repositories.IDireccionRepository;
import tfg.funkomania.funkomania_api.persistence.repositories.IUsuarioRepository;
import tfg.funkomania.funkomania_api.persistence.enums.RoleEnum;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Unit tests for the DireccionServiceImpl class")
class DireccionServiceImplTest {

    @Mock
    private IDireccionRepository direccionRepository;

    @Mock
    private IUsuarioRepository usuarioRepository;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private DireccionServiceImpl direccionServiceImpl;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.setContext(securityContext);
        lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Nested
    @DisplayName("Tests para getDirecciones()")
    class GetDireccionesTests {

        @Test
        @DisplayName("Escenario 1: Éxito - Se obtienen las direcciones del usuario")
        void deberiaObtenerDirecciones_CuandoExisteData() {
            // Given
            String email = "user@example.com";
            when(authentication.getName()).thenReturn(email);
            Usuario usuario = Usuario.builder()
                    .idUsuario(10L)
                    .email(email)
                    .rol(RoleEnum.CLIENTE)
                    .activo(true)
                    .build();
            when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
            
            Direccion d1 = new Direccion();
            d1.setUsuario(usuario);
            Direccion d2 = new Direccion();
            d2.setUsuario(usuario);
            
            when(direccionRepository.findDireccionsByUsuario_IdUsuario(10L))
                    .thenReturn(List.of(d1, d2));

            // When
            List<DireccionDTOId> resultado = direccionServiceImpl.getDirecciones();

            // Then
            assertNotNull(resultado);
            assertEquals(2, resultado.size());
            verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
            verify(direccionRepository, times(1)).findDireccionsByUsuario_IdUsuario(10L);
        }

        @Test
        @DisplayName("Escenario 2: Éxito - Se obtiene una lista vacía de direcciones")
        void deberiaObtenerDirecciones_CuandoListaVacia() {
            // Given
            String email = "user@example.com";
            when(authentication.getName()).thenReturn(email);
            Usuario usuario = Usuario.builder()
                    .idUsuario(10L)
                    .email(email)
                    .rol(RoleEnum.CLIENTE)
                    .activo(true)
                    .build();
            when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
            
            when(direccionRepository.findDireccionsByUsuario_IdUsuario(10L))
                    .thenReturn(new ArrayList<>());

            // When
            List<DireccionDTOId> resultado = direccionServiceImpl.getDirecciones();

            // Then
            assertNotNull(resultado);
            assertTrue(resultado.isEmpty());
            verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
            verify(direccionRepository, times(1)).findDireccionsByUsuario_IdUsuario(10L);
        }

        @Test
        @DisplayName("Escenario 3: Fallo - Autenticación nula")
        void deberiaLanzarException_CuandoAutenticacionNula() {
            // Given
            when(securityContext.getAuthentication()).thenReturn(null);

            // When & Then
            assertThrows(NullPointerException.class, () -> direccionServiceImpl.getDirecciones());
            verifyNoInteractions(usuarioRepository);
            verifyNoInteractions(direccionRepository);
        }

        @Test
        @DisplayName("Escenario 4: Fallo - Email nulo")
        void deberiaLanzarException_CuandoEmailNulo() {
            // Given
            when(authentication.getName()).thenReturn(null);

            // When & Then
            NullEmailAutenticationException exception = assertThrows(NullEmailAutenticationException.class, 
                    () -> direccionServiceImpl.getDirecciones());
            assertEquals("El email obtenido es nulo por problemas de autenticación, no se puede obtener las direcciones", exception.getMessage());
            verifyNoInteractions(usuarioRepository);
            verifyNoInteractions(direccionRepository);
        }

        @Test
        @DisplayName("Escenario 5: Fallo - Usuario no encontrado")
        void deberiaLanzarException_CuandoUsuarioNoEncontrado() {
            // Given
            String email = "unknown@example.com";
            when(authentication.getName()).thenReturn(email);
            when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.empty());

            // When & Then
            UsuarioNotFoundException exception = assertThrows(UsuarioNotFoundException.class, 
                    () -> direccionServiceImpl.getDirecciones());
            assertEquals("No se encontró un usuario con el email del usuario autenticado: " + email, exception.getMessage());
            verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
            verifyNoInteractions(direccionRepository);
        }
    }

    @Nested
    @DisplayName("Tests para addDireccion()")
    class AddDireccionTests {

        @Test
        @DisplayName("Escenario 1: Éxito - Se añade y activa la dirección correctamente")
        void deberiaAnadirDireccion_CuandoExito() {
            // Given
            DireccionDTO dto = new DireccionDTO("Calle Nueva", "20", "2", "Puerta2", "Ciudad", "Mun", "Prov", "12345", true);
            String email = "user@example.com";
            when(authentication.getName()).thenReturn(email);
            
            Usuario usuario = Usuario.builder()
                    .idUsuario(10L)
                    .email(email)
                    .rol(RoleEnum.CLIENTE)
                    .activo(true)
                    .build();
            when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
            
            Direccion direccion = new Direccion(dto);
            direccion.setUsuario(usuario);
            
            Direccion direccionNueva = new Direccion();
            direccionNueva.setId(1L);
            direccionNueva.setUsuario(usuario);
            
            when(direccionRepository.save(any(Direccion.class))).thenReturn(direccionNueva);

            doNothing().when(entityManager).flush();

            // When
            direccionServiceImpl.addDireccion(dto);

            // Then
            ArgumentCaptor<Direccion> captor = ArgumentCaptor.forClass(Direccion.class);
            verify(direccionRepository, times(1)).save(captor.capture());
            assertEquals(10L, captor.getValue().getUsuario().getIdUsuario());
            verify(direccionRepository, times(1)).activarDireccion(1L, 10L);
            verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
        }

        @Test
        @DisplayName("Escenario 2: Fallo - Autenticación nula")
        void deberiaLanzarException_CuandoAutenticacionNula() {
            // Given
            DireccionDTO dto = new DireccionDTO("Calle Nueva", "20", "2", "Puerta2", "Ciudad", "Mun", "Prov", "12345", true);
            when(securityContext.getAuthentication()).thenReturn(null);

            // When & Then
            assertThrows(NullPointerException.class, () -> direccionServiceImpl.addDireccion(dto));
            verifyNoInteractions(usuarioRepository);
            verifyNoInteractions(direccionRepository);
        }

        @Test
        @DisplayName("Escenario 3: Fallo - Email nulo")
        void deberiaLanzarException_CuandoEmailNulo() {
            // Given
            DireccionDTO dto = new DireccionDTO("Calle Nueva", "20", "2", "Puerta2", "Ciudad", "Mun", "Prov", "12345", true);
            when(authentication.getName()).thenReturn(null);

            // When & Then
            NullEmailAutenticationException exception = assertThrows(NullEmailAutenticationException.class, 
                    () -> direccionServiceImpl.addDireccion(dto));
            assertEquals("El email obtenido es nulo por problemas de autenticación, no se puede añadir la dirección", exception.getMessage());
            verifyNoInteractions(usuarioRepository);
            verifyNoInteractions(direccionRepository);
        }

        @Test
        @DisplayName("Escenario 4: Fallo - Usuario no encontrado")
        void deberiaLanzarException_CuandoUsuarioNoEncontrado() {
            // Given
            DireccionDTO dto = new DireccionDTO("Calle Nueva", "20", "2", "Puerta2", "Ciudad", "Mun", "Prov", "12345", true);
            String email = "unknown@example.com";
            when(authentication.getName()).thenReturn(email);
            when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.empty());

            // When & Then
            UsuarioNotFoundException exception = assertThrows(UsuarioNotFoundException.class, 
                    () -> direccionServiceImpl.addDireccion(dto));
            assertEquals("No se encontró un usuario con el email del usuario autenticado: " + email, exception.getMessage());
            verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
            verifyNoInteractions(direccionRepository);
        }

        @Test
        @DisplayName("Escenario 5: Fallo de persistencia - save")
        void deberiaLanzarException_CuandoFalloPersistenciaSave() {
            // Given
            DireccionDTO dto = new DireccionDTO("Calle Nueva", "20", "2", "Puerta2", "Ciudad", "Mun", "Prov", "12345", true);
            String email = "user@example.com";
            when(authentication.getName()).thenReturn(email);
            
            Usuario usuario = Usuario.builder()
                    .idUsuario(10L)
                    .email(email)
                    .rol(RoleEnum.CLIENTE)
                    .activo(true)
                    .build();
            when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
            
            when(direccionRepository.save(any(Direccion.class))).thenThrow(new RuntimeException("Save failed"));

            // When & Then
            assertThrows(RuntimeException.class, () -> direccionServiceImpl.addDireccion(dto));
            verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
            verify(direccionRepository, times(1)).save(any(Direccion.class));
            verify(direccionRepository, never()).activarDireccion(anyLong(), anyLong());
        }

        @Test
        @DisplayName("Escenario 6: Fallo de persistencia - activarDireccion")
        void deberiaLanzarException_CuandoFalloPersistenciaActivar() {
            // Given
            DireccionDTO dto = new DireccionDTO("Calle Nueva", "20", "2", "Puerta2", "Ciudad", "Mun", "Prov", "12345", true);
            String email = "user@example.com";
            when(authentication.getName()).thenReturn(email);
            
            Usuario usuario = Usuario.builder()
                    .idUsuario(10L)
                    .email(email)
                    .rol(RoleEnum.CLIENTE)
                    .activo(true)
                    .build();
            when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
            
            Direccion direccionNueva = new Direccion();
            direccionNueva.setId(1L);
            direccionNueva.setUsuario(usuario);
            
            when(direccionRepository.save(any(Direccion.class))).thenReturn(direccionNueva);
            doThrow(new RuntimeException("Activar failed"))
                    .when(direccionRepository)
                    .activarDireccion(anyLong(), anyLong());

            // When & Then
            assertThrows(RuntimeException.class, () -> direccionServiceImpl.addDireccion(dto));
            verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
            verify(direccionRepository, times(1)).save(any(Direccion.class));
            verify(direccionRepository, times(1)).activarDireccion(1L, 10L);
        }
    }

    @Nested
    @DisplayName("Tests para updateDireccion()")
    class UpdateDireccionTests {

        @Test
        @DisplayName("Escenario 1: Éxito - Se actualiza la dirección correctamente")
        void deberiaActualizarDireccion_CuandoExito() {
            // Given
            Long idDireccion = 1L;
            DireccionDTO dto = new DireccionDTO("Calle Nueva", "20", "2", "Puerta2", "Ciudad", "Mun", "Prov", "12345", true);
            Direccion direccion = new Direccion();
            direccion.setId(idDireccion);
            direccion.setCalle("Calle Antigua");
            
            when(direccionRepository.findById(idDireccion)).thenReturn(Optional.of(direccion));

            // When
            direccionServiceImpl.updateDireccion(idDireccion, dto);

            // Then
            verify(direccionRepository, times(1)).findById(idDireccion);
            verify(direccionRepository, times(1)).save(direccion);
            assertEquals("Calle Nueva", direccion.getCalle());
            assertEquals("20", direccion.getNumero());
            assertEquals("2", direccion.getPiso());
            assertEquals("Puerta2", direccion.getPuerta());
            assertEquals("Ciudad", direccion.getCiudad());
            assertEquals("Mun", direccion.getMunicipio());
            assertEquals("Prov", direccion.getProvincia());
            assertEquals("12345", direccion.getCodigoPostal());
            assertTrue(direccion.getActivo());
        }

        @Test
        @DisplayName("Escenario 2: Fallo - No existe la dirección")
        void deberiaLanzarException_CuandoDireccionNoExiste() {
            // Given
            Long idDireccion = 1L;
            DireccionDTO dto = new DireccionDTO("Calle Nueva", "20", "2", "Puerta2", "Ciudad", "Mun", "Prov", "12345", true);
            when(direccionRepository.findById(idDireccion)).thenReturn(Optional.empty());

            // When & Then
            DireccionNotFoundException exception = assertThrows(DireccionNotFoundException.class, 
                    () -> direccionServiceImpl.updateDireccion(idDireccion, dto));
            assertEquals("No se encontró una dirección con el id: 1", exception.getMessage());
            verify(direccionRepository, times(1)).findById(idDireccion);
            verify(direccionRepository, never()).save(any());
        }

        @Test
        @DisplayName("Escenario 3: Fallo - Parámetro idDireccion nulo")
        void deberiaLanzarException_CuandoIdDireccionNulo() {
            // Given
            DireccionDTO dto = new DireccionDTO("Calle Nueva", "20", "2", "Puerta2", "Ciudad", "Mun", "Prov", "12345", true);
            when(direccionRepository.findById(null)).thenReturn(Optional.empty());

            // When & Then
            DireccionNotFoundException exception = assertThrows(DireccionNotFoundException.class, 
                    () -> direccionServiceImpl.updateDireccion(null, dto));
            assertEquals("No se encontró una dirección con el id: null", exception.getMessage());
            verify(direccionRepository, times(1)).findById(null);
            verify(direccionRepository, never()).save(any());
        }

        @Test
        @DisplayName("Escenario 4: Fallo - Parámetro direccionDTO nulo")
        void deberiaLanzarException_CuandoDtoNulo() {
            // Given
            Long idDireccion = 1L;
            Direccion direccion = new Direccion();
            direccion.setId(idDireccion);
            when(direccionRepository.findById(idDireccion)).thenReturn(Optional.of(direccion));

            // When & Then
            assertThrows(NullPointerException.class, () -> direccionServiceImpl.updateDireccion(idDireccion, null));
            verify(direccionRepository, times(1)).findById(idDireccion);
            verify(direccionRepository, never()).save(any());
        }

        @Test
        @DisplayName("Escenario 5: Fallo de persistencia")
        void deberiaLanzarException_CuandoFalloPersistenciaUpdate() {
            // Given
            Long idDireccion = 1L;
            DireccionDTO dto = new DireccionDTO("Calle Nueva", "20", "2", "Puerta2", "Ciudad", "Mun", "Prov", "12345", true);
            Direccion direccion = new Direccion();
            direccion.setId(idDireccion);
            
            when(direccionRepository.findById(idDireccion)).thenReturn(Optional.of(direccion));
            when(direccionRepository.save(any(Direccion.class))).thenThrow(new RuntimeException("Update failed"));

            // When & Then
            assertThrows(RuntimeException.class, () -> direccionServiceImpl.updateDireccion(idDireccion, dto));
            verify(direccionRepository, times(1)).findById(idDireccion);
            verify(direccionRepository, times(1)).save(any(Direccion.class));
        }
    }

    @Nested
    @DisplayName("Tests para activarDireccion()")
    class ActivarDireccionTests {

        @Test
        @DisplayName("Escenario 1: Éxito - Se activa la dirección correctamente")
        void deberiaActivarDireccion_CuandoExito() {
            // Given
            Long idDireccion = 1L;
            String email = "user@example.com";
            when(authentication.getName()).thenReturn(email);
            
            Usuario usuario = Usuario.builder()
                    .idUsuario(10L)
                    .email(email)
                    .rol(RoleEnum.CLIENTE)
                    .activo(true)
                    .build();
            when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
            
            when(direccionRepository.existsDireccionById(idDireccion)).thenReturn(true);

            // When
            direccionServiceImpl.activarDireccion(idDireccion);

            // Then
            verify(direccionRepository, times(1)).existsDireccionById(idDireccion);
            verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
            verify(direccionRepository, times(1)).activarDireccion(idDireccion, 10L);
        }

        @Test
        @DisplayName("Escenario 2: Fallo - No existe la dirección")
        void deberiaLanzarException_CuandoDireccionNoExiste() {
            // Given
            Long idDireccion = 1L;
            when(direccionRepository.existsDireccionById(idDireccion)).thenReturn(false);

            // When & Then
            DireccionNotFoundException exception = assertThrows(DireccionNotFoundException.class, 
                    () -> direccionServiceImpl.activarDireccion(idDireccion));
            assertEquals("No se encontró una dirección con el id: 1", exception.getMessage());
            verify(direccionRepository, times(1)).existsDireccionById(idDireccion);
            verifyNoInteractions(usuarioRepository);
            verify(direccionRepository, never()).activarDireccion(anyLong(), anyLong());
        }

        @Test
        @DisplayName("Escenario 3: Fallo - Autenticación nula")
        void deberiaLanzarException_CuandoAutenticacionNula() {
            // Given
            Long idDireccion = 1L;
            when(direccionRepository.existsDireccionById(idDireccion)).thenReturn(true);
            when(securityContext.getAuthentication()).thenReturn(null);

            // When & Then
            assertThrows(NullPointerException.class, () -> direccionServiceImpl.activarDireccion(idDireccion));
            verify(direccionRepository, times(1)).existsDireccionById(idDireccion);
            verifyNoInteractions(usuarioRepository);
            verify(direccionRepository, never()).activarDireccion(anyLong(), anyLong());
        }

        @Test
        @DisplayName("Escenario 4: Fallo - Email nulo")
        void deberiaLanzarException_CuandoEmailNulo() {
            // Given
            Long idDireccion = 1L;
            when(direccionRepository.existsDireccionById(idDireccion)).thenReturn(true);
            when(authentication.getName()).thenReturn(null);

            // When & Then
            NullEmailAutenticationException exception = assertThrows(NullEmailAutenticationException.class, 
                    () -> direccionServiceImpl.activarDireccion(idDireccion));
            assertEquals("El email obtenido es nulo por problemas de autenticación, no se puede activar la dirección", exception.getMessage());
            verify(direccionRepository, times(1)).existsDireccionById(idDireccion);
            verifyNoInteractions(usuarioRepository);
            verify(direccionRepository, never()).activarDireccion(anyLong(), anyLong());
        }

        @Test
        @DisplayName("Escenario 5: Fallo - Usuario no encontrado")
        void deberiaLanzarException_CuandoUsuarioNoEncontrado() {
            // Given
            Long idDireccion = 1L;
            String email = "unknown@example.com";
            when(direccionRepository.existsDireccionById(idDireccion)).thenReturn(true);
            when(authentication.getName()).thenReturn(email);
            when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.empty());

            // When & Then
            UsuarioNotFoundException exception = assertThrows(UsuarioNotFoundException.class, 
                    () -> direccionServiceImpl.activarDireccion(idDireccion));
            assertEquals("No se encontró un usuario con el email del usuario autenticado: " + email, exception.getMessage());
            verify(direccionRepository, times(1)).existsDireccionById(idDireccion);
            verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
            verify(direccionRepository, never()).activarDireccion(anyLong(), anyLong());
        }

        @Test
        @DisplayName("Escenario 6: Fallo - Id de dirección nulo")
        void deberiaLanzarException_CuandoIdDireccionNulo() {
            // Given
            when(direccionRepository.existsDireccionById(null)).thenReturn(false);

            // When & Then
            DireccionNotFoundException exception = assertThrows(DireccionNotFoundException.class, 
                    () -> direccionServiceImpl.activarDireccion(null));
            assertEquals("No se encontró una dirección con el id: null", exception.getMessage());
            verify(direccionRepository, times(1)).existsDireccionById(null);
            verifyNoInteractions(usuarioRepository);
            verify(direccionRepository, never()).activarDireccion(anyLong(), anyLong());
        }

        @Test
        @DisplayName("Escenario 7: Fallo de persistencia")
        void deberiaLanzarException_CuandoFalloPersistenciaActivar() {
            // Given
            Long idDireccion = 1L;
            String email = "user@example.com";
            when(direccionRepository.existsDireccionById(idDireccion)).thenReturn(true);
            when(authentication.getName()).thenReturn(email);
            
            Usuario usuario = Usuario.builder()
                    .idUsuario(10L)
                    .email(email)
                    .rol(RoleEnum.CLIENTE)
                    .activo(true)
                    .build();
            when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
            
            Direccion direccionNueva = new Direccion();
            direccionNueva.setId(1L);
            direccionNueva.setUsuario(usuario);

            doThrow(new RuntimeException("Activar failed"))
                    .when(direccionRepository)
                    .activarDireccion(anyLong(), anyLong());

            // When & Then
            assertThrows(RuntimeException.class, () -> direccionServiceImpl.activarDireccion(idDireccion));
            verify(direccionRepository, times(1)).existsDireccionById(idDireccion);
            verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
            verify(direccionRepository, times(1)).activarDireccion(idDireccion, 10L);
        }
    }
}
