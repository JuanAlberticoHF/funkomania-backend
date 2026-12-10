package tfg.funkomania.funkomania_api.controllers;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tfg.funkomania.funkomania_api.AbstractFunkomaniaControllerTest;
import tfg.funkomania.funkomania_api.dtos.security_dtos.LoginRequest;
import tfg.funkomania.funkomania_api.dtos.security_dtos.TokenResponse;
import tfg.funkomania.funkomania_api.dtos.usuario_dtos.UsuarioRegistroDTO;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.AutenticacionFallidaException;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.UsuarioAlreadyExistsException;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.UsuarioNotFoundException;
import tfg.funkomania.funkomania_api.persistence.entities.Usuario;
import tfg.funkomania.funkomania_api.persistence.enums.RoleEnum;
import tfg.funkomania.funkomania_api.services.AuthServiceImpl;
import tfg.funkomania.funkomania_api.services.NotificacionServiceImpl;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas unitarias para el controlador {@link AuthController}.
 *
 * <p>Esta clase extiende {@link AbstractFunkomaniaControllerTest} para mockear los beans de seguridad y JWT.</p>
 *
 * @author JuanAlbeticoHF
 * @version 1.0.0
 * @since 1.1.0
 */
@WebMvcTest(AuthController.class)
@DisplayName("Unit tests for AuthController")
class AuthControllerTest extends AbstractFunkomaniaControllerTest {

    @MockitoBean
    private AuthServiceImpl authService;

    @MockitoBean
    private NotificacionServiceImpl notificacionService;

    @Nested
    @DisplayName("register")
    class Register {

        @Test
        @DisplayName("POST /auth/register - Publico: Debería retornar 201 Created cuando el usuario es registrado satisfactoriamente")
        void register_Success() throws Exception {
            // Given
            UsuarioRegistroDTO registroDTO = new UsuarioRegistroDTO("test@gmail.com", "Pass123!", "TestUser");
            Usuario usuario = Usuario.builder()
                    .idUsuario(1L)
                    .email(registroDTO.getEmail())
                    .nombre(registroDTO.getNombre())
                    .build();

            when(authService.register(any())).thenReturn(usuario);
            doNothing().when(notificacionService).generarNotificacion(anyLong(), any());

            // When & Then
            mockMvc.perform(post("/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"nombre\": \"TestUser\", \"email\": \"test@gmail.com\", \"password\": \"Pass123!\"}"))
                    .andExpect(status().isCreated());

            verify(authService, times(1)).register(any());
            verify(notificacionService, times(1)).generarNotificacion(eq(1L), any());
        }

        @Test
        @DisplayName("POST /auth/register - Publico: Debería retornar 400 Bad Request cuando el cuerpo de la petición no es válido")
        void register_ValidationError() throws Exception {
            // Given
            String invalidJson = "{\"nombre\": \"\", \"email\": \"\", \"password\": \"\"}";

            // When & Then
            mockMvc.perform(post("/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").exists());

            verifyNoInteractions(authService);
        }

        @Test
        @DisplayName("POST /auth/register - Publico: Debería retornar 409 Conflict cuando el email ya está registrado")
        void register_AlreadyExists() throws Exception {
            // Given
            UsuarioRegistroDTO registroDTO = new UsuarioRegistroDTO("exists@gmail.com", "Pass123!", "ExistsUser");
            when(authService.register(any())).thenThrow(new UsuarioAlreadyExistsException("El email exists@gmail.com ya está registrado en el sistema."));

            // When & Then
            mockMvc.perform(post("/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"nombre\": \"ExistsUser\", \"email\": \"exists@gmail.com\", \"password\": \"Pass123!\"}"))
                    .andExpect(status().isConflict())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(409))
                    .andExpect(jsonPath("$.title").value("El usuario ya existe"))
                    .andExpect(jsonPath("$.detail").value("El email exists@gmail.com ya está registrado en el sistema."));

            verify(authService, times(1)).register(any());
        }

        @Test
        @DisplayName("POST /auth/register - Publico: Debería retornar 404 Not Found cuando el usuario no se encuentra")
        void register_NotFound() throws Exception {
            // Given
            UsuarioRegistroDTO registroDTO = new UsuarioRegistroDTO("notfound@gmail.com", "Pass123!", "NotFoundUser");
            when(authService.register(any())).thenThrow(new UsuarioNotFoundException("El usuario registrado no ha sido encontrado en la base de datos."));

            // When & Then
            mockMvc.perform(post("/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"nombre\": \"NotFoundUser\", \"email\": \"notfound@gmail.com\", \"password\": \"Pass123!\"}"))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Usuario no encontrado"))
                    .andExpect(jsonPath("$.detail").value("El usuario registrado no ha sido encontrado en la base de datos."));

            verify(authService, times(1)).register(any());
        }

