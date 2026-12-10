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
import tfg.funkomania.funkomania_api.dtos.pedido_dtos.*;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.*;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.InsufficientStockException;
import tfg.funkomania.funkomania_api.persistence.enums.EstadoPedidoEnum;
import tfg.funkomania.funkomania_api.persistence.enums.EstadoPagoEnum;
import tfg.funkomania.funkomania_api.services.PedidoServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas unitarias para el controlador {@link PedidoAdminController}.
 *
 * <p>Esta clase extiende {@link AbstractFunkomaniaControllerTest} para mockear los beans de seguridad y JWT.</p>
 *
 * @author JuanAlbeticoHF
 * @version 1.0.0
 * @since 1.1.0
 */
@WebMvcTest(PedidoAdminController.class)
@DisplayName("Unit tests for PedidoAdminController")
class PedidoAdminControllerTest extends AbstractFunkomaniaControllerTest {

    @MockitoBean
    private PedidoServiceImpl pedidoService;

    @Nested
    @DisplayName("getAllPedidosAdmin")
    class GetAllPedidosAdmin {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("GET /admin/pedidos/ - Rol ADMIN: Debería retornar 200 OK y la lista de pedidos cuando el servicio devuelve datos")
        void getAllPedidosAdmin_Success() throws Exception {
            // Given
            VistaPedidosAdminDTOId dto = VistaPedidosAdminDTOId.builder()
                    .idPedido(1L)
                    .codigoPedido("PED-123")
                    .emailUsuario("user@example.com")
                    .nombreUsuario("Juan")
                    .fechaPedido(LocalDateTime.now())
                    .estadoPedido(EstadoPedidoEnum.PENDIENTE)
                    .estadoPago(EstadoPagoEnum.PENDIENTE)
                    .metodoPago("Tarjeta")
                    .build();

            when(pedidoService.getAllPedidosAdmin(any(), any(), any(), any(), any(), any(), any()))
                    .thenReturn(List.of(dto));

            // When & Then
            mockMvc.perform(get("/admin/pedidos/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$.[0].idPedido").value(1))
                    .andExpect(jsonPath("$.[0].codigoPedido").value("PED-123"))
                    .andExpect(jsonPath("$.[0].emailUsuario").value("user@example.com"))
                    .andExpect(jsonPath("$.[0].nombreUsuario").value("Juan"))
                    .andExpect(jsonPath("$.[0].estadoPedido").value("PENDIENTE"))
                    .andExpect(jsonPath("$.[0].estadoPago").value("PENDIENTE"))
                    .andExpect(jsonPath("$.[0].metodoPago").value("Tarjeta"));

            verify(pedidoService, times(1)).getAllPedidosAdmin(any(), any(), any(), any(), any(), any(), any());
        }

