package tfg.funkomania.funkomania_api.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import tfg.funkomania.funkomania_api.dtos.notificacion_dtos.VistaNotificacionUsuarioDTOId;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.*;
import tfg.funkomania.funkomania_api.persistence.entities.Notificacion;
import tfg.funkomania.funkomania_api.persistence.entities.Usuario;
import tfg.funkomania.funkomania_api.persistence.entities.VistaNotificacionesUsuarios;
import tfg.funkomania.funkomania_api.persistence.enums.EstadoNotificacionEnum;
import tfg.funkomania.funkomania_api.persistence.enums.TipoNotificacionEnum;
import tfg.funkomania.funkomania_api.persistence.repositories.INotificacionRepository;
import tfg.funkomania.funkomania_api.persistence.repositories.IUsuarioRepository;
import tfg.funkomania.funkomania_api.persistence.repositories.IVistaNotificacionesUsuarioRepository;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificacionServiceTest {

    @Mock
    private INotificacionRepository notificacionRepository;

    @Mock
    private IVistaNotificacionesUsuarioRepository vistaNotificacionesUsuarioRepository;

    @Mock
    private IUsuarioRepository usuarioRepository;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private NotificacionServiceImpl notificacionService;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.setContext(securityContext);
        lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
    }

    // --- Tests for obtenerTodasLasNotificacionesDelUsuario ---

    @Test
    @DisplayName("Escenario 1a: Obtención exitosa con notificaciones (Lista con Datos)")
    void obtenerTodasLasNotificacionesDelUsuario_SuccessWithData() {
        // Given
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);
        
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(10L);
        
        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        
        List<VistaNotificacionesUsuarios> mockData = List.of(
            VistaNotificacionesUsuarios.builder()
                    .idNotificacion(1L)
                    .idUsuario(10L)
                    .tipoNotificacion(TipoNotificacionEnum.BIENVENIDA)
                    .estadoNotificacion(EstadoNotificacionEnum.ENVIADA)
                    .mensaje("Notificación 1")
                    .build(),
            VistaNotificacionesUsuarios.builder()
                    .idNotificacion(2L)
                    .idUsuario(10L)
                    .tipoNotificacion(TipoNotificacionEnum.BIENVENIDA)
                    .estadoNotificacion(EstadoNotificacionEnum.ENVIADA)
                    .mensaje("Notificación 2")
                    .build()
        );
        when(vistaNotificacionesUsuarioRepository.findVistaNotificacionesUsuariosByIdUsuario(10L)).thenReturn(mockData);

        // When
        List<VistaNotificacionUsuarioDTOId> result = notificacionService.obtenerTodasLasNotificacionesDelUsuario();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
        verify(vistaNotificacionesUsuarioRepository, times(1)).findVistaNotificacionesUsuariosByIdUsuario(10L);
    }

    @Test
    @DisplayName("Escenario 1b: Obtención exitosa sin notificaciones (Lista Vacía)")
    void obtenerTodasLasNotificacionesDelUsuario_SuccessEmpty() {
        // Given
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);
        
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(10L);
        
        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        when(vistaNotificacionesUsuarioRepository.findVistaNotificacionesUsuariosByIdUsuario(10L)).thenReturn(Collections.emptyList());

        // When
        List<VistaNotificacionUsuarioDTOId> result = notificacionService.obtenerTodasLasNotificacionesDelUsuario();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Escenario 2: Email nulo en el contexto de seguridad (NullEmailAutenticationException)")
    void obtenerTodasLasNotificacionesDelUsuario_NullEmail() {
        // Given
        when(authentication.getName()).thenReturn(null);

        // When & Then
        assertThrows(NullEmailAutenticationException.class, () -> notificacionService.obtenerTodasLasNotificacionesDelUsuario());
        verifyNoInteractions(usuarioRepository, vistaNotificacionesUsuarioRepository);
    }

    @Test
    @DisplayName("Escenario 3: Usuario no encontrado por email (UsuarioNotFoundException)")
    void obtenerTodasLasNotificacionesDelUsuario_UserNotFound() {
        // Given
        String email = "noexiste@ejemplo.com";
        when(authentication.getName()).thenReturn(email);
        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(UsuarioNotFoundException.class, () -> notificacionService.obtenerTodasLasNotificacionesDelUsuario());
        verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
        verifyNoInteractions(vistaNotificacionesUsuarioRepository);
    }

    @Test
    @DisplayName("Escenario 4: Error en base de datos (RuntimeException)")
    void obtenerTodasLasNotificacionesDelUsuario_DatabaseError() {
        // Given
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);
        
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(10L);
        
        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        when(vistaNotificacionesUsuarioRepository.findVistaNotificacionesUsuariosByIdUsuario(10L))
            .thenThrow(new RuntimeException("DB Error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            notificacionService.obtenerTodasLasNotificacionesDelUsuario();
        });
    }

    // --- Tests for leerNotificacion ---

    @Test
    @DisplayName("Escenario 1: Lectura exitosa de la notificación (Caso de Éxito)")
    void leerNotificacion_Success() {
        // Given
        Long idNotificacion = 100L;
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);
        
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(10L);
        
        Notificacion notificacion = new Notificacion();
        notificacion.setIdNotificacion(idNotificacion);
        notificacion.setUsuario(usuario);
        notificacion.setEstadoNotificacion(EstadoNotificacionEnum.ENVIADA);
        
        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        when(notificacionRepository.findById(idNotificacion)).thenReturn(Optional.of(notificacion));
        
        // When
        notificacionService.leerNotificacion(idNotificacion);

        // Then
        assertEquals(EstadoNotificacionEnum.LEIDA, notificacion.getEstadoNotificacion());
        verify(notificacionRepository, times(1)).save(notificacion);
    }

    @Test
    @DisplayName("Escenario 2: Email nulo en el contexto de seguridad (NullEmailAutenticationException)")
    void leerNotificacion_NullEmail() {
        // Given
        when(authentication.getName()).thenReturn(null);

        // When & Then
        assertThrows(NullEmailAutenticationException.class, () -> notificacionService.leerNotificacion(100L));
        verifyNoInteractions(usuarioRepository, notificacionRepository);
    }

    @Test
    @DisplayName("Escenario 3: Usuario no encontrado por email (UsuarioNotFoundException)")
    void leerNotificacion_UserNotFound() {
        // Given
        String email = "noexiste@ejemplo.com";
        when(authentication.getName()).thenReturn(email);
        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(UsuarioNotFoundException.class, () -> {
            notificacionService.leerNotificacion(100L);
        });
        verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
        verifyNoInteractions(notificacionRepository);
    }

    @Test
    @DisplayName("Escenario 4: Notificación no encontrada (NotificacionNotFoundException)")
    void leerNotificacion_NotFound() {
        // Given
        Long idNotificacion = 999L;
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);
        
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(10L);
        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        when(notificacionRepository.findById(idNotificacion)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NotificacionNotFoundException.class, () -> {
            notificacionService.leerNotificacion(idNotificacion);
        });
        verify(notificacionRepository, times(1)).findById(idNotificacion);
        verify(notificacionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Escenario 5: Usuario no es propietario de la notificación (NotNotificationOwnerException)")
    void leerNotificacion_NotOwner() {
        // Given
        Long idNotificacion = 100L;
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);
        
        Usuario usuarioAutenticado = new Usuario();
        usuarioAutenticado.setIdUsuario(10L);
        
        Usuario usuarioPropietario = new Usuario();
        usuarioPropietario.setIdUsuario(20L); // Different ID
        
        Notificacion notificacion = new Notificacion();
        notificacion.setIdNotificacion(idNotificacion);
        notificacion.setUsuario(usuarioPropietario);
        notificacion.setEstadoNotificacion(EstadoNotificacionEnum.ENVIADA);
        
        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuarioAutenticado));
        when(notificacionRepository.findById(idNotificacion)).thenReturn(Optional.of(notificacion));

        // When & Then
        assertThrows(NotNotificationOwnerException.class, () -> {
            notificacionService.leerNotificacion(idNotificacion);
        });
        verify(notificacionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Escenario 6: Notificación ya leída (NotificacionYaLeidaException)")
    void leerNotificacion_AlreadyRead() {
        // Given
        Long idNotificacion = 100L;
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);
        
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(10L);
        
        Notificacion notificacion = new Notificacion();
        notificacion.setIdNotificacion(idNotificacion);
        notificacion.setUsuario(usuario);
        notificacion.setEstadoNotificacion(EstadoNotificacionEnum.LEIDA);
        
        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        when(notificacionRepository.findById(idNotificacion)).thenReturn(Optional.of(notificacion));

        // When & Then
        assertThrows(NotificacionYaLeidaException.class, () -> {
            notificacionService.leerNotificacion(idNotificacion);
        });
        verify(notificacionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Escenario 7: Error de base de datos al guardar (RuntimeException)")
    void leerNotificacion_DatabaseErrorSave() {
        // Given
        Long idNotificacion = 100L;
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);
        
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(10L);
        
        Notificacion notificacion = new Notificacion();
        notificacion.setIdNotificacion(idNotificacion);
        notificacion.setUsuario(usuario);
        notificacion.setEstadoNotificacion(EstadoNotificacionEnum.ENVIADA);
        
        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        when(notificacionRepository.findById(idNotificacion)).thenReturn(Optional.of(notificacion));
        when(notificacionRepository.save(any())).thenThrow(new RuntimeException("DB Error Save"));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            notificacionService.leerNotificacion(idNotificacion);
        });
    }

    // --- Tests for generarNotificacion ---

    @Test
    @DisplayName("Escenario 1: Generación exitosa de notificación (Caso de Éxito)")
    void generarNotificacion_Success() {
        // Given
        Long idUsuario = 10L;
        TipoNotificacionEnum tipo = TipoNotificacionEnum.BIENVENIDA;
        
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(idUsuario);
        
        when(usuarioRepository.findById(idUsuario)).thenReturn(Optional.of(usuario));
        
        // When
        notificacionService.generarNotificacion(idUsuario, tipo);

        // Then
        verify(usuarioRepository, times(1)).findById(idUsuario);
        verify(notificacionRepository, times(1)).save(argThat(n -> 
            n.getUsuario().getIdUsuario() == idUsuario && 
            n.getTipoNotificacion() == tipo && 
            n.getEstadoNotificacion() == EstadoNotificacionEnum.ENVIADA
        ));
    }

    @Test
    @DisplayName("Escenario 2: Usuario no encontrado (UsuarioNotFoundException)")
    void generarNotificacion_UserNotFound() {
        // Given
        Long idUsuario = 999L;
        when(usuarioRepository.findById(idUsuario)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(UsuarioNotFoundException.class, () -> {
            notificacionService.generarNotificacion(idUsuario, TipoNotificacionEnum.BIENVENIDA);
        });
        verify(notificacionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Escenario 3: Parámetros nulos (IllegalArgumentException o RuntimeException)")
    void generarNotificacion_NullParams() {
        // Given
        // Assuming the service or repository throws exception on null input
        when(usuarioRepository.findById(null)).thenThrow(new IllegalArgumentException("Null ID"));

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> notificacionService.generarNotificacion(null, TipoNotificacionEnum.BIENVENIDA));
    }

    @Test
    @DisplayName("Escenario 4: Error en la base de datos al guardar (RuntimeException)")
    void generarNotificacion_DatabaseErrorSave() {
        // Given
        Long idUsuario = 10L;
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(idUsuario);
        
        when(usuarioRepository.findById(idUsuario)).thenReturn(Optional.of(usuario));
        when(notificacionRepository.save(any())).thenThrow(new RuntimeException("DB Error Save"));

        // When & Then
        assertThrows(RuntimeException.class, () -> notificacionService.generarNotificacion(idUsuario, TipoNotificacionEnum.BIENVENIDA));
    }
}
