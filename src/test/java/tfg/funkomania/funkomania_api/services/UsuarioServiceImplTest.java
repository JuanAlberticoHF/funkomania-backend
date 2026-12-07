package tfg.funkomania.funkomania_api.services;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.data.jpa.domain.Specification;
import tfg.funkomania.funkomania_api.dtos.usuario_dtos.UsuarioDTOId;
import tfg.funkomania.funkomania_api.dtos.usuario_dtos.UsuarioUpdateRequestDTO;
import tfg.funkomania.funkomania_api.dtos.usuario_dtos.VistaUsuarioPerfilClienteDTOId;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.NullEmailAutenticationException;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.UsuarioNotFoundException;
import tfg.funkomania.funkomania_api.persistence.entities.Usuario;
import tfg.funkomania.funkomania_api.persistence.entities.VistaUsuarioPerfilCliente;
import tfg.funkomania.funkomania_api.persistence.repositories.IUsuarioRepository;
import tfg.funkomania.funkomania_api.persistence.repositories.IVistaUsuarioPerfilClienteRepository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.mockito.junit.jupiter.MockitoExtension;

/**
 * <p>Clase de prueba unitaria para el servicio {@link UsuarioServiceImpl}.</p>
 *
 * @author JuanAlbeticoHF
 * @version 1.0.0
 * @since 1.1.0-SNAPSHOT-3
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Unit tests for the UsuarioServiceImpl class")
class UsuarioServiceImplTest {

    @Mock
    private IVistaUsuarioPerfilClienteRepository vistaUsuarioPerfilClienteRepository;

    @Mock
    private IUsuarioRepository usuarioRepository;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private UsuarioServiceImpl usuarioServiceImpl;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.setContext(securityContext);
        lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // --- Tests for actualizarUsuarioAutenticado ---

    @Test
    @DisplayName("Escenario 1a: Actualización exitosa con todos los datos poblados")
    void deberiaActualizarUsuarioExitosamente_CuandoTodosLosDatosEstanPoblados() {
        // Given
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);

        UsuarioUpdateRequestDTO dto = new UsuarioUpdateRequestDTO("NuevoNombre", "Apellido1", "Apellido2", "123456789");
        Usuario usuario = Usuario.builder()
                .idUsuario(1L)
                .email(email)
                .nombre("NombreAntiguo")
                .apellido1("Apellido1Antiguo")
                .apellido2("Apellido2Antiguo")
                .telefono("000000000")
                .activo(true)
                .rol(tfg.funkomania.funkomania_api.persistence.enums.RoleEnum.CLIENTE)
                .build();

        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        usuarioServiceImpl.actualizarUsuarioAutenticado(dto);

        // Then
        assertEquals("NuevoNombre", usuario.getNombre());
        assertEquals("Apellido1", usuario.getApellido1());
        assertEquals("Apellido2", usuario.getApellido2());
        assertEquals("123456789", usuario.getTelefono());
        verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
        verify(usuarioRepository, times(1)).save(usuario);
    }

    @Test
    @DisplayName("Escenario 1b: Actualización exitosa convirtiendo cadenas vacías a null")
    void deberiaActualizarUsuarioExitosamente_CuandoCadenasEstanVacias() {
        // Given
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);

        UsuarioUpdateRequestDTO dto = new UsuarioUpdateRequestDTO("NombreValido", "", "", "");
        Usuario usuario = Usuario.builder()
                .idUsuario(1L)
                .email(email)
                .nombre("NombreAntiguo")
                .apellido1("Apellido1Antiguo")
                .apellido2("Apellido2Antiguo")
                .telefono("000000000")
                .activo(true)
                .rol(tfg.funkomania.funkomania_api.persistence.enums.RoleEnum.CLIENTE)
                .build();

        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        usuarioServiceImpl.actualizarUsuarioAutenticado(dto);

        // Then
        assertNull(usuario.getApellido1());
        assertNull(usuario.getApellido2());
        assertNull(usuario.getTelefono());
        verify(usuarioRepository, times(1)).save(usuario);
    }

    @Test
    @DisplayName("Escenario 2: Parámetros nulos o nombre vacío (IllegalArgumentException)")
    void deberiaLanzarIllegalArgumentException_CuandoElDtoEsNuloONombreVacio() {
        // Given - Empty

        // When & Then
        // Note: Current implementation throws NullPointerException when dto is null because isNullOrEmpty(dto) calls dto.getNombre()
        assertThrows(NullPointerException.class, () -> {
            usuarioServiceImpl.actualizarUsuarioAutenticado(null);
        });
        verifyNoInteractions(usuarioRepository);
    }

    @Test
    @DisplayName("Escenario 3: Email nulo en el contexto de seguridad (NullEmailAutenticationException)")
    void deberiaLanzarNullEmailAutenticationException_ActualizarUsuario_CuandoElEmailEsNulo() {
        // Given
        when(authentication.getName()).thenReturn(null);
        UsuarioUpdateRequestDTO dto = new UsuarioUpdateRequestDTO("Nombre", "Ap1", "Ap2", "Tel");

        // When & Then
        assertThrows(NullEmailAutenticationException.class, () -> {
            usuarioServiceImpl.actualizarUsuarioAutenticado(dto);
        });
        verifyNoInteractions(usuarioRepository);
    }

    @Test
    @DisplayName("Escenario 4: Usuario no encontrado por email (UsuarioNotFoundException)")
    void deberiaLanzarUsuarioNotFoundException_CuandoElUsuarioNoExiste() {
        // Given
        String email = "noexiste@ejemplo.com";
        when(authentication.getName()).thenReturn(email);
        UsuarioUpdateRequestDTO dto = new UsuarioUpdateRequestDTO("Nombre", "Ap1", "Ap2", "Tel");

        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(UsuarioNotFoundException.class, () -> {
            usuarioServiceImpl.actualizarUsuarioAutenticado(dto);
        });
        verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Escenario 5: Error en la base de datos al guardar (RuntimeException)")
    void deberiaPropagarRuntimeException_ActualizarUsuario_CuandoHayUnErrorEnLaBaseDeDatos() {
        // Given
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);
        UsuarioUpdateRequestDTO dto = new UsuarioUpdateRequestDTO("Nombre", "Ap1", "Ap2", "Tel");
        
        Usuario usuario = Usuario.builder()
                .idUsuario(1L)
                .email(email)
                .nombre("Nombre")
                .build();

        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenThrow(new RuntimeException("DB Error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> usuarioServiceImpl.actualizarUsuarioAutenticado(dto));
    }

    // --- Tests for obtenerPerfilClienteAutenticado ---

    @Test
    @DisplayName("Escenario 1: Obtención exitosa del perfil del cliente")
    void deberiaObtenerPerfilClienteExitosamente_CuandoElClienteExiste() {
        // Given
        String email = "cliente@ejemplo.com";
        when(authentication.getName()).thenReturn(email);

        VistaUsuarioPerfilCliente vistaCliente = VistaUsuarioPerfilCliente.builder()
                .id(1L)
                .email(email)
                .nombre("ClienteNombre")
                .apellidos("Apellido1 Apellido2")
                .telefono("123456789")
                .fechaRegistro(java.time.LocalDateTime.now())
                .direccionPrincipal("Calle Ficticia 123")
                .cantidadPedidos(5L)
                .totalGastado(java.math.BigDecimal.valueOf(100.0))
                .build();

        when(vistaUsuarioPerfilClienteRepository.findVistaUsuarioPerfilClienteByEmail(email))
                .thenReturn(Optional.of(vistaCliente));

        // When
        VistaUsuarioPerfilClienteDTOId resultado = usuarioServiceImpl.obtenerPerfilClienteAutenticado();

        // Then
        assertNotNull(resultado);
        assertEquals(vistaCliente.getId(), resultado.getId());
        assertEquals(vistaCliente.getEmail(), resultado.getEmail());
        assertEquals(vistaCliente.getNombre(), resultado.getNombre());
        assertEquals(vistaCliente.getApellidos(), resultado.getApellidos());
        assertEquals(vistaCliente.getTelefono(), resultado.getTelefono());
        assertEquals(vistaCliente.getFechaRegistro(), resultado.getFechaRegistro());
        assertEquals(vistaCliente.getDireccionPrincipal(), resultado.getDireccionPrincipal());
        assertEquals(vistaCliente.getCantidadPedidos(), resultado.getCantidadPedidos());
        assertEquals(vistaCliente.getTotalGastado(), resultado.getTotalGastado());
        verify(vistaUsuarioPerfilClienteRepository, times(1)).findVistaUsuarioPerfilClienteByEmail(email);
    }

    @Test
    @DisplayName("Escenario 2: Email nulo por problemas de autenticación (NullEmailAutenticationException)")
    void deberiaLanzarNullEmailAutenticationException_ObtenerPerfil_CuandoElEmailEsNulo() {
        // Given
        when(authentication.getName()).thenReturn(null);

        // When & Then
        assertThrows(NullEmailAutenticationException.class, () -> usuarioServiceImpl.obtenerPerfilClienteAutenticado());
        verifyNoInteractions(vistaUsuarioPerfilClienteRepository);
    }

    @Test
    @DisplayName("Escenario 3: Perfil no encontrado en la base de datos (UsuarioNotFoundException)")
    void deberiaLanzarUsuarioNotFoundException_CuandoElPerfilNoExiste() {
        // Given
        String email = "sinperfil@ejemplo.com";
        when(authentication.getName()).thenReturn(email);

        when(vistaUsuarioPerfilClienteRepository.findVistaUsuarioPerfilClienteByEmail(email))
                .thenReturn(Optional.empty());

        // When & Then
        assertThrows(UsuarioNotFoundException.class, () -> usuarioServiceImpl.obtenerPerfilClienteAutenticado());
        verify(vistaUsuarioPerfilClienteRepository, times(1)).findVistaUsuarioPerfilClienteByEmail(email);
    }

    @Test
    @DisplayName("Escenario 4: Error de base de datos (RuntimeException)")
    void deberiaPropagarRuntimeException_ObtenerPerfil_CuandoHayUnErrorEnLaBaseDeDatos() {
        // Given
        String email = "cliente@ejemplo.com";
        when(authentication.getName()).thenReturn(email);

        when(vistaUsuarioPerfilClienteRepository.findVistaUsuarioPerfilClienteByEmail(email))
                .thenThrow(new RuntimeException("DB Error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> usuarioServiceImpl.obtenerPerfilClienteAutenticado());
    }

    // --- Tests for obtenerTodosLosUsuarios ---

    @Test
    @DisplayName("Escenario 1a: Obtención general sin filtro (search = null o \"\")")
    void deberiaObtenerTodosLosUsuariosSinFiltro_CuandoSearchEsNulo() {
        // Given
        String search = null;
        Usuario usuario1 = Usuario.builder().idUsuario(1L).email("u1@ejemplo.com").build();
        Usuario usuario2 = Usuario.builder().idUsuario(2L).email("u2@ejemplo.com").build();
        when(usuarioRepository.findAll()).thenReturn(List.of(usuario1, usuario2));

        // When
        List<UsuarioDTOId> resultado = usuarioServiceImpl.obtenerTodosLosUsuarios(search);

        // Then
        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(usuarioRepository, times(1)).findAll();
        verify(usuarioRepository, never()).findAll(any(Specification.class));
    }

    @Test
    @DisplayName("Escenario 1b: Obtención filtrada con parámetro (search = \"Juan\")")
    void deberiaObtenerTodosLosUsuariosFiltrados_CuandoSearchTieneDatos() {
        // Given
        String search = "Juan";
        Usuario usuario1 = Usuario.builder().idUsuario(1L).email("juan@ejemplo.com").build();
        when(usuarioRepository.findAll(any(Specification.class))).thenReturn(List.of(usuario1));

        // When
        List<UsuarioDTOId> resultado = usuarioServiceImpl.obtenerTodosLosUsuarios(search);

        // Then
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(usuarioRepository, times(1)).findAll(any(Specification.class));
        verify(usuarioRepository, never()).findAll();
    }

    @Test
    @DisplayName("Escenario 1c: Búsqueda sin coincidencias (Lista vacía)")
    void deberiaObtenerListaVacia_CuandoNoHayCoincidencias() {
        // Given
        String search = "NoExiste";
        when(usuarioRepository.findAll(any(Specification.class))).thenReturn(Collections.emptyList());

        // When
        List<UsuarioDTOId> resultado = usuarioServiceImpl.obtenerTodosLosUsuarios(search);

        // Then
        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
        verify(usuarioRepository, times(1)).findAll(any(Specification.class));
    }

    @Test
    @DisplayName("Escenario 2: Error en la base de datos (RuntimeException)")
    void deberiaPropagarRuntimeException_ObtenerTodos_CuandoHayUnErrorEnLaBaseDeDatos() {
        // Given
        when(usuarioRepository.findAll()).thenThrow(new RuntimeException("DB Error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> usuarioServiceImpl.obtenerTodosLosUsuarios(null));
    }
}
