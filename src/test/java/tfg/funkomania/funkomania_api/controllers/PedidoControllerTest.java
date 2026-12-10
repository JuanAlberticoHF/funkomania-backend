package tfg.funkomania.funkomania_api.controllers;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.test.context.support.WithMockUser;
import tfg.funkomania.funkomania_api.AbstractFunkomaniaControllerTest;
import tfg.funkomania.funkomania_api.dtos.pedido_dtos.CrearPedidoRequestDTO;
import tfg.funkomania.funkomania_api.dtos.pedido_dtos.CrearPedidoResponseDTO;
import tfg.funkomania.funkomania_api.dtos.pedido_dtos.PedidoCompletoDTOId;
import tfg.funkomania.funkomania_api.dtos.pedido_dtos.VistaHistorialPedidosUsuarioDTOId;
import tfg.funkomania.funkomania_api.services.PedidoServiceImpl;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas unitarias para el controlador {@link PedidoController}.
 *
 * <p>Esta clase extiende {@link AbstractFunkomaniaControllerTest} para mockear los beans de seguridad y JWT.</p>
 *
 * @author JuanAlbeticoHF
 * @version 1.0.0
 * @since 1.1.0
 */
@WebMvcTest(PedidoController.class)
@DisplayName("Unit tests for PedidoController")
class PedidoControllerTest extends AbstractFunkomaniaControllerTest {

    @MockitoBean
    private PedidoServiceImpl pedidoService;

    @Nested
    @DisplayName("crearPedido")
    class CrearPedido {

        @Test
        @WithMockUser
        @DisplayName("POST /pedidos/crear-desde-pedido - Autenticado: Debería retornar 201 Created cuando el servicio crea el pedido con éxito")
        void crearPedido_Success() throws Exception {
            // Given
            CrearPedidoRequestDTO request = new CrearPedidoRequestDTO(2L, 1L, "Mi primer pedido");
            CrearPedidoResponseDTO response = new CrearPedidoResponseDTO(100L, "PED-12345", "Pedido creado exitosamente.");
            when(pedidoService.crearPedidoDesdeCarrito(any(CrearPedidoRequestDTO.class))).thenReturn(response);

            // When & Then
            mockMvc.perform(post("/pedidos/crear-desde-pedido")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"idDireccion\": 2, \"idMetodoPago\": 1, \"comentarios\": \"Mi primer pedido\"}"))
                    .andExpect(status().isCreated())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.idPedido").value(100))
                    .andExpect(jsonPath("$.codigoPedido").value("PED-12345"))
                    .andExpect(jsonPath("$.mensaje").value("Pedido creado exitosamente."));

            verify(pedidoService, times(1)).crearPedidoDesdeCarrito(any(CrearPedidoRequestDTO.class));
        }

        @Test
        @WithMockUser
        @DisplayName("POST /pedidos/crear-desde-pedido - Autenticado: Debería retornar 409 Conflict cuando el carrito está vacío")
        void crearPedido_CarritoVacio() throws Exception {
            // Given
            when(pedidoService.crearPedidoDesdeCarrito(any(CrearPedidoRequestDTO.class)))
                    .thenThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.CarritoVacioException("El carrito de compras está vacío. No se puede crear un pedido."));

