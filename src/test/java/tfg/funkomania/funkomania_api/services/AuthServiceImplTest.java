package tfg.funkomania.funkomania_api.services;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import tfg.funkomania.funkomania_api.dtos.security_dtos.*;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.*;
import tfg.funkomania.funkomania_api.persistence.entities.Usuario;
import tfg.funkomania.funkomania_api.persistence.enums.*;
import tfg.funkomania.funkomania_api.persistence.repositories.IUsuarioRepository;
import tfg.funkomania.funkomania_api.utils.JwtUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * <p>Clase de prueba unitaria para el servicio {@link AuthServiceImpl}.</p>
 *
 * @author JuanAlbeticoHF
 * @version 1.0.1
 * @since 1.1.0-SNAPSHOT-3
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Unit tests for the AuthServiceImpl class")
class AuthServiceImplTest {

    @Mock
    private IUsuarioRepository IUsuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private NotificacionServiceImpl notificacionServiceImpl;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.setContext(securityContext);
        lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // --- Tests for existsUsuarioByEmail ---

    @Test
    @DisplayName("Escenario 1: El email existe en la base de datos.")
    void deberiaRetornarTrue_CuandoElEmailExiste() {
        // Given
        String email = "usuario@ejemplo.com";
        when(IUsuarioRepository.existsByEmail(email)).thenReturn(true);

        // When
        boolean result = authService.existsUsuarioByEmail(email);

        // Then
        assertTrue(result);
        verify(IUsuarioRepository, times(1)).existsByEmail(email);
    }

    @Test
    @DisplayName("Escenario 2: El email no existe en la base de datos.")
    void deberiaRetornarFalse_CuandoElEmailNoExiste() {
        // Given
        String email = "usuario2@ejemplo.com";
        when(IUsuarioRepository.existsByEmail(email)).thenReturn(false);

        // When
        boolean result = authService.existsUsuarioByEmail(email);

        // Then
        assertFalse(result);
        verify(IUsuarioRepository, times(1)).existsByEmail(email);
    }

    @Test
    @DisplayName("Escenario 3: Manejo de entrada nula o vacía (devuelve false).")
    void deberiaRetornarFalse_CuandoElEmailEsNuloOVacio() {
        // Given
        String email = null;
        when(IUsuarioRepository.existsByEmail(any())).thenReturn(false);

        // When
        boolean result = authService.existsUsuarioByEmail(email);

        // Then
        assertFalse(result);
        verify(IUsuarioRepository, times(1)).existsByEmail(any());
    }

