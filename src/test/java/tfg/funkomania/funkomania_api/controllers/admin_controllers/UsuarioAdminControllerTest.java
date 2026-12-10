package tfg.funkomania.funkomania_api.controllers.admin_controllers;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tfg.funkomania.funkomania_api.AbstractFunkomaniaControllerTest;
import tfg.funkomania.funkomania_api.controllers.NotificacionController;
import tfg.funkomania.funkomania_api.dtos.direccion_dtos.DireccionDTOId;
import tfg.funkomania.funkomania_api.dtos.usuario_dtos.UsuarioDTOId;
import tfg.funkomania.funkomania_api.persistence.entities.Usuario;
import tfg.funkomania.funkomania_api.persistence.enums.RoleEnum;
import tfg.funkomania.funkomania_api.services.DireccionServiceImpl;
import tfg.funkomania.funkomania_api.services.UsuarioServiceImpl;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas unitarias para el controlador {@link UsuarioAdminController}.
 *
 * <p>Esta clase extiende {@link AbstractFunkomaniaControllerTest} para mockear los beans de seguridad y JWT.</p>
 *
 * @author JuanAlbeticoHF
 * @version 1.0.0
 * @since 1.1.0
 */
@WebMvcTest(UsuarioAdminController.class)
@DisplayName("Unit tests for UsuarioAdminController")
class UsuarioAdminControllerTest extends AbstractFunkomaniaControllerTest {

    @MockitoBean
    private UsuarioServiceImpl usuarioService;

    @MockitoBean
    private DireccionServiceImpl direccionService;

    @Nested
    @DisplayName("obtenerTodosLosUsuariosFiltrados")
    class ObtenerTodosLosUsuariosFiltrados {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("GET /admin/usuarios/ - Rol ADMIN: Debería retornar 200 OK y la lista de usuarios cuando el servicio devuelve datos")
        void obtenerTodosLosUsuariosFiltrados_Success() throws Exception {
            // Given
            Usuario user1 = Usuario.builder()
                    .idUsuario(1L)
                    .email("user1@test.com")
                    .password("pass1")
                    .nombre("user1")
                    .apellido1("LastName")
                    .apellido2("LastName2")
                    .telefono("123456")
                    .fechaRegistro(LocalDateTime.now())
                    .ultimoLogin(LocalDateTime.now())
                    .rol(RoleEnum.CLIENTE)
                    .activo(true)
                    .build();
            Usuario user2 = Usuario.builder()
                    .idUsuario(2L)
                    .email("user2@test.com")
                    .password("pass2")
                    .nombre("user2")
                    .apellido1("LastName")
                    .apellido2("LastName2")
                    .telefono("654321")
                    .fechaRegistro(LocalDateTime.now())
                    .ultimoLogin(LocalDateTime.now())
                    .rol(RoleEnum.CLIENTE)
                    .activo(true)
                    .build();
            
            UsuarioDTOId dto1 = new UsuarioDTOId(user1);
            UsuarioDTOId dto2 = new UsuarioDTOId(user2);

            when(usuarioService.obtenerTodosLosUsuarios(any())).thenReturn(List.of(dto1, dto2));

            // When & Then
            mockMvc.perform(get("/admin/usuarios/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].email").value("user1@test.com"))
                    .andExpect(jsonPath("$[1].email").value("user2@test.com"));

            verify(usuarioService, times(1)).obtenerTodosLosUsuarios(any());
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("GET /admin/usuarios/ - Rol ADMIN: Debería retornar 200 OK con lista vacía cuando no hay usuarios")
        void obtenerTodosLosUsuariosFiltrados_Empty() throws Exception {
            // Given
            when(usuarioService.obtenerTodosLosUsuarios(any())).thenReturn(List.of());

            // When & Then
            mockMvc.perform(get("/admin/usuarios/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));

            verify(usuarioService, times(1)).obtenerTodosLosUsuarios(any());
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("GET /admin/usuarios/ - Rol ADMIN: Debería retornar 500 Internal Server Error con ProblemDetail cuando falla el servicio")
        void obtenerTodosLosUsuariosFiltrados_Error() throws Exception {
            // Given
            when(usuarioService.obtenerTodosLosUsuarios(any()))
                    .thenThrow(new RuntimeException("Error interno"));

            // When & Then
            mockMvc.perform(get("/admin/usuarios/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").exists());

            verify(usuarioService, times(1)).obtenerTodosLosUsuarios(any());
        }

        @Test
        @DisplayName("GET /admin/usuarios/ - Anónimo: Debería retornar 401 Unauthorized")
        void obtenerTodosLosUsuariosFiltrados_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(get("/admin/usuarios/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(usuarioService);
        }

        @Test
        @WithMockUser(roles = "CLIENTE")
        @DisplayName("GET /admin/usuarios/ - Rol CLIENTE: Debería retornar 403 Forbidden")
        void obtenerTodosLosUsuariosFiltrados_Forbidden() throws Exception {
            // When & Then
            mockMvc.perform(get("/admin/usuarios/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isForbidden());

            verifyNoInteractions(usuarioService);
        }
    }

    @Nested
    @DisplayName("getAllDireccionByUsuarioId")
    class GetAllDireccionByUsuarioId {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("GET /admin/usuarios/{idUsuario}/direcciones - Rol ADMIN: Debería retornar 200 OK y la lista de direcciones")
        void getAllDireccionByUsuarioId_Success() throws Exception {
            // Given
            DireccionDTOId dir1 = new DireccionDTOId(1L, "Calle 1", "1", "", "", "Ciudad", "Mun", "Prov", "123", true);
            DireccionDTOId dir2 = new DireccionDTOId(2L, "Calle 2", "2", "", "", "Ciudad", "Mun", "Prov", "123", true);
            when(direccionService.getDireccionesByUsuarioId(1L)).thenReturn(List.of(dir1, dir2));

            // When & Then
            mockMvc.perform(get("/admin/usuarios/1/direcciones")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].calle").value("Calle 1"))
                    .andExpect(jsonPath("$[1].calle").value("Calle 2"));

            verify(direccionService, times(1)).getDireccionesByUsuarioId(1L);
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("GET /admin/usuarios/{idUsuario}/direcciones - Rol ADMIN: Debería retornar 404 Not Found cuando el usuario no existe")
        void getAllDireccionByUsuarioId_NotFound() throws Exception {
            // Given
            when(direccionService.getDireccionesByUsuarioId(999L))
                    .thenThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.UsuarioNotFoundException("Usuario no encontrado"));

            // When & Then
            mockMvc.perform(get("/admin/usuarios/999/direcciones")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").value("Usuario no encontrado"));

            verify(direccionService, times(1)).getDireccionesByUsuarioId(999L);
        }

        @Test
        @DisplayName("GET /admin/usuarios/{idUsuario}/direcciones - Anónimo: Debería retornar 401 Unauthorized")
        void getAllDireccionByUsuarioId_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(get("/admin/usuarios/1/direcciones")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(direccionService);
        }

        @Test
        @WithMockUser(roles = "CLIENTE")
        @DisplayName("GET /admin/usuarios/{idUsuario}/direcciones - Rol CLIENTE: Debería retornar 403 Forbidden")
        void getAllDireccionByUsuarioId_Forbidden() throws Exception {
            // When & Then
            mockMvc.perform(get("/admin/usuarios/1/direcciones")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isForbidden());

            verifyNoInteractions(direccionService);
        }
    }
}