        @Test
        @DisplayName("GET /admin/pedidos/ - Anónimo: Debería retornar 401 Unauthorized")
        void getAllPedidosAdmin_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(get("/admin/pedidos/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(pedidoService);
        }

        @Test
        @WithMockUser(roles = "CLIENTE")
        @DisplayName("GET /admin/pedidos/ - Rol CLIENTE: Debería retornar 403 Forbidden")
        void getAllPedidosAdmin_Forbidden() throws Exception {
            // When & Then
            mockMvc.perform(get("/admin/pedidos/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isForbidden());

            verifyNoInteractions(pedidoService);
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("GET /admin/pedidos/ - Rol ADMIN: Debería retornar 500 Internal Server Error cuando falla el servicio")
        void getAllPedidosAdmin_InternalServerError() throws Exception {
            // Given
            when(pedidoService.getAllPedidosAdmin(any(), any(), any(), any(), any(), any(), any()))
                    .thenThrow(new RuntimeException("Error interno"));

            // When & Then
            mockMvc.perform(get("/admin/pedidos/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").exists());

            verify(pedidoService, times(1)).getAllPedidosAdmin(any(), any(), any(), any(), any(), any(), any());
        }
    }

    @Nested
    @DisplayName("obtenerPedidoUsuarioPorId")
    class ObtenerPedidoUsuarioPorId {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("GET /admin/pedidos/{idPedido} - Rol ADMIN: Debería retornar 200 OK y los detalles del pedido cuando el pedido existe")
        void obtenerPedidoUsuarioPorId_Success() throws Exception {
            // Given
            Long idPedido = 1L;
            PedidoCompletoDTOId dto = PedidoCompletoDTOId.builder()
                    .idPedido(idPedido)
                    .idUsuario(1L)
                    .cantidadArticulosDiferentes(2)
                    .totalUnidadesFisicas(5)
                    .baseImponible(new BigDecimal("100.00"))
                    .totalConIVA(new BigDecimal("121.00"))
                    .build();

            when(pedidoService.obtenerPedidoEnAdminPorId(idPedido)).thenReturn(dto);

            // When & Then
            mockMvc.perform(get("/admin/pedidos/{idPedido}", idPedido)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.idPedido").value(idPedido))
                    .andExpect(jsonPath("$.idUsuario").value(1L))
                    .andExpect(jsonPath("$.cantidadArticulosDiferentes").value(2))
                    .andExpect(jsonPath("$.totalUnidadesFisicas").value(5))
                    .andExpect(jsonPath("$.baseImponible").value(100.00))
                    .andExpect(jsonPath("$.totalConIVA").value(121.00));

            verify(pedidoService, times(1)).obtenerPedidoEnAdminPorId(idPedido);
        }

        @Test
        @DisplayName("GET /admin/pedidos/{idPedido} - Anónimo: Debería retornar 401 Unauthorized")
        void obtenerPedidoUsuarioPorId_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(get("/admin/pedidos/{idPedido}", 1L)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(pedidoService);
        }

        @Test
        @WithMockUser(roles = "CLIENTE")
        @DisplayName("GET /admin/pedidos/{idPedido} - Rol CLIENTE: Debería retornar 403 Forbidden")
        void obtenerPedidoUsuarioPorId_Forbidden() throws Exception {
            // When & Then
            mockMvc.perform(get("/admin/pedidos/{idPedido}", 1L)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isForbidden());

            verifyNoInteractions(pedidoService);
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("GET /admin/pedidos/{idPedido} - Rol ADMIN: Debería retornar 404 Not Found cuando el pedido no existe")
        void obtenerPedidoUsuarioPorId_NotFound() throws Exception {
            // Given
            Long idPedido = 999L;
            when(pedidoService.obtenerPedidoEnAdminPorId(idPedido))
                    .thenThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.PedidoNotFoundException("Pedido no encontrado"));

            // When & Then
            mockMvc.perform(get("/admin/pedidos/{idPedido}", idPedido)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").value("Pedido no encontrado"));

            verify(pedidoService, times(1)).obtenerPedidoEnAdminPorId(idPedido);
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("GET /admin/pedidos/{idPedido} - Rol ADMIN: Debería retornar 500 Internal Server Error cuando falla el servicio")
        void obtenerPedidoUsuarioPorId_InternalServerError() throws Exception {
            // Given
            Long idPedido = 1L;
            when(pedidoService.obtenerPedidoEnAdminPorId(idPedido))
                    .thenThrow(new RuntimeException("Error interno"));

            // When & Then
            mockMvc.perform(get("/admin/pedidos/{idPedido}", idPedido)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").exists());

            verify(pedidoService, times(1)).obtenerPedidoEnAdminPorId(idPedido);
        }
    }

    @Nested
    @DisplayName("crearPedidoParaUsuario")
    class CrearPedidoParaUsuario {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("POST /admin/pedidos/ - Rol ADMIN: Debería retornar 201 Created y crear un pedido correctamente")
        void crearPedidoParaUsuario_Success() throws Exception {
            // Given
            String requestJson = """
                    {
                        "idUsuario": 2,
                        "idDireccion": 2,
                        "idMetodoPago": 2,
                        "estadoPedido": "PENDIENTE",
                        "estadoPago": "PENDIENTE",
                        "comentarios": "Pedido manual",
                        "productos": [
                            {
                                "idProducto": 1,
                                "precioUnitarioSinIVA": 20,
                                "iva": 21,
                                "cantidad": 1
                            }
                        ]
                    }
                    """;

            doNothing().when(pedidoService).crearPedidoParaUsuario(any(CrearPedidoAdminRequestDTO.class));

            // When & Then
            mockMvc.perform(post("/admin/pedidos/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isCreated());

            verify(pedidoService, times(1)).crearPedidoParaUsuario(any(CrearPedidoAdminRequestDTO.class));
        }

        @Test
        @DisplayName("POST /admin/pedidos/ - Anónimo: Debería retornar 401 Unauthorized")
        void crearPedidoParaUsuario_Unauthorized() throws Exception {
            mockMvc.perform(post("/admin/pedidos/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(pedidoService);
        }

        @Test
        @WithMockUser(roles = "CLIENTE")
        @DisplayName("POST /admin/pedidos/ - Rol CLIENTE: Debería retornar 403 Forbidden")
        void crearPedidoParaUsuario_Forbidden() throws Exception {
            mockMvc.perform(post("/admin/pedidos/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isForbidden());

            verifyNoInteractions(pedidoService);
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("POST /admin/pedidos/ - Rol ADMIN: Debería retornar 400 Bad Request cuando el payload es inválido")
        void crearPedidoParaUsuario_ValidationError() throws Exception {
            // Given - ID de producto negativo
            String requestJson = """
                    {
                        "idUsuario": -1,
                        "idDireccion": 2,
                        "idMetodoPago": 2,
                        "estadoPedido": "PENDIENTE",
                        "estadoPago": "PENDIENTE",
                        "comentarios": "Test",
                        "productos": []
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/admin/pedidos/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").exists());

            verifyNoInteractions(pedidoService);
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("POST /admin/pedidos/ - Rol ADMIN: Debería retornar 404 Not Found cuando los IDs no existen")
        void crearPedidoParaUsuario_NotFound() throws Exception {
            // Given
            String requestJson = """
                    {
                        "idUsuario": 999,
                        "idDireccion": 999,
                        "idMetodoPago": 999,
                        "estadoPedido": "PENDIENTE",
                        "estadoPago": "PENDIENTE",
                        "comentarios": "Test",
                        "productos": []
                    }
                    """;

            doThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.UsuarioNotFoundException("Usuario no encontrado"))
                    .when(pedidoService).crearPedidoParaUsuario(any(CrearPedidoAdminRequestDTO.class));

            // When & Then
            mockMvc.perform(post("/admin/pedidos/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").exists());

            verify(pedidoService, times(1)).crearPedidoParaUsuario(any(CrearPedidoAdminRequestDTO.class));
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("POST /admin/pedidos/ - Rol ADMIN: Debería lanzar InsufficientStockException")
        void crearPedidoParaUsuario_InsufficientStock() throws Exception {
            // Given
            String requestJson = """
                    {
                        "idUsuario": 2,
                        "idDireccion": 2,
                        "idMetodoPago": 2,
                        "estadoPedido": "PENDIENTE",
                        "estadoPago": "PENDIENTE",
                        "comentarios": "Test",
                        "productos": [
                            {
                                "idProducto": 1,
                                "precioUnitarioSinIVA": 20,
                                "iva": 21,
                                "cantidad": 9999
                            }
                        ]
                    }
                    """;

            doThrow(new InsufficientStockException("No se puede realizar el pedido porque no hay suficiente stock del producto."))
                    .when(pedidoService).crearPedidoParaUsuario(any(CrearPedidoAdminRequestDTO.class));

            // When & Then
            mockMvc.perform(post("/admin/pedidos/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isConflict())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(409))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").value("No se puede realizar el pedido porque no hay suficiente stock del producto."));

            verify(pedidoService, times(1)).crearPedidoParaUsuario(any(CrearPedidoAdminRequestDTO.class));
        }
    }

    @Nested
    @DisplayName("actualizarPedido")
    class ActualizarPedido {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("PUT /admin/pedidos/{idPedido} - Rol ADMIN: Debería retornar 200 OK y el pedido actualizado")
        void actualizarPedido_Success() throws Exception {
            // Given
            Long idPedido = 1L;
            String requestJson = """
                    {
                        "estadoPedido": "PROCESANDO",
                        "estadoPago": "PAGADO",
                        "idMetodoPago": 2,
                        "comentarios": "Actualizado"
                    }
                    """;
            PedidoCompletoDTOId dto = PedidoCompletoDTOId.builder()
                    .idPedido(idPedido)
                    .idUsuario(1L)
                    .cantidadArticulosDiferentes(2)
                    .totalUnidadesFisicas(5)
                    .baseImponible(new BigDecimal("100.00"))
                    .totalConIVA(new BigDecimal("121.00"))
                    .build();

            when(pedidoService.actualizarDatosPedido(eq(idPedido), any(AdminUpdatePedidoRequestDTO.class)))
                    .thenReturn(dto);

            // When & Then
            mockMvc.perform(put("/admin/pedidos/{idPedido}", idPedido)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.idPedido").value(idPedido));

            verify(pedidoService, times(1)).actualizarDatosPedido(eq(idPedido), any(AdminUpdatePedidoRequestDTO.class));
        }

        @Test
        @DisplayName("PUT /admin/pedidos/{idPedido} - Anónimo: Debería retornar 401 Unauthorized")
        void actualizarPedido_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(put("/admin/pedidos/{idPedido}", 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(pedidoService);
        }

        @Test
        @WithMockUser(roles = "CLIENTE")
        @DisplayName("PUT /admin/pedidos/{idPedido} - Rol CLIENTE: Debería retornar 403 Forbidden")
        void actualizarPedido_Forbidden() throws Exception {
            // When & Then
            mockMvc.perform(put("/admin/pedidos/{idPedido}", 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isForbidden());

            verifyNoInteractions(pedidoService);
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("PUT /admin/pedidos/{idPedido} - Rol ADMIN: Debería retornar 400 Bad Request cuando los datos son inválidos")
        void actualizarPedido_ValidationError() throws Exception {
            // Given - ID de usuario negativo
            String requestJson = """
                    {
                        "estadoPedido": "PROCESANDO",
                        "estadoPago": "PAGADO",
                        "idMetodoPago": -1,
                        "comentarios": "Test"
                    }
                    """;

            // When & Then
            mockMvc.perform(put("/admin/pedidos/{idPedido}", 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").exists());

            verifyNoInteractions(pedidoService);
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("PUT /admin/pedidos/{idPedido} - Rol ADMIN: Debería retornar 404 Not Found cuando el pedido no existe")
        void actualizarPedido_NotFound() throws Exception {
            // Given
            Long idPedido = 999L;
            String requestJson = """
                    {
                        "estadoPedido": "PROCESANDO"
                    }
                    """;
            when(pedidoService.actualizarDatosPedido(eq(idPedido), any(AdminUpdatePedidoRequestDTO.class)))
                    .thenThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.PedidoNotFoundException("No encontrado"));

            // When & Then
            mockMvc.perform(put("/admin/pedidos/{idPedido}", idPedido)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

            verify(pedidoService, times(1)).actualizarDatosPedido(eq(idPedido), any(AdminUpdatePedidoRequestDTO.class));
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("PUT /admin/pedidos/{idPedido} - Rol ADMIN: Debería retornar 500 Internal Server Error cuando falla el servicio")
        void actualizarPedido_InternalServerError() throws Exception {
            // Given
            Long idPedido = 1L;
            String requestJson = """
                    {
                        "estadoPedido": "PROCESANDO"
                    }
                    """;
            when(pedidoService.actualizarDatosPedido(eq(idPedido), any(AdminUpdatePedidoRequestDTO.class)))
                    .thenThrow(new RuntimeException("Error interno"));

            // When & Then
            mockMvc.perform(put("/admin/pedidos/{idPedido}", idPedido)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").exists());

            verify(pedidoService, times(1)).actualizarDatosPedido(eq(idPedido), any(AdminUpdatePedidoRequestDTO.class));
        }
    }

    @Nested
    @DisplayName("agregarUnNuevoProductoAlPedido")
    class AgregarUnNuevoProductoAlPedido {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("POST /admin/pedidos/{idPedido}/lineas - Rol ADMIN: Debería retornar 200 OK y el pedido actualizado")
        void agregarUnNuevoProductoAlPedido_Success() throws Exception {
            // Given
            Long idPedido = 1L;
            String requestJson = """
                    {
                        "idProducto": 1,
                        "cantidad": 2,
                        "precioUnitarioSinIVA": 20,
                        "IVA": 21
                    }
                    """;
            PedidoCompletoDTOId dto = PedidoCompletoDTOId.builder()
                    .idPedido(idPedido)
                    .idUsuario(1L)
                    .cantidadArticulosDiferentes(3)
                    .totalUnidadesFisicas(7)
                    .baseImponible(new BigDecimal("200.00"))
                    .totalConIVA(new BigDecimal("242.00"))
                    .build();

            when(pedidoService.agregarUnNuevoProductoAlPedido(eq(idPedido), any(AdminAgregarLineaPedidoRequestDTO.class)))
                    .thenReturn(dto);

            // When & Then
            mockMvc.perform(post("/admin/pedidos/{idPedido}/lineas", idPedido)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.idPedido").value(idPedido))
                    .andExpect(jsonPath("$.cantidadArticulosDiferentes").value(3));

            verify(pedidoService, times(1)).agregarUnNuevoProductoAlPedido(eq(idPedido), any(AdminAgregarLineaPedidoRequestDTO.class));
        }

        @Test
        @DisplayName("POST /admin/pedidos/{idPedido}/lineas - Anónimo: Debería retornar 401 Unauthorized")
        void agregarUnNuevoProductoAlPedido_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(post("/admin/pedidos/{idPedido}/lineas", 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(pedidoService);
        }

        @Test
        @WithMockUser(roles = "CLIENTE")
        @DisplayName("POST /admin/pedidos/{idPedido}/lineas - Rol CLIENTE: Debería retornar 403 Forbidden")
        void agregarUnNuevoProductoAlPedido_Forbidden() throws Exception {
            // When & Then
            mockMvc.perform(post("/admin/pedidos/{idPedido}/lineas", 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isForbidden());

            verifyNoInteractions(pedidoService);
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("POST /admin/pedidos/{idPedido}/lineas - Rol ADMIN: Debería retornar 404 Not Found cuando el pedido no existe")
        void agregarUnNuevoProductoAlPedido_NotFound() throws Exception {
            // Given
            Long idPedido = 999L;
            String requestJson = """
                    {
                        "idProducto": 1,
                        "cantidad": 1,
                        "precioUnitarioSinIVA": 20,
                        "IVA": 21
                    }
                    """;
            when(pedidoService.agregarUnNuevoProductoAlPedido(eq(idPedido), any(AdminAgregarLineaPedidoRequestDTO.class)))
                    .thenThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.PedidoNotFoundException("No encontrado"));

            // When & Then
            mockMvc.perform(post("/admin/pedidos/{idPedido}/lineas", idPedido)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

            verify(pedidoService, times(1)).agregarUnNuevoProductoAlPedido(eq(idPedido), any(AdminAgregarLineaPedidoRequestDTO.class));
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("POST /admin/pedidos/{idPedido}/lineas - Rol ADMIN: Debería retornar 400 Bad Request cuando los datos son inválidos")
        void agregarUnNuevoProductoAlPedido_ValidationError() throws Exception {
            // Given - ID de producto negativo
            String requestJson = """
                    {
                        "idProducto": -1,
                        "cantidad": 2,
                        "precioUnitarioSinIVA": 20,
                        "IVA": 21
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/admin/pedidos/{idPedido}/lineas", 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").exists());

            verifyNoInteractions(pedidoService);
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("POST /admin/pedidos/{idPedido}/lineas - Rol ADMIN: Debería lanzar InsufficientStockException")
        void agregarUnNuevoProductoAlPedido_InsufficientStock() throws Exception {
            // Given
            String requestJson = """
                    {
                        "idProducto": 1,
                        "cantidad": 9999,
                        "precioUnitarioSinIVA": 20,
                        "IVA": 21
                    }
                    """;

            doThrow(new InsufficientStockException("No hay suficiente stock del producto."))
                    .when(pedidoService).agregarUnNuevoProductoAlPedido(any(), any());

            // When & Then
            mockMvc.perform(post("/admin/pedidos/{idPedido}/lineas", 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isConflict())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

            verify(pedidoService, times(1)).agregarUnNuevoProductoAlPedido(any(), any());
        }
    }

    @Nested
    @DisplayName("actualizarDatosDetallePedido")
    class ActualizarDatosDetallePedido {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("PUT /admin/pedidos/{idPedido}/lineas/{idProducto} - Rol ADMIN: Debería retornar 200 OK y el pedido actualizado")
        void actualizarDatosDetallePedido_Success() throws Exception {
            // Given
            Long idPedido = 1L;
            Long idProducto = 1L;
            String requestJson = """
                    {
                        "cantidad": 5,
                        "PrecioUnitario_SinIVA": 20,
                        "IVA": 5
                    }
                    """;
            PedidoCompletoDTOId dto = PedidoCompletoDTOId.builder()
                    .idPedido(idPedido)
                    .idUsuario(1L)
                    .cantidadArticulosDiferentes(2)
                    .totalUnidadesFisicas(5)
                    .baseImponible(new BigDecimal("100.00"))
                    .totalConIVA(new BigDecimal("105.00"))
                    .build();

            when(pedidoService.actualizarDatosDetallePedido(eq(idPedido), eq(idProducto), any(AdminUpdateProductoPedidoRequestDTO.class)))
                    .thenReturn(dto);

            // When & Then
            mockMvc.perform(put("/admin/pedidos/{idPedido}/lineas/{idProducto}", idPedido, idProducto)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.idPedido").value(idPedido));

            verify(pedidoService, times(1)).actualizarDatosDetallePedido(eq(idPedido), eq(idProducto), any(AdminUpdateProductoPedidoRequestDTO.class));
        }

        @Test
        @DisplayName("PUT /admin/pedidos/{idPedido}/lineas/{idProducto} - Anónimo: Debería retornar 401 Unauthorized")
        void actualizarDatosDetallePedido_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(put("/admin/pedidos/{idPedido}/lineas/{idProducto}", 1L, 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(pedidoService);
        }

        @Test
        @WithMockUser(roles = "CLIENTE")
        @DisplayName("PUT /admin/pedidos/{idPedido}/lineas/{idProducto} - Rol CLIENTE: Debería retornar 403 Forbidden")
        void actualizarDatosDetallePedido_Forbidden() throws Exception {
            // When & Then
            mockMvc.perform(put("/admin/pedidos/{idPedido}/lineas/{idProducto}", 1L, 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isForbidden());

            verifyNoInteractions(pedidoService);
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("PUT /admin/pedidos/{idPedido}/lineas/{idProducto} - Rol ADMIN: Debería retornar 400 Bad Request cuando los datos son inválidos")
        void actualizarDatosDetallePedido_ValidationError() throws Exception {
            // Given - cantidad negativa (fuera de rango)
            String requestJson = """
                    {
                        "cantidad": -5,
                        "PrecioUnitario_SinIVA": 20,
                        "IVA": 5
                    }
                    """;

            // When & Then
            mockMvc.perform(put("/admin/pedidos/{idPedido}/lineas/{idProducto}", 1L, 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").exists());

            verifyNoInteractions(pedidoService);
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("PUT /admin/pedidos/{idPedido}/lineas/{idProducto} - Rol ADMIN: Debería retornar 404 Not Found cuando la línea no existe")
        void actualizarDatosDetallePedido_NotFound() throws Exception {
            // Given
            Long idPedido = 1L;
            Long idProducto = 999L;
            String requestJson = """
                    {
                        "cantidad": 5,
                        "PrecioUnitario_SinIVA": 20,
                        "IVA": 5
                    }
                    """;
            when(pedidoService.actualizarDatosDetallePedido(eq(idPedido), eq(idProducto), any(AdminUpdateProductoPedidoRequestDTO.class)))
                    .thenThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.DetallePedidoNotFoundException("No encontrado"));

            // When & Then
            mockMvc.perform(put("/admin/pedidos/{idPedido}/lineas/{idProducto}", idPedido, idProducto)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

            verify(pedidoService, times(1)).actualizarDatosDetallePedido(eq(idPedido), eq(idProducto), any(AdminUpdateProductoPedidoRequestDTO.class));
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("PUT /admin/pedidos/{idPedido}/lineas/{idProducto} - Rol ADMIN: Debería lanzar InsufficientStockException")
        void actualizarDatosDetallePedido_InsufficientStock() throws Exception {
            // Given
            String requestJson = """
                    {
                        "cantidad": 9999,
                        "PrecioUnitario_SinIVA": 20,
                        "IVA": 5
                    }
                    """;

            doThrow(new InsufficientStockException("No hay suficiente stock del producto."))
                    .when(pedidoService).actualizarDatosDetallePedido(any(), any(), any());

            // When & Then
            mockMvc.perform(put("/admin/pedidos/{idPedido}/lineas/{idProducto}", 1L, 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isConflict())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

            verify(pedidoService, times(1)).actualizarDatosDetallePedido(any(), any(), any());
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("PUT /admin/pedidos/{idPedido}/lineas/{idProducto} - Rol ADMIN: Debería retornar 500 Internal Server Error cuando falla el servicio")
        void actualizarDatosDetallePedido_InternalServerError() throws Exception {
            // Given
            Long idPedido = 1L;
            Long idProducto = 1L;
            String requestJson = """
                    {
                        "cantidad": 5,
                        "PrecioUnitario_SinIVA": 20,
                        "IVA": 5
                    }
                    """;
            when(pedidoService.actualizarDatosDetallePedido(eq(idPedido), eq(idProducto), any(AdminUpdateProductoPedidoRequestDTO.class)))
                    .thenThrow(new RuntimeException("Error interno"));

            // When & Then
            mockMvc.perform(put("/admin/pedidos/{idPedido}/lineas/{idProducto}", idPedido, idProducto)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").exists());

            verify(pedidoService, times(1)).actualizarDatosDetallePedido(eq(idPedido), eq(idProducto), any(AdminUpdateProductoPedidoRequestDTO.class));
        }
    }

    @Nested
    @DisplayName("eliminarDetallePedido")
    class EliminarDetallePedido {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("DELETE /admin/pedidos/{idPedido}/lineas/{idProducto} - Rol ADMIN: Debería retornar 200 OK tras eliminar la línea")
        void eliminarDetallePedido_Success() throws Exception {
            // Given
            Long idPedido = 1L;
            Long idProducto = 1L;
            doNothing().when(pedidoService).eliminarDetallePedido(idPedido, idProducto);

            // When & Then
            mockMvc.perform(delete("/admin/pedidos/{idPedido}/lineas/{idProducto}", idPedido, idProducto))
                            .andExpect(status().isOk());

            verify(pedidoService, times(1)).eliminarDetallePedido(idPedido, idProducto);
        }

        @Test
        @DisplayName("DELETE /admin/pedidos/{idPedido}/lineas/{idProducto} - Anónimo: Debería retornar 401 Unauthorized")
        void eliminarDetallePedido_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(delete("/admin/pedidos/{idPedido}/lineas/{idProducto}", 1L, 1L))
                            .andExpect(status().isUnauthorized());

            verifyNoInteractions(pedidoService);
        }

        @Test
        @WithMockUser(roles = "CLIENTE")
        @DisplayName("DELETE /admin/pedidos/{idPedido}/lineas/{idProducto} - Rol CLIENTE: Debería retornar 403 Forbidden")
        void eliminarDetallePedido_Forbidden() throws Exception {
            // When & Then
            mockMvc.perform(delete("/admin/pedidos/{idPedido}/lineas/{idProducto}", 1L, 1L))
                            .andExpect(status().isForbidden());

            verifyNoInteractions(pedidoService);
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("DELETE /admin/pedidos/{idPedido}/lineas/{idProducto} - Rol ADMIN: Debería retornar 404 Not Found cuando la línea no existe")
        void eliminarDetallePedido_NotFound() throws Exception {
            // Given
            Long idPedido = 1L;
            Long idProducto = 999L;
            doThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.DetallePedidoNotFoundException("No encontrado"))
                    .when(pedidoService).eliminarDetallePedido(idPedido, idProducto);

            // When & Then
            mockMvc.perform(delete("/admin/pedidos/{idPedido}/lineas/{idProducto}", idPedido, idProducto))
                            .andExpect(status().isNotFound())
                            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

            verify(pedidoService, times(1)).eliminarDetallePedido(idPedido, idProducto);
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("DELETE /admin/pedidos/{idPedido}/lineas/{idProducto} - Rol ADMIN: Debería retornar 500 Internal Server Error cuando falla el servicio")
        void eliminarDetallePedido_InternalServerError() throws Exception {
            // Given
            Long idPedido = 1L;
            Long idProducto = 1L;
            doThrow(new RuntimeException("Error interno"))
                    .when(pedidoService).eliminarDetallePedido(idPedido, idProducto);

            // When & Then
            mockMvc.perform(delete("/admin/pedidos/{idPedido}/lineas/{idProducto}", idPedido, idProducto))
                            .andExpect(status().isInternalServerError())
                            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                            .andExpect(jsonPath("$.status").value(500))
                            .andExpect(jsonPath("$.title").exists())
                            .andExpect(jsonPath("$.detail").exists());

            verify(pedidoService, times(1)).eliminarDetallePedido(idPedido, idProducto);
        }
    }
}
