package tfg.funkomania.funkomania_api.controllers;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tfg.funkomania.funkomania_api.AbstractFunkomaniaControllerTest;
import tfg.funkomania.funkomania_api.dtos.metodoPago_dtos.MetodoPagoDTOId;
import tfg.funkomania.funkomania_api.services.MetodoPagoServiceImpl;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas unitarias para el controlador {@link MetodoPagoController}.
 *
 * <p>Esta clase extiende {@link AbstractFunkomaniaControllerTest} para mockear los beans de seguridad y JWT.</p>
 *
 * @author JuanAlbeticoHF
 * @version 1.0.0
 * @since 1.1.0
 */
@WebMvcTest(MetodoPagoController.class)
class MetodoPagoControllerTest extends AbstractFunkomaniaControllerTest {

    @MockitoBean
    private MetodoPagoServiceImpl metodoPagoService;

    @Nested
    @DisplayName("Pruebas para el endpoint GET /metodos-pago/")
    class ObtenerMetodosPagoActivosTests {

        @Test
        @DisplayName("GET /metodo-pago/ - Publico: Debería retornar 200 OK y la lista de método de pago activos cuando el servicio devuelve datos")
        void obtenerMetodosPagoActivos_Success() throws Exception {
            // Given

            MetodoPagoDTOId metodoPago1 = MetodoPagoDTOId.builder()
                    .id(1L)
                    .nombre("Tarjeta de Crédito")
                    .activo(true)
                    .build();

            MetodoPagoDTOId metodoPago2 = MetodoPagoDTOId.builder()
                    .id(2L)
                    .nombre("PayPal")
                    .activo(true)
                    .build();

            MetodoPagoDTOId metodoPago3 = MetodoPagoDTOId.builder()
                    .id(3L)
                    .nombre("Transferencia Bancaria")
                    .activo(true)
                    .build();

            when(metodoPagoService.obtenerMetodosPagoActivos()).thenReturn(List.of(metodoPago1, metodoPago2, metodoPago3));

            // When & Then
            mockMvc.perform(get("/metodos-pago/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.length()").value(3))
                    .andExpect(jsonPath("$[0].id").value(1))
                    .andExpect(jsonPath("$[0].nombre").value("Tarjeta de Crédito"))
                    .andExpect(jsonPath("$[0].activo").value(true))
                    .andExpect(jsonPath("$[1].id").value(2))
                    .andExpect(jsonPath("$[1].nombre").value("PayPal"))
                    .andExpect(jsonPath("$[1].activo").value(true))
                    .andExpect(jsonPath("$[2].id").value(3))
                    .andExpect(jsonPath("$[2].nombre").value("Transferencia Bancaria"))
                    .andExpect(jsonPath("$[2].activo").value(true));

            verify(metodoPagoService, times(1)).obtenerMetodosPagoActivos();
        }

        @Test
        @DisplayName("GET /metodo-pago/ - Publico: Debería retornar 200 OK y la lista vacía cuando el servicio no devuelve datos")
        void obtenerMetodosPagoActivos_EmptyList() throws Exception {
            // Given
            when(metodoPagoService.obtenerMetodosPagoActivos()).thenReturn(List.of());
            // When & Then
            mockMvc.perform(get("/metodos-pago/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.length()").value(0));

            verify(metodoPagoService, times(1)).obtenerMetodosPagoActivos();
        }

        @Test
        @DisplayName("GET /metodo-pago/ - Publico: Debería retornar 500 (Internal Server Error) cuando el servicio lanza una excepción")
        void obtenerMetodosPagoActivos_InternalError() throws Exception {
            // Given
            when(metodoPagoService.obtenerMetodosPagoActivos()).thenThrow(new RuntimeException("Error interno"));
            // When & Then
            mockMvc.perform(get("/metodos-pago/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.detail").exists());

            verify(metodoPagoService, times(1)).obtenerMetodosPagoActivos();
        }
    }
}