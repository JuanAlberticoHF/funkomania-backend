package tfg.funkomania.funkomania_api.controllers;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tfg.funkomania.funkomania_api.AbstractFunkomaniaControllerTest;
import tfg.funkomania.funkomania_api.services.NotificacionServiceImpl;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas unitarias para el controlador {@link NotificacionController}.
 *
 * <p>Esta clase extiende {@link AbstractFunkomaniaControllerTest} para mockear los beans de seguridad y JWT.</p>
 *
 * @author JuanAlbeticoHF
 * @version 1.0.0
 * @since 1.1.0
 */
@WebMvcTest(NotificacionController.class)
@DisplayName("Unit tests for NotificacionController")
class NotificacionControllerTest extends AbstractFunkomaniaControllerTest {

    @MockitoBean
    private NotificacionServiceImpl notificacionService;

    @Nested
    @DisplayName("obtenerTodasLasNotificacionesDelCliente")
    class ObtenerTodasLasNotificacionesDelCliente {

        @Test
        @DisplayName("GET /usuario/notificaciones/ - Autenticado: Debería retornar 200 OK y la lista de notificaciones cuando el servicio devuelve datos")
        @WithMockUser
        void obtenerTodasLasNotificacionesDelCliente_Success() throws Exception {
            // Given
            List<tfg.funkomania.funkomania_api.dtos.notificacion_dtos.VistaNotificacionUsuarioDTOId> mockNotificaciones = List.of(
                    tfg.funkomania.funkomania_api.dtos.notificacion_dtos.VistaNotificacionUsuarioDTOId.builder()
                            .idNotificacion(1L)
                            .idUsuario(1L)
                            .tipoNotificacion(tfg.funkomania.funkomania_api.persistence.enums.TipoNotificacionEnum.REGISTRO)
                            .estadoNotificacion(tfg.funkomania.funkomania_api.persistence.enums.EstadoNotificacionEnum.PENDIENTE)
                            .mensaje("Notificación de prueba")
                            .build()
            );
            when(notificacionService.obtenerTodasLasNotificacionesDelUsuario()).thenReturn(mockNotificaciones);

            // When & Then
            mockMvc.perform(get("/usuario/notificaciones/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].idNotificacion").value(1));

            verify(notificacionService, times(1)).obtenerTodasLasNotificacionesDelUsuario();
        }

        @Test
        @DisplayName("GET /usuario/notificaciones/ - Autenticado: Debería retornar 200 OK y lista vacía cuando no hay notificaciones")
        @WithMockUser
        void obtenerTodasLasNotificacionesDelCliente_EmptyList() throws Exception {
            // Given
            when(notificacionService.obtenerTodasLasNotificacionesDelUsuario()).thenReturn(List.of());

            // When & Then
            mockMvc.perform(get("/usuario/notificaciones/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));

            verify(notificacionService, times(1)).obtenerTodasLasNotificacionesDelUsuario();
        }

        @Test
        @DisplayName("GET /usuario/notificaciones/ - Autenticado: Debería retornar 404 Not Found con ProblemDetail cuando el usuario no existe")
        @WithMockUser
        void obtenerTodasLasNotificacionesDelCliente_UserNotFound() throws Exception {
            // Given
            when(notificacionService.obtenerTodasLasNotificacionesDelUsuario())
                    .thenThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.UsuarioNotFoundException("Usuario no encontrado"));

            // When & Then
            mockMvc.perform(get("/usuario/notificaciones/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Usuario no encontrado"));

            verify(notificacionService, times(1)).obtenerTodasLasNotificacionesDelUsuario();
        }

        @Test
        @DisplayName("GET /usuario/notificaciones/ - Anónimo: Debería retornar 401 Unauthorized")
        void obtenerTodasLasNotificacionesDelCliente_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(get("/usuario/notificaciones/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(notificacionService);
        }
    }

    @Nested
    @DisplayName("leerNotificacion")
    class LeerNotificacion {

        @Test
        @DisplayName("PUT /usuario/notificaciones/{idNotificacion}/leer - Autenticado: Debería retornar 200 OK cuando la notificación es marcada como leída correctamente")
        @WithMockUser
        void leerNotificacion_Success() throws Exception {
            // Given
            doNothing().when(notificacionService).leerNotificacion(1L);

            // When & Then
            mockMvc.perform(put("/usuario/notificaciones/1/leer")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk());

            verify(notificacionService, times(1)).leerNotificacion(1L);
        }

        @Test
        @DisplayName("PUT /usuario/notificaciones/{idNotificacion}/leer - Autenticado: Debería retornar 404 Not Found con ProblemDetail cuando la notificación no existe")
        @WithMockUser
        void leerNotificacion_NotFound() throws Exception {
            // Given
            doThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.NotificacionNotFoundException("No existe"))
                    .when(notificacionService).leerNotificacion(999L);

            // When & Then
            mockMvc.perform(put("/usuario/notificaciones/999/leer")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Notificación no encontrada"));

            verify(notificacionService, times(1)).leerNotificacion(999L);
        }

        @Test
        @DisplayName("PUT /usuario/notificaciones/{idNotificacion}/leer - Autenticado: Debería retornar 409 Conflict con ProblemDetail cuando la notificación no pertenece al usuario")
        @WithMockUser
        void leerNotificacion_NotOwner() throws Exception {
            // Given
            doThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.NotNotificationOwnerException("No es propietario"))
                    .when(notificacionService).leerNotificacion(1L);

            // When & Then
            mockMvc.perform(put("/usuario/notificaciones/1/leer")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isConflict())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(409))
                    .andExpect(jsonPath("$.title").value("No eres el propietario de esta notificación"));

            verify(notificacionService, times(1)).leerNotificacion(1L);
        }

        @Test
        @DisplayName("PUT /usuario/notificaciones/{idNotificacion}/leer - Autenticado: Debería retornar 409 Conflict con ProblemDetail cuando la notificación ya ha sido leída")
        @WithMockUser
        void leerNotificacion_AlreadyRead() throws Exception {
            // Given
            doThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.NotificacionYaLeidaException("Ya leída"))
                    .when(notificacionService).leerNotificacion(1L);

            // When & Then
            mockMvc.perform(put("/usuario/notificaciones/1/leer")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isConflict())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(409))
                    .andExpect(jsonPath("$.title").value("La notificación ya ha sido leída"));

            verify(notificacionService, times(1)).leerNotificacion(1L);
        }

        @Test
        @DisplayName("PUT /usuario/notificaciones/{idNotificacion}/leer - Anónimo: Debería retornar 401 Unauthorized")
        void leerNotificacion_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(put("/usuario/notificaciones/1/leer")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(notificacionService);
        }
    }
}