    @Test
    @DisplayName("Escenario 4: Manejo de entrada nula o vacía (lanzar excepción).")
    void deberiaLanzarRuntimeException_CuandoElRepositorioFallaEnExists() {
        // Given
        String email = "any@ejemplo.com";
        when(IUsuarioRepository.existsByEmail(any())).thenThrow(new RuntimeException("DB Error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> authService.existsUsuarioByEmail(email));
        verify(IUsuarioRepository, times(1)).existsByEmail(any());
    }

    // --- Tests for register ---

    @Test
    @DisplayName("Escenario 1: Repositorio simula retornar el usuario con el ID generado.")
    void deberiaRegistrarUsuarioExitosamente_CuandoLosDatosSonValidos() {
        // Given
        Usuario usuario = Usuario.builder()
                .email("nuevo@ejemplo.com")
                .nombre("Nuevo Usuario")
                .password("password123")
                .build();
        
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        when(IUsuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Usuario result = authService.register(usuario);

        // Then
        assertNotNull(result);
        assertEquals("hashedPassword", result.getPassword());
        assertEquals(RoleEnum.CLIENTE, result.getRol());
        assertTrue(result.isActivo());
        assertNotNull(result.getFechaRegistro());
        verify(IUsuarioRepository, times(1)).existsByEmail(usuario.getEmail());
        verify(IUsuarioRepository, times(1)).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Escenario 2: Repositorio simula que el email existe (UsuarioAlreadyExistsException).")
    void deberiaLanzarUsuarioAlreadyExistsException_CuandoElEmailYaExiste() {
        // Given
        Usuario usuario = Usuario.builder()
                .email("ya_existe@ejemplo.com")
                .nombre("Usuario Existente")
                .build();
        
        when(IUsuarioRepository.existsByEmail(usuario.getEmail())).thenReturn(true);

        // When & Then
        assertThrows(UsuarioAlreadyExistsException.class, () -> authService.register(usuario));
        verify(IUsuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Escenario 3: Repositorio lanza RuntimeException.")
    void deberiaLanzarRuntimeException_CuandoElRepositorioFallaAlGuardar() {
        // Given
        Usuario usuario = Usuario.builder()
                .email("error@ejemplo.com")
                .nombre("Usuario Error")
                .build();
        
        when(IUsuarioRepository.existsByEmail(any())).thenReturn(false);
        when(IUsuarioRepository.save(any(Usuario.class))).thenThrow(new RuntimeException("DB Error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> authService.register(usuario));
    }

    // --- Tests for login ---

    @Test
    @DisplayName("Escenario 1a: Credenciales correctas & Primer Login (con notificación de bienvenida).")
    void deberiaRetornarTokenYEnviarNotificacion_CuandoEsElPrimerLogin() {
        // Given
        LoginRequest loginRequest = new LoginRequest("usuario@ejemplo.com", "password123");
        Usuario usuario = Usuario.builder()
                .idUsuario(1L)
                .email("usuario@ejemplo.com")
                .nombre("Usuario Real")
                .rol(RoleEnum.CLIENTE)
                .ultimoLogin(null)
                .build();

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(mock(Authentication.class));
        when(IUsuarioRepository.findUsuarioByEmail(loginRequest.username())).thenReturn(Optional.of(usuario));
        when(jwtUtils.generateAccessToken(usuario.getEmail())).thenReturn("token_jwt_generado");
        
        // When
        TokenResponse result = authService.login(loginRequest);

        // Then
        assertNotNull(result);
        assertEquals("token_jwt_generado", result.token());
        assertEquals(usuario.getEmail(), result.username());
        verify(notificacionServiceImpl, times(1)).generarNotificacion(eq(usuario.getIdUsuario()), eq(TipoNotificacionEnum.BIENVENIDA));
        verify(IUsuarioRepository, times(1)).save(usuario);
    }

    @Test
    @DisplayName("Escenario 1b: Credenciales correctas & Login recurrente (sin notificación).")
    void deberiaRetornarTokenSinEnviarNotificacion_CuandoEsUnLoginRecurrente() {
        // Given
        LoginRequest loginRequest = new LoginRequest("usuario@ejemplo.com", "password123");
        Usuario usuario = Usuario.builder()
                .idUsuario(1L)
                .email("usuario@ejemplo.com")
                .nombre("Usuario Real")
                .rol(RoleEnum.CLIENTE)
                .ultimoLogin(LocalDateTime.now().minusDays(1))
                .build();

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(mock(Authentication.class));
        when(IUsuarioRepository.findUsuarioByEmail(loginRequest.username())).thenReturn(Optional.of(usuario));
        when(jwtUtils.generateAccessToken(usuario.getEmail())).thenReturn("token_jwt_generado");

        // When
        TokenResponse result = authService.login(loginRequest);

        // Then
        assertNotNull(result);
        verify(notificacionServiceImpl, never()).generarNotificacion(anyLong(), any());
        verify(IUsuarioRepository, times(1)).save(usuario);
    }

    @Test
    @DisplayName("Escenario 2: Credenciales incorrectas (AutenticacionFallidaException).")
    void deberiaLanzarAutenticacionFallidaException_CuandoLasCredencialesSonInvalidas() {
        // Given
        LoginRequest loginRequest = new LoginRequest("usuario_invalido", "password_invalido");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        // When & Then
        assertThrows(AutenticacionFallidaException.class, () -> authService.login(loginRequest));
        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(IUsuarioRepository, never()).findUsuarioByEmail(anyString());
        verifyNoInteractions(jwtUtils);
        verifyNoInteractions(notificacionServiceImpl);
    }

    @Test
    @DisplayName("Escenario 3: Autenticación correcta + usuario no encontrado (UsuarioNotFoundException).")
    void deberiaLanzarUsuarioNotFoundException_CuandoElUsuarioNoExiste() {
        // Given
        LoginRequest loginRequest = new LoginRequest("usuario_no_existe", "password123");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(mock(Authentication.class));
        when(IUsuarioRepository.findUsuarioByEmail(loginRequest.username())).thenReturn(Optional.empty());

        // When & Then
        assertThrows(UsuarioNotFoundException.class, () -> authService.login(loginRequest));
        verify(IUsuarioRepository, times(1)).findUsuarioByEmail(loginRequest.username());
        verifyNoInteractions(jwtUtils);
        verifyNoInteractions(notificacionServiceImpl);
        verify(IUsuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("Escenario 4a: Error base de datos (fallo lectura) (RuntimeException).")
    void deberiaLanzarRuntimeException_CuandoFallaLaLecturaDeBaseDeDatos() {
        // Given
        LoginRequest loginRequest = new LoginRequest("usuario@ejemplo.com", "password123");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(mock(Authentication.class));
        when(IUsuarioRepository.findUsuarioByEmail(loginRequest.username())).thenThrow(new RuntimeException("DB Error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> authService.login(loginRequest));
        verify(IUsuarioRepository, times(1)).findUsuarioByEmail(loginRequest.username());
        verifyNoInteractions(jwtUtils);
        verifyNoInteractions(notificacionServiceImpl);
        verify(IUsuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("Escenario 4b: Error base de datos (fallo escritura) (RuntimeException).")
    void deberiaLanzarRuntimeException_CuandoFallaLaEscrituraDeBaseDeDatos() {
        // Given
        LoginRequest loginRequest = new LoginRequest("usuario@ejemplo.com", "password123");
        Usuario usuario = Usuario.builder()
                .idUsuario(1L)
                .email("usuario@ejemplo.com")
                .nombre("Usuario Real")
                .rol(RoleEnum.CLIENTE)
                .ultimoLogin(null)
                .build();

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(mock(Authentication.class));
        when(IUsuarioRepository.findUsuarioByEmail(loginRequest.username())).thenReturn(Optional.of(usuario));
        when(jwtUtils.generateAccessToken(usuario.getEmail())).thenReturn("token_jwt_generado");
        when(IUsuarioRepository.save(any(Usuario.class))).thenThrow(new RuntimeException("DB Error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> authService.login(loginRequest));
        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(IUsuarioRepository, times(1)).findUsuarioByEmail(loginRequest.username());
        verify(jwtUtils, times(1)).generateAccessToken(usuario.getEmail());
        verify(notificacionServiceImpl, times(1)).generarNotificacion(eq(usuario.getIdUsuario()), eq(TipoNotificacionEnum.BIENVENIDA));
        verify(IUsuarioRepository, times(1)).save(any(Usuario.class));
    }
}