            // When & Then
            mockMvc.perform(post("/pedidos/crear-desde-pedido")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"idDireccion\": 2, \"idMetodoPago\": 1, \"comentarios\": \"Mi primer pedido\"}"))
                    .andExpect(status().isConflict())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(409))
                    .andExpect(jsonPath("$.title").value("No se puede realizar el pedido porque el carrito está vacío."));

            verify(pedidoService, times(1)).crearPedidoDesdeCarrito(any(CrearPedidoRequestDTO.class));
        }

        @Test
        @WithMockUser
        @DisplayName("POST /pedidos/crear-desde-pedido - Autenticado: Debería retornar 404 Not Found cuando no se puede crear el pedido")
        void crearPedido_NotFound() throws Exception {
            // Given
            when(pedidoService.crearPedidoDesdeCarrito(any(CrearPedidoRequestDTO.class)))
                    .thenThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.PedidoNotFoundException("No se pudo crear el pedido. Por favor, inténtalo de nuevo."));

            // When & Then
            mockMvc.perform(post("/pedidos/crear-desde-pedido")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"idDireccion\": 2, \"idMetodoPago\": 1, \"comentarios\": \"Mi primer pedido\"}"))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Pedido no encontrado para el usuario."));

            verify(pedidoService, times(1)).crearPedidoDesdeCarrito(any(CrearPedidoRequestDTO.class));
        }

        @Test
        @DisplayName("POST /pedidos/crear-desde-pedido - Anónimo: Debería retornar 401 Unauthorized")
        void crearPedido_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(post("/pedidos/crear-desde-pedido")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"idDireccion\": 2, \"idMetodoPago\": 1, \"comentarios\": \"Mi primer pedido\"}"))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(pedidoService);
        }
    }

    @Nested
    @DisplayName("obtenerPedidosUsuario")
    class ObtenerPedidosUsuario {

        @Test
        @WithMockUser
        @DisplayName("GET /usuario/pedidos - Autenticado: Debería retornar 200 OK y la lista de pedidos")
        void obtenerPedidosUsuario_Success() throws Exception {
            // Given
            VistaHistorialPedidosUsuarioDTOId pedido1 = new VistaHistorialPedidosUsuarioDTOId();
            pedido1.setIdPedido(1L);
            pedido1.setCodigoPedido("PED-001");
            List<VistaHistorialPedidosUsuarioDTOId> lista = List.of(pedido1);
            
            when(pedidoService.obtenerPedidosUsuario()).thenReturn(lista);

            // When & Then
            mockMvc.perform(get("/usuario/pedidos")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].idPedido").value(1))
                    .andExpect(jsonPath("$[0].codigoPedido").value("PED-001"));

            verify(pedidoService, times(1)).obtenerPedidosUsuario();
        }

        @Test
        @DisplayName("GET /usuario/pedidos - Anónimo: Debería retornar 401 Unauthorized")
        void obtenerPedidosUsuario_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(get("/usuario/pedidos")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(pedidoService);
        }
    }

    @Nested
    @DisplayName("obtenerPedidosUsuarioPorId")
    class ObtenerPedidosUsuarioPorId {

        @Test
        @WithMockUser
        @DisplayName("GET /usuario/pedidos/{idPedido} - Autenticado: Debería retornar 200 OK con los detalles del pedido")
        void obtenerPedidosUsuarioPorId_Success() throws Exception {
            // Given
            PedidoCompletoDTOId pedido = PedidoCompletoDTOId.builder()
                    .idPedido(100L)
                    .idUsuario(1L)
                    .cantidadArticulosDiferentes(2)
                    .totalUnidadesFisicas(5)
                    .baseImponible(java.math.BigDecimal.valueOf(100.0))
                    .totalConIVA(java.math.BigDecimal.valueOf(120.0))
                    .build();
            
            when(pedidoService.obtenerPedidoUsuarioPorId(100L)).thenReturn(pedido);

            // When & Then
            mockMvc.perform(get("/usuario/pedidos/100")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.idPedido").value(100))
                    .andExpect(jsonPath("$.totalConIVA").value(120.0));

            verify(pedidoService, times(1)).obtenerPedidoUsuarioPorId(100L);
        }

        @Test
        @WithMockUser
        @DisplayName("GET /usuario/pedidos/{idPedido} - Autenticado: Debería retornar 404 Not Found cuando el pedido no existe")
        void obtenerPedidosUsuarioPorId_NotFound() throws Exception {
            // Given
            when(pedidoService.obtenerPedidoUsuarioPorId(999L))
                    .thenThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.PedidoNotFoundException("El pedido no existe"));

            // When & Then
            mockMvc.perform(get("/usuario/pedidos/999")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Pedido no encontrado para el usuario."));

            verify(pedidoService, times(1)).obtenerPedidoUsuarioPorId(999L);
        }

        @Test
        @WithMockUser
        @DisplayName("GET /usuario/pedidos/{idPedido} - Autenticado: Debería retornar 400 Bad Request cuando el ID es negativo")
        void obtenerPedidosUsuarioPorId_ValidationError() throws Exception {
            // When & Then
            mockMvc.perform(get("/usuario/pedidos/-1")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(pedidoService);
        }

        @Test
        @DisplayName("GET /usuario/pedidos/{idPedido} - Anónimo: Debería retornar 401 Unauthorized")
        void obtenerPedidosUsuarioPorId_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(get("/usuario/pedidos/100")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(pedidoService);
        }
    }

    @Nested
    @DisplayName("cancelarPedido")
    class CancelarPedido {

        @Test
        @WithMockUser
        @DisplayName("DELETE /usuario/pedidos/{idPedido} - Autenticado: Debería retornar 200 OK cuando el pedido se cancela con éxito")
        void cancelarPedido_Success() throws Exception {
            // Given
            doNothing().when(pedidoService).cancelarPedido(100L);

            // When & Then
            mockMvc.perform(delete("/usuario/pedidos/100"))
                    .andExpect(status().isOk());

            verify(pedidoService, times(1)).cancelarPedido(100L);
        }

        @Test
        @WithMockUser
        @DisplayName("DELETE /usuario/pedidos/{idPedido} - Autenticado: Debería retornar 404 Not Found cuando el pedido no existe")
        void cancelarPedido_NotFound() throws Exception {
            // Given
            doThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.PedidoNotFoundException("El pedido no existe"))
                    .when(pedidoService).cancelarPedido(999L);

            // When & Then
            mockMvc.perform(delete("/usuario/pedidos/999"))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Pedido no encontrado para el usuario."));

            verify(pedidoService, times(1)).cancelarPedido(999L);
        }

        @Test
        @WithMockUser
        @DisplayName("DELETE /usuario/pedidos/{idPedido} - Autenticado: Debería retornar 409 Conflict cuando el pedido no pertenece al usuario")
        void cancelarPedido_Forbidden() throws Exception {
            // Given
            doThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.CancelacionPedidoException("El pedido no pertenece al usuario autenticado"))
                    .when(pedidoService).cancelarPedido(200L);

            // When & Then
            mockMvc.perform(delete("/usuario/pedidos/200"))
                    .andExpect(status().isConflict())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(409))
                    .andExpect(jsonPath("$.title").value("No se puede cancelar el pedido"));

            verify(pedidoService, times(1)).cancelarPedido(200L);
        }

        @Test
        @DisplayName("DELETE /usuario/pedidos/{idPedido} - Anónimo: Debería retornar 401 Unauthorized")
        void cancelarPedido_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(delete("/usuario/pedidos/100"))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(pedidoService);
        }
    }
}
