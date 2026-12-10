package tfg.funkomania.funkomania_api.controllers;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tfg.funkomania.funkomania_api.AbstractFunkomaniaControllerTest;
import tfg.funkomania.funkomania_api.dtos.usuario_dtos.UsuarioUpdateRequestDTO;
import tfg.funkomania.funkomania_api.dtos.usuario_dtos.VistaUsuarioPerfilClienteDTOId;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.NullEmailAutenticationException;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.UsuarioNotFoundException;
import tfg.funkomania.funkomania_api.services.UsuarioServiceImpl;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas unitarias para el controlador {@link UsuarioController}.
 *
 * <p>Esta clase extiende {@link AbstractFunkomaniaControllerTest} para mockear los beans de seguridad y JWT.</p>
 *
 * @author JuanAlbeticoHF
 * @version 1.0.0
 * @since 1.1.0
 */
@WebMvcTest(UsuarioController.class)
@DisplayName("Unit tests for UsuarioController")
class UsuarioControllerTest extends AbstractFunkomaniaControllerTest {

    @MockitoBean
    private UsuarioServiceImpl usuarioService;

    @Nested
    @DisplayName("obtenerPerfilClienteAutenticado")
    class ObtenerPerfilClienteAutenticado {

        @Test
        @WithMockUser
        @DisplayName("GET /usuario/perfil - Autenticado: Debería retornar 200 OK y el perfil del cliente cuando el servicio devuelve datos")
        void obtenerPerfilClienteAutenticado_Success() throws Exception {
            // Given
            VistaUsuarioPerfilClienteDTOId perfil = VistaUsuarioPerfilClienteDTOId.builder()
                    .id(1L)
                    .email("test@funkomania.com")
                    .nombre("Test")
                    .apellidos("Test")
                    .telefono("123456789")
                    .fechaRegistro(java.time.LocalDateTime.now())
                    .direccionPrincipal("Calle Test")
                    .cantidadPedidos(0L)
                    .totalGastado(java.math.BigDecimal.ZERO)
                    .build();

            when(usuarioService.obtenerPerfilClienteAutenticado()).thenReturn(perfil);

            // When & Then
            mockMvc.perform(get("/usuario/perfil")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.email").value("test@funkomania.com"))
                    .andExpect(jsonPath("$.nombre").value("Test"));

            verify(usuarioService, times(1)).obtenerPerfilClienteAutenticado();
        }

        @Test
        @WithMockUser
        @DisplayName("GET /usuario/perfil - Autenticado: Debería retornar 404 Not Found con ProblemDetail cuando el usuario no existe")
        void obtenerPerfilClienteAutenticado_UsuarioNotFound() throws Exception {
            // Given
            when(usuarioService.obtenerPerfilClienteAutenticado())
                    .thenThrow(new UsuarioNotFoundException("Usuario no encontrado"));

            // When & Then
            mockMvc.perform(get("/usuario/perfil")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Usuario no encontrado"));

            verify(usuarioService, times(1)).obtenerPerfilClienteAutenticado();
        }

        @Test
        @WithMockUser
        @DisplayName("GET /usuario/perfil - Autenticado: Debería retornar 500 Internal Server Error con ProblemDetail cuando el email es nulo")
        void obtenerPerfilClienteAutenticado_NullEmail() throws Exception {
            // Given
            when(usuarioService.obtenerPerfilClienteAutenticado())
                    .thenThrow(new NullEmailAutenticationException("Email nulo"));

            // When & Then
            mockMvc.perform(get("/usuario/perfil")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.title").value("Error en la autenticación: email nulo"));

            verify(usuarioService, times(1)).obtenerPerfilClienteAutenticado();
        }

        @Test
        @DisplayName("GET /usuario/perfil - Anónimo: Debería retornar 401 Unauthorized")
        void obtenerPerfilClienteAutenticado_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(get("/usuario/perfil")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(usuarioService);
        }
    }

    @Nested
    @DisplayName("actualizarDatosUsuarioAutenticado")
    class ActualizarDatosUsuarioAutenticado {

        @Test
        @WithMockUser
        @DisplayName("PUT /usuario/perfil - Autenticado: Debería retornar 200 OK cuando los datos son válidos")
        void actualizarDatosUsuarioAutenticado_Success() throws Exception {
            // Given
            String requestJson = """
                    {
                        "nombre": "Nuevo Nombre",
                        "apellido1": "Nuevo Apellido1",
                        "apellido2": "Nuevo Apellido2",
                        "telefono": "987654321"
                    }
                    """;

            // When & Then
            mockMvc.perform(put("/usuario/perfil")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isOk());

            verify(usuarioService, times(1)).actualizarUsuarioAutenticado(any(UsuarioUpdateRequestDTO.class));
        }

        @Test
        @WithMockUser
        @DisplayName("PUT /usuario/perfil - Autenticado: Debería retornar 400 Bad Request cuando el cuerpo no es válido (anotaciones)")
        void actualizarDatosUsuarioAutenticado_ValidationError() throws Exception {
            // Given
            String invalidJson = """
                    {
                        "nombre": "NombreMuyLargoQueExcedeLosCincuentaCaracteresPermitidosEnElDTODeUsuario"
                    }
                    """;

            // When & Then
            mockMvc.perform(put("/usuario/perfil")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Bad Request"));

            verifyNoInteractions(usuarioService);
        }

        @Test
        @WithMockUser
        @DisplayName("PUT /usuario/perfil - Autenticado: Debería retornar 400 Bad Request cuando el DTO está vacío (lógica de negocio)")
        void actualizarDatosUsuarioAutenticado_IllegalArgument() throws Exception {
            // Given
            String emptyJson = """
                    {
                        "nombre": "",
                        "apellido1": null,
                        "apellido2": null,
                        "telefono": null
                    }
                    """;
            
            // El servicio lanza IllegalArgumentException si el DTO está vacío
            doThrow(new IllegalArgumentException("Todos los parámetros de actualización no pueden ser nulos o el nombre no puede estar vacío"))
                    .when(usuarioService).actualizarUsuarioAutenticado(any(UsuarioUpdateRequestDTO.class));

            // When & Then
            mockMvc.perform(put("/usuario/perfil")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(emptyJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Argumento ilegal"));

            verify(usuarioService, times(1)).actualizarUsuarioAutenticado(any(UsuarioUpdateRequestDTO.class));
        }

        @Test
        @WithMockUser
        @DisplayName("PUT /usuario/perfil - Autenticado: Debería retornar 404 Not Found cuando el usuario no existe")
        void actualizarDatosUsuarioAutenticado_UsuarioNotFound() throws Exception {
            // Given
            String requestJson = """
                    {
                        "nombre": "Nombre",
                        "apellido1": "Apellido1",
                        "apellido2": "Apellido2",
                        "telefono": "123456789"
                    }
                    """;
            
            doThrow(new UsuarioNotFoundException("Usuario no encontrado"))
                    .when(usuarioService).actualizarUsuarioAutenticado(any(UsuarioUpdateRequestDTO.class));

            // When & Then
            mockMvc.perform(put("/usuario/perfil")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Usuario no encontrado"));

            verify(usuarioService, times(1)).actualizarUsuarioAutenticado(any(UsuarioUpdateRequestDTO.class));
        }

        @Test
        @WithMockUser
        @DisplayName("PUT /usuario/perfil - Autenticado: Debería retornar 500 Internal Server Error cuando el email es nulo")
        void actualizarDatosUsuarioAutenticado_NullEmail() throws Exception {
            // Given
            String requestJson = """
                    {
                        "nombre": "Nombre",
                        "apellido1": "Apellido1",
                        "apellido2": "Apellido2",
                        "telefono": "123456789"
                    }
                    """;

            doThrow(new NullEmailAutenticationException("Email nulo"))
                    .when(usuarioService).actualizarUsuarioAutenticado(any(UsuarioUpdateRequestDTO.class));

            // When & Then
            mockMvc.perform(put("/usuario/perfil")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.title").value("Error en la autenticación: email nulo"));

            verify(usuarioService, times(1)).actualizarUsuarioAutenticado(any(UsuarioUpdateRequestDTO.class));
        }

        @Test
        @DisplayName("PUT /usuario/perfil - Anónimo: Debería retornar 401 Unauthorized")
        void actualizarDatosUsuarioAutenticado_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(put("/usuario/perfil")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(usuarioService);
        }
    }
}