        @Test
        @DisplayName("POST /auth/register - Publico: Debería retornar 500 Internal Server Error cuando ocurre un error inesperado")
        void register_InternalServerError() throws Exception {
            // Given
            UsuarioRegistroDTO registroDTO = new UsuarioRegistroDTO("error@gmail.com", "Pass123!", "ErrorUser");
            when(authService.register(any())).thenThrow(new RuntimeException("Error inesperado"));

            // When & Then
            mockMvc.perform(post("/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"nombre\": \"ErrorUser\", \"email\": \"error@gmail.com\", \"password\": \"Pass123!\"}"))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").exists());

            verify(authService, times(1)).register(any());
        }
    }

    @Nested
    @DisplayName("authenticate")
    class Authenticate {

        @Test
        @DisplayName("POST /auth/login - Publico: Debería retornar 200 OK y un TokenResponse cuando las credenciales son válidas")
        void authenticate_Success() throws Exception {
            // Given
            LoginRequest loginRequest = new LoginRequest("user@gmail.com", "Pass123!");
            TokenResponse tokenResponse = new TokenResponse("jwt-token", "user@gmail.com", "TestUser", RoleEnum.CLIENTE);

            when(authService.login(any())).thenReturn(tokenResponse);

            // When & Then
            mockMvc.perform(post("/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"username\": \"user@gmail.com\", \"password\": \"Pass123!\"}"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.token").value("jwt-token"))
                    .andExpect(jsonPath("$.username").value("user@gmail.com"))
                    .andExpect(jsonPath("$.name").value("TestUser"))
                    .andExpect(jsonPath("$.role").value("CLIENTE"));

            verify(authService, times(1)).login(any());
        }

        @Test
        @DisplayName("POST /auth/login - Publico: Debería retornar 400 Bad Request cuando el cuerpo de la petición no es válido")
        void authenticate_ValidationError() throws Exception {
            // Given
            String invalidJson = "{\"username\": \"\", \"password\": \"\"}";

            // When & Then
            mockMvc.perform(post("/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").exists());

            verifyNoInteractions(authService);
        }

        @Test
        @DisplayName("POST /auth/login - Publico: Debería retornar 403 Forbidden cuando las credenciales son incorrectas")
        void authenticate_Forbidden() throws Exception {
            // Given
            LoginRequest loginRequest = new LoginRequest("wrong@gmail.com", "WrongPass");
            when(authService.login(any())).thenThrow(new AutenticacionFallidaException("Credenciales inválidas para el usuario: wrong@gmail.com"));

            // When & Then
            mockMvc.perform(post("/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"username\": \"wrong@gmail.com\", \"password\": \"WrongPass\"}"))
                    .andExpect(status().isForbidden())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(403))
                    .andExpect(jsonPath("$.title").value("No se pudo autenticar el usuario"))
                    .andExpect(jsonPath("$.detail").value("Credenciales inválidas para el usuario: wrong@gmail.com"));

            verify(authService, times(1)).login(any());
        }

        @Test
        @DisplayName("POST /auth/login - Publico: Debería retornar 404 Not Found cuando el usuario no existe")
        void authenticate_NotFound() throws Exception {
            // Given
            LoginRequest loginRequest = new LoginRequest("nonexistent@gmail.com", "Pass123!");
            when(authService.login(any())).thenThrow(new UsuarioNotFoundException("El usuario con username 'nonexistent@gmail.com' no esta registrado en el sistema"));

            // When & Then
            mockMvc.perform(post("/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"username\": \"nonexistent@gmail.com\", \"password\": \"Pass123!\"}"))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Usuario no encontrado"))
                    .andExpect(jsonPath("$.detail").value("El usuario con username 'nonexistent@gmail.com' no esta registrado en el sistema"));

            verify(authService, times(1)).login(any());
        }

        @Test
        @DisplayName("POST /auth/login - Publico: Debería retornar 500 Internal Server Error cuando ocurre un error inesperado")
        void authenticate_InternalServerError() throws Exception {
            // Given
            LoginRequest loginRequest = new LoginRequest("error@gmail.com", "Pass123!");
            when(authService.login(any())).thenThrow(new RuntimeException("Error inesperado"));

            // When & Then
            mockMvc.perform(post("/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"username\": \"error@gmail.com\", \"password\": \"Pass123!\"}"))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").exists());

            verify(authService, times(1)).login(any());
        }
    }
}
