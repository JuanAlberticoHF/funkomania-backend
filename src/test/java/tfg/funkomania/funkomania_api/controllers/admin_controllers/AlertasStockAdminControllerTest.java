package tfg.funkomania.funkomania_api.controllers.admin_controllers;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tfg.funkomania.funkomania_api.AbstractFunkomaniaControllerTest;
import tfg.funkomania.funkomania_api.controllers.NotificacionController;
import tfg.funkomania.funkomania_api.services.AlertasStockServiceImpl;
import org.springframework.security.test.context.support.WithMockUser;
import tfg.funkomania.funkomania_api.persistence.entities.VistaAdminAlertasStockDTOId;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas unitarias para el controlador {@link AlertasStockAdminController}.
 *
 * <p>Esta clase extiende {@link AbstractFunkomaniaControllerTest} para mockear los beans de seguridad y JWT.</p>
 *
 * @author JuanAlbeticoHF
 * @version 1.0.0
 * @since 1.1.0
 */
@WebMvcTest(AlertasStockAdminController.class)
@DisplayName("Unit tests for AlertasStockAdminController")
class AlertasStockAdminControllerTest extends AbstractFunkomaniaControllerTest {

    @MockitoBean
    private AlertasStockServiceImpl alertasStockService;

    @Nested
    @DisplayName("getAlertasStock")
    class GetAlertasStock {

        @Test
        @DisplayName("GET /admin/alertas-stock/ - Rol ADMIN: Debería retornar 200 OK y la lista de alertas de stock cuando el servicio devuelve datos")
        @WithMockUser(roles = "ADMIN")
        void getAlertasStock_Success() throws Exception {
            // Given
            VistaAdminAlertasStockDTOId alerta1 = VistaAdminAlertasStockDTOId.builder()
                    .idProducto(1L)
                    .nombre("Producto 1")
                    .stock(5)
                    .idCategoria(10L)
                    .prioridad("Alta")
                    .build();
            VistaAdminAlertasStockDTOId alerta2 = VistaAdminAlertasStockDTOId.builder()
                    .idProducto(2L)
                    .nombre("Producto 2")
                    .stock(2)
                    .idCategoria(10L)
                    .prioridad("Media")
                    .build();

            when(alertasStockService.obtenerAlertasStock()).thenReturn(List.of(alerta1, alerta2));

            // When & Then
            mockMvc.perform(get("/admin/alertas-stock/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].idProducto").value(1))
                    .andExpect(jsonPath("$[0].nombre").value("Producto 1"))
                    .andExpect(jsonPath("$[1].idProducto").value(2))
                    .andExpect(jsonPath("$[1].nombre").value("Producto 2"));

            verify(alertasStockService, times(1)).obtenerAlertasStock();
        }

        @Test
        @DisplayName("GET /admin/alertas-stock/ - Rol ADMIN: Debería retornar 200 OK y lista vacía cuando no hay alertas")
        @WithMockUser(roles = "ADMIN")
        void getAlertasStock_EmptyList() throws Exception {
            // Given
            when(alertasStockService.obtenerAlertasStock()).thenReturn(List.of());

            // When & Then
            mockMvc.perform(get("/admin/alertas-stock/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.length()").value(0));

            verify(alertasStockService, times(1)).obtenerAlertasStock();
        }

        @Test
        @DisplayName("GET /admin/alertas-stock/ - Anónimo: Debería retornar 401 Unauthorized")
        void getAlertasStock_Unauthorized() throws Exception {
            // Given
            // No user provided (Anonymous)

            // When & Then
            mockMvc.perform(get("/admin/alertas-stock/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(alertasStockService);
        }

        @Test
        @DisplayName("GET /admin/alertas-stock/ - Rol CLIENTE: Debería retornar 403 Forbidden")
        @WithMockUser(roles = "CLIENTE")
        void getAlertasStock_Forbidden() throws Exception {
            // Given
            // User with CLIENTE role

            // When & Then
            mockMvc.perform(get("/admin/alertas-stock/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isForbidden());

            verifyNoInteractions(alertasStockService);
        }

        @Test
        @DisplayName("GET /admin/alertas-stock/ - Rol ADMIN: Debería retornar 500 Internal Server Error con ProblemDetail cuando falla el servicio")
        @WithMockUser(roles = "ADMIN")
        void getAlertasStock_InternalServerError() throws Exception {
            // Given
            when(alertasStockService.obtenerAlertasStock())
                    .thenThrow(new RuntimeException("Error interno del servidor"));

            // When & Then
            mockMvc.perform(get("/admin/alertas-stock/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").exists());

            verify(alertasStockService, times(1)).obtenerAlertasStock();
        }
    }
}
