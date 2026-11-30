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

/**
 * <p>Clase de prueba unitaria para el servicio {@link NotificacionService}.</p>
 *
 * @author JuanAlbeticoHF
 * @version 1.0.1
 * @since 1.1.0-SNAPSHOT-2
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas unitarias de la clase NotificacionService")
class NotificacionServiceTest {

    /** Repositorio simulado para la entidad Notificacion */
    @Mock
    private INotificacionRepository notificacionRepository;

    /** Repositorio simulado para la entidad VistaNotificacionesUsuarios */
    @Mock
    private IVistaNotificacionesUsuarioRepository vistaNotificacionesUsuarioRepository;

    /** Repositorio simulado para la entidad Usuario */
    @Mock
    private IUsuarioRepository usuarioRepository;

    /** Mock del contexto de seguridad */
    @Mock
    private SecurityContext securityContext;

    /** Mock de la autenticación para simular el usuario autenticado */
    @Mock
    private Authentication authentication;

    /** Inyección de los mocks al servicio NotificacionServiceImpl */
    @InjectMocks
    private NotificacionServiceImpl notificacionService;

    @BeforeEach
    void setUp() {
        // Configuramos el contexto de seguridad simulado para que devuelva la autenticación simulada
        SecurityContextHolder.setContext(securityContext);
        // Configuramos la autenticación del contexto de seguridad para que devuelva el mock de autenticación
        lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
    }

    // --- Tests para obtenerTodasLasNotificacionesDelUsuario ---

    @Test
    @DisplayName("Escenario 1a: Obtención exitosa con notificaciones (Lista con Datos)")
    void obtenerTodasLasNotificacionesDelUsuario_SuccessWithData() {
        // Given
        // - Configuramos el mock de autenticación para devolver un email válido
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);

        // - Configuramos el mock del repositorio de usuarios para devolver un usuario válido
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(10L);
        
        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));

        // - Configuramos el mock del repositorio de la vista de notificaciones para devolver una lista de notificaciones simuladas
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
        // - Verificamos que el resultado no sea nulo y que contenga los datos esperados
        assertNotNull(result);
        assertEquals(2, result.size());

        // - Verificamos que los mocks hayan sido llamados correctamente una vez
        verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
        verify(vistaNotificacionesUsuarioRepository, times(1)).findVistaNotificacionesUsuariosByIdUsuario(10L);
    }

    /**
     * Prueba la funcionalidad de obtener todas las notificaciones para el usuario autenticado
     * cuando no existen notificaciones asociadas (resultado de lista vacía).
     */
    @Test
    @DisplayName("Escenario 1b: Obtención exitosa sin notificaciones (Lista Vacía)")
    void obtenerTodasLasNotificacionesDelUsuario_SuccessEmpty() {
        // Given
        // - Configuramos el mock de autenticación para devolver un email válido
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);
        
        // - Configuramos el mock del repositorio de usuarios para devolver un usuario válido
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(10L);
        
        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        // - Configuramos el mock del repositorio de la vista de notificaciones para devolver una lista vacía
        when(vistaNotificacionesUsuarioRepository.findVistaNotificacionesUsuariosByIdUsuario(10L)).thenReturn(Collections.emptyList());

        // When
        List<VistaNotificacionUsuarioDTOId> result = notificacionService.obtenerTodasLasNotificacionesDelUsuario();

        // Then
        // - Verificamos que el resultado no sea nulo y que esté vacío
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /**
     * Prueba el comportamiento cuando el email del usuario autenticado es nulo,
     * esperando una excepción de autenticación.
     */
    @Test
    @DisplayName("Escenario 2: Email nulo en el contexto de seguridad (NullEmailAutenticationException)")
    void obtenerTodasLasNotificacionesDelUsuario_NullEmail() {
        // Given
        // - Configuramos el mock de autenticación para devolver null
        when(authentication.getName()).thenReturn(null);

        // When & Then
        // - Verificamos que se lance la excepción esperada
        assertThrows(NullEmailAutenticationException.class, () -> notificacionService.obtenerTodasLasNotificacionesDelUsuario());
        // - Verificamos que no haya interacciones con los repositorios
        verifyNoInteractions(usuarioRepository, vistaNotificacionesUsuarioRepository);
    }

    /**
     * Prueba el comportamiento cuando el usuario autenticado no se encuentra en la base de datos.
     * Esperamos una excepción de usuario no encontrado.
     */
    @Test
    @DisplayName("Escenario 3: Usuario no encontrado por email (UsuarioNotFoundException)")
    void obtenerTodasLasNotificacionesDelUsuario_UserNotFound() {
        // Given
        // - Configuramos el email para el caso de usuario no existente
        String email = "noexiste@ejemplo.com";
        when(authentication.getName()).thenReturn(email);
        // - Configuramos el mock del repositorio de usuarios para que devuelva Optional.empty()
        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.empty());

        // When & Then
        // - Verificamos que se lance la excepción esperada
        assertThrows(UsuarioNotFoundException.class, () -> notificacionService.obtenerTodasLasNotificacionesDelUsuario());
        // - Verificamos las interacciones con los mocks
        verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
        verifyNoInteractions(vistaNotificacionesUsuarioRepository);
    }

    /**
     * Prueba el comportamiento cuando ocurre un error al consultar la base de datos
     * al intentar obtener las notificaciones.
     * Esperamos un RuntimeException.
     */
    @Test
    @DisplayName("Escenario 4: Error en base de datos (RuntimeException)")
    void obtenerTodasLasNotificacionesDelUsuario_DatabaseError() {
        // Given
        // - Configuramos el mock de autenticación para devolver un email válido
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);
        
        // - Configuramos el mock del repositorio de usuarios para devolver un usuario válido
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(10L);
        
        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        // - Configuramos el mock del repositorio de vista notificaciones para lanzar un error
        when(vistaNotificacionesUsuarioRepository.findVistaNotificacionesUsuariosByIdUsuario(10L))
            .thenThrow(new RuntimeException("DB Error"));

        // When & Then
        // - Verificamos que se lance la excepción de RuntimeException esperada
        assertThrows(RuntimeException.class, () -> {
            notificacionService.obtenerTodasLasNotificacionesDelUsuario();
        });
    }

    // --- Tests para leerNotificacion ---

    /**
     * Prueba la lectura exitosa de una notificación existente.
     * Esperamos que la notificación cambie su estado a LEIDA y se guarde correctamente.
     */
    @Test
    @DisplayName("Escenario 1: Lectura exitosa de la notificación (Caso de Éxito)")
    void leerNotificacion_Success() {
        // Given
        // - Definimos ID y email para la prueba
        Long idNotificacion = 100L;
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);
        
        // - Creamos y configuramos el objeto Usuario
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(10L);
        
        // - Creamos y configuramos la notificación a leer
        Notificacion notificacion = new Notificacion();
        notificacion.setIdNotificacion(idNotificacion);
        notificacion.setUsuario(usuario);
        notificacion.setEstadoNotificacion(EstadoNotificacionEnum.ENVIADA);
        
        // - Configuramos los mocks: buscar usuario y encontrar notificación
        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        when(notificacionRepository.findById(idNotificacion)).thenReturn(Optional.of(notificacion));
        
        // When
        // - Ejecutamos el servicio de lectura
        notificacionService.leerNotificacion(idNotificacion);

        // Then
        // - Verificamos que el estado de la notificación haya cambiado a LEIDA
        assertEquals(EstadoNotificacionEnum.LEIDA, notificacion.getEstadoNotificacion());
        // - Verificamos que se haya llamado al metodo save con la notificación modificada
        verify(notificacionRepository, times(1)).save(notificacion);
    }

    /**
     * Prueba el comportamiento cuando el email del usuario autenticado es nulo.
     * Esperamos una excepción de autenticación.
     */
    @Test
    @DisplayName("Escenario 2: Email nulo en el contexto de seguridad (NullEmailAutenticationException)")
    void leerNotificacion_NullEmail() {
        // Given
        // - Configuramos el mock de autenticación para devolver null
        when(authentication.getName()).thenReturn(null);

        // When & Then
        // - Verificamos que se lance la excepción esperada
        assertThrows(NullEmailAutenticationException.class, () -> notificacionService.leerNotificacion(100L));
        // - Verificamos que no haya interacciones con los repositorios
        verifyNoInteractions(usuarioRepository, notificacionRepository);
    }

    /**
     * Prueba el comportamiento cuando el usuario autenticado no se encuentra en la base de datos.
     * Esperamos una excepción de usuario no encontrado.
     */
    @Test
    @DisplayName("Escenario 3: Usuario no encontrado por email (UsuarioNotFoundException)")
    void leerNotificacion_UserNotFound() {
        // Given
        // - Configuramos el email para el caso de usuario no existente
        String email = "noexiste@ejemplo.com";
        when(authentication.getName()).thenReturn(email);
        // - Configuramos el mock del repositorio de usuarios para que devuelva Optional.empty()
        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.empty());

        // When & Then
        // - Verificamos que se lance la excepción esperada
        assertThrows(UsuarioNotFoundException.class, () -> {
            notificacionService.leerNotificacion(100L);
        });
        // - Verificamos las interacciones con los mocks
        verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
        verifyNoInteractions(notificacionRepository);
    }

    /**
     * Prueba el comportamiento cuando la notificación solicitada no existe en la base de datos.
     * Esperamos una excepción de notificación no encontrada.
     */
    @Test
    @DisplayName("Escenario 4: Notificación no encontrada (NotificacionNotFoundException)")
    void leerNotificacion_NotFound() {
        // Given
        // - Definimos ID de notificación inexistente y email
        Long idNotificacion = 999L;
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);
        
        // - Creamos y configuramos el objeto Usuario
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(10L);
        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        // - Configuramos el mock para que no encuentre la notificación
        when(notificacionRepository.findById(idNotificacion)).thenReturn(Optional.empty());

        // When & Then
        // - Verificamos que se lance la excepción esperada
        assertThrows(NotificacionNotFoundException.class, () -> {
            notificacionService.leerNotificacion(idNotificacion);
        });
        // - Verificamos que la búsqueda de notificación se haya llamado una vez
        verify(notificacionRepository, times(1)).findById(idNotificacion);
        // - Verificamos que no se haya intentado guardar
        verify(notificacionRepository, never()).save(any());
    }

    /**
     * Prueba el comportamiento cuando el usuario autenticado no es el propietario de la notificación.
     * Esperamos una excepción de propietario incorrecto.
     */
    @Test
    @DisplayName("Escenario 5: Usuario no es propietario de la notificación (NotNotificationOwnerException)")
    void leerNotificacion_NotOwner() {
        // Given
        // - Definimos ID de notificación y email
        Long idNotificacion = 100L;
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);
        
        // - Creamos y configuramos el usuario autenticado
        Usuario usuarioAutenticado = new Usuario();
        usuarioAutenticado.setIdUsuario(10L);
        
        // - Creamos y configuramos el usuario propietario de la notificación
        Usuario usuarioPropietario = new Usuario();
        usuarioPropietario.setIdUsuario(20L); // Different ID
        
        // - Creamos y configuramos la notificación (propietaria por otro usuario)
        Notificacion notificacion = new Notificacion();
        notificacion.setIdNotificacion(idNotificacion);
        notificacion.setUsuario(usuarioPropietario);
        notificacion.setEstadoNotificacion(EstadoNotificacionEnum.ENVIADA);
        
        // - Configuramos los mocks: buscar usuario y encontrar notificación
        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuarioAutenticado));
        when(notificacionRepository.findById(idNotificacion)).thenReturn(Optional.of(notificacion));

        // When & Then
        // - Verificamos que se lance la excepción de propietario no coincidente
        assertThrows(NotNotificationOwnerException.class, () -> {
            notificacionService.leerNotificacion(idNotificacion);
        });
        // - Verificamos que no se haya intentado guardar
        verify(notificacionRepository, never()).save(any());
    }

    /**
     * Prueba el comportamiento cuando la notificación ya ha sido marcada como leída.
     * Esperamos una excepción específica.
     */
    @Test
    @DisplayName("Escenario 6: Notificación ya leída (NotificacionYaLeidaException)")
    void leerNotificacion_AlreadyRead() {
        // Given
        // - Definimos ID de notificación y email
        Long idNotificacion = 100L;
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);
        
        // - Creamos y configuramos el objeto Usuario
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(10L);
        
        // - Creamos y configuramos la notificación ya LEÍDA
        Notificacion notificacion = new Notificacion();
        notificacion.setIdNotificacion(idNotificacion);
        notificacion.setUsuario(usuario);
        notificacion.setEstadoNotificacion(EstadoNotificacionEnum.LEIDA);
        
        // - Configuramos los mocks: buscar usuario y encontrar notificación
        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        when(notificacionRepository.findById(idNotificacion)).thenReturn(Optional.of(notificacion));

        // When & Then
        // - Verificamos que se lance la excepción esperada
        assertThrows(NotificacionYaLeidaException.class, () -> {
            notificacionService.leerNotificacion(idNotificacion);
        });
        // - Verificamos que no se haya intentado guardar (porque ya estaba leída)
        verify(notificacionRepository, never()).save(any());
    }

    /**
     * Prueba el comportamiento cuando ocurre un error de la base de datos al intentar guardar
     * el cambio de estado (leído). Esperamos un RuntimeException.
     */
    @Test
    @DisplayName("Escenario 7: Error de base de datos al guardar (RuntimeException)")
    void leerNotificacion_DatabaseErrorSave() {
        // Given
        // - Definimos ID y email para la prueba
        Long idNotificacion = 100L;
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);
        
        // - Creamos y configuramos el objeto Usuario
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(10L);
        
        // - Creamos y configuramos la notificación para marcar como leída
        Notificacion notificacion = new Notificacion();
        notificacion.setIdNotificacion(idNotificacion);
        notificacion.setUsuario(usuario);
        notificacion.setEstadoNotificacion(EstadoNotificacionEnum.ENVIADA);
        
        // - Configuramos los mocks: encontrar usuario, encontrar notificación y simular error al guardar
        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        when(notificacionRepository.findById(idNotificacion)).thenReturn(Optional.of(notificacion));
        when(notificacionRepository.save(any())).thenThrow(new RuntimeException("DB Error Save"));

        // When & Then
        // - Verificamos que se lance la excepción de RuntimeException esperada
        assertThrows(RuntimeException.class, () -> {
            notificacionService.leerNotificacion(idNotificacion);
        });
    }

    // --- Tests para generarNotificacion ---

    /**
     * Prueba la generación exitosa de una notificación para un usuario dado.
     * Esperamos que se busque el usuario y se guarde la notificación correctamente.
     */
    @Test
    @DisplayName("Escenario 1: Generación exitosa de notificación (Caso de Éxito)")
    void generarNotificacion_Success() {
        // Given
        // - Definimos el ID del usuario y el tipo de notificación
        Long idUsuario = 10L;
        TipoNotificacionEnum tipo = TipoNotificacionEnum.BIENVENIDA;
        
        // - Creamos y configuramos el objeto Usuario
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(idUsuario);
        
        // - Configuramos el mock del repositorio para encontrar el usuario
        when(usuarioRepository.findById(idUsuario)).thenReturn(Optional.of(usuario));
        
        // When
        // - Ejecutamos el servicio de generación de notificación
        notificacionService.generarNotificacion(idUsuario, tipo);

        // Then
        // - Verificamos que se haya buscado el usuario una vez
        verify(usuarioRepository, times(1)).findById(idUsuario);
        // - Verificamos que se haya guardado la notificación con los datos correctos
        verify(notificacionRepository, times(1)).save(
                argThat(n ->
                Objects.equals(
                        n.getUsuario().getIdUsuario(), idUsuario) &&
                        n.getTipoNotificacion() == tipo &&
                        n.getEstadoNotificacion() == EstadoNotificacionEnum.ENVIADA
                )
        );
    }

    /**
     * Prueba el comportamiento cuando el usuario con el ID proporcionado no existe.
     * Esperamos una excepción de usuario no encontrado.
     */
    @Test
    @DisplayName("Escenario 2: Usuario no encontrado (UsuarioNotFoundException)")
    void generarNotificacion_UserNotFound() {
        // Given
        // - Definimos el ID de usuario inexistente
        Long idUsuario = 999L;
        // - Configuramos el mock para que no encuentre al usuario
        when(usuarioRepository.findById(idUsuario)).thenReturn(Optional.empty());

        // When & Then
        // - Verificamos que se lance la excepción de usuario no encontrado
        assertThrows(UsuarioNotFoundException.class, () -> {
            notificacionService.generarNotificacion(idUsuario, TipoNotificacionEnum.BIENVENIDA);
        });
        // - Verificamos que no se haya intentado guardar ninguna notificación
        verifyNoInteractions(notificacionRepository);
    }

    /**
     * Prueba el comportamiento cuando se pasan parámetros nulos al servicio.
     * Esperamos que se lance una excepción de argumento ilegal.
     */
    @Test
    @DisplayName("Escenario 3: Parámetros nulos (IllegalArgumentException o RuntimeException)")
    void generarNotificacion_NullParams() {
        // Given
        // - Configuramos el mock para lanzar IllegalArgumentException cuando se busca un ID nulo
        when(usuarioRepository.findById(null)).thenThrow(new IllegalArgumentException("Null ID"));

        // When & Then
        // - Verificamos que se lance la excepción esperada al llamar al servicio con ID nulo
        assertThrows(IllegalArgumentException.class, () -> notificacionService.generarNotificacion(null, TipoNotificacionEnum.BIENVENIDA));
        // - Verificamos que no se haya intentado guardar ninguna notificación
        verifyNoInteractions(notificacionRepository);
    }

    /**
     * Prueba el comportamiento cuando ocurre un error de la base de datos al intentar guardar
     * la notificación generada. Esperamos un RuntimeException.
     */
    @Test
    @DisplayName("Escenario 4: Error en la base de datos al guardar (RuntimeException)")
    void generarNotificacion_DatabaseErrorSave() {
        // Given
        // - Definimos el ID del usuario
        Long idUsuario = 10L;
        // - Creamos y configuramos el objeto Usuario
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(idUsuario);
        
        // - Configuramos el mock para encontrar el usuario y simular error al guardar la notificación
        when(usuarioRepository.findById(idUsuario)).thenReturn(Optional.of(usuario));
        when(notificacionRepository.save(any())).thenThrow(new RuntimeException("DB Error Save"));

        // When & Then
        // - Verificamos que se lance la excepción de RuntimeException esperada
        assertThrows(RuntimeException.class, () -> notificacionService.generarNotificacion(idUsuario, TipoNotificacionEnum.BIENVENIDA));
        // - Verificamos que se haya buscado el usuario una vez
        verify(usuarioRepository, times(1)).findById(idUsuario);
        // - Verificamos que se haya intentado guardar la notificación una vez
        verify(notificacionRepository, times(1)).save(any());
    }
}
