package tfg.funkomania.funkomania_api.controllers;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tfg.funkomania.funkomania_api.AbstractFunkomaniaControllerTest;
import tfg.funkomania.funkomania_api.dtos.carrito_dtos.VistaCarritoContenidoDTOId;
import tfg.funkomania.funkomania_api.dtos.carrito_dtos.VistaCarritoTotalesContenidoDTOId;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.CarritoNotFoundException;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.ProductoNotFoundException;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.ProductoNotFoundInCarritoException;
import tfg.funkomania.funkomania_api.services.CarritoServiceImpl;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas unitarias para el controlador {@link CarritoController}.
 *
 * <p>Esta clase extiende {@link AbstractFunkomaniaControllerTest} para mockear los beans de seguridad y JWT.</p>
 *
 * @author JuanAlbeticoHF
 * @version 1.0.0
 * @since 1.1.0
 */
@WebMvcTest(CarritoController.class)
@DisplayName("Unit tests for CarritoController")
class CarritoControllerTest extends AbstractFunkomaniaControllerTest {

    @MockitoBean
    private CarritoServiceImpl carritoService;

    @Nested
    @DisplayName("obtenerCarritoDelUsuario")
    class ObtenerCarritoDelUsuario {

        @Test
        @WithMockUser
        @DisplayName("GET /carrito/ - Autenticado: Debería retornar 200 OK y el contenido del carrito cuando el servicio devuelve datos")
        void obtenerCarritoDelUsuario_Success() throws Exception {
            // Given
            VistaCarritoContenidoDTOId item = VistaCarritoContenidoDTOId.builder()
                    .idUsuario(1L)
                    .idCarrito(2L)
                    .idProducto(1L)
                    .producto("Funko Pop Funkomania")
                    .image("image_url.png")
                    .cantidad(1)
                    .precioOriginalSinIVA(java.math.BigDecimal.valueOf(16.99))
                    .enOferta(false)
                    .fechaFinOferta(null)
                    .descuento(java.math.BigDecimal.ZERO)
                    .precioUnitarioSinIVA(java.math.BigDecimal.valueOf(16.99))
                    .ivaPorcentaje(java.math.BigDecimal.valueOf(21))
                    .precioUnitarioConIVA(java.math.BigDecimal.valueOf(20.56))
                    .subtotalPosicion(java.math.BigDecimal.valueOf(20.56))
                    .build();

            VistaCarritoTotalesContenidoDTOId response = VistaCarritoTotalesContenidoDTOId.builder()
                    .idCarrito(2L)
                    .idUsuario(1L)
                    .totalArticulosDiferentes(1)
                    .totalUnidadesFisicas(1)
                    .baseImponible(java.math.BigDecimal.valueOf(16.99))
                    .totalAPagar(java.math.BigDecimal.valueOf(20.56))
                    .items(List.of(item))
                    .build();
            when(carritoService.obtenerCarritoCompletoUsuario()).thenReturn(response);

            // When & Then
            mockMvc.perform(get("/carrito/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.idCarrito").value(2))
                    .andExpect(jsonPath("$.idUsuario").value(1))
                    .andExpect(jsonPath("$.totalAPagar").value(20.56))
                    .andExpect(jsonPath("$.items[0].producto").value("Funko Pop Funkomania"));

            verify(carritoService, times(1)).obtenerCarritoCompletoUsuario();
        }

        @Test
        @DisplayName("GET /carrito/ - Anónimo: Debería retornar 401 Unauthorized")
        void obtenerCarritoDelUsuario_Unauthorized() throws Exception {
            // Given
            // No mock needed

            // When & Then
            mockMvc.perform(get("/carrito/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(carritoService);
        }

        @Test
        @WithMockUser
        @DisplayName("GET /carrito/ - Autenticado: Debería retornar 500 Internal Server Error con ProblemDetail cuando falla el servicio")
        void obtenerCarritoDelUsuario_InternalServerError() throws Exception {
            // Given
            when(carritoService.obtenerCarritoCompletoUsuario())
                    .thenThrow(new RuntimeException("Error interno"));

            // When & Then
            mockMvc.perform(get("/carrito/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").exists());

            verify(carritoService, times(1)).obtenerCarritoCompletoUsuario();
        }
    }

    @Nested
    @DisplayName("agregarProductoAlCarritoDelUsuario")
    class AgregarProductoAlCarritoDelUsuario {

        @Test
        @WithMockUser
        @DisplayName("POST /carrito/{idProducto} - Autenticado: Debería retornar 200 OK cuando el producto es agregado satisfactoriamente")
        void agregarProductoAlCarrito_Success() throws Exception {
            // Given
            VistaCarritoContenidoDTOId item = VistaCarritoContenidoDTOId.builder()
                    .idUsuario(1L)
                    .idCarrito(2L)
                    .idProducto(1L)
                    .producto("Funko Pop Funkomania")
                    .image("image_url.png")
                    .cantidad(2)
                    .precioOriginalSinIVA(java.math.BigDecimal.valueOf(16.99))
                    .enOferta(false)
                    .fechaFinOferta(null)
                    .descuento(java.math.BigDecimal.ZERO)
                    .precioUnitarioSinIVA(java.math.BigDecimal.valueOf(16.99))
                    .ivaPorcentaje(java.math.BigDecimal.valueOf(21))
                    .precioUnitarioConIVA(java.math.BigDecimal.valueOf(20.56))
                    .subtotalPosicion(java.math.BigDecimal.valueOf(41.12))
                    .build();

            VistaCarritoTotalesContenidoDTOId response = VistaCarritoTotalesContenidoDTOId.builder()
                    .idCarrito(2L)
                    .idUsuario(1L)
                    .totalArticulosDiferentes(1)
                    .totalUnidadesFisicas(2)
                    .baseImponible(java.math.BigDecimal.valueOf(16.99))
                    .totalAPagar(java.math.BigDecimal.valueOf(41.12))
                    .items(List.of(item))
                    .build();
            when(carritoService.agregarProductoAlCarrito(1L, 2)).thenReturn(response);

            // When & Then
            mockMvc.perform(post("/carrito/1")
                            .param("cantidad", "2")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.idCarrito").value(2))
                    .andExpect(jsonPath("$.totalUnidadesFisicas").value(2));

            verify(carritoService, times(1)).agregarProductoAlCarrito(1L, 2);
        }

        @Test
        @WithMockUser
        @DisplayName("POST /carrito/{idProducto} - Autenticado: Debería retornar 200 OK cuando se omite la cantidad (valor por defecto 1)")
        void agregarProductoAlCarrito_Success_SinCantidad() throws Exception {
            // Given
            VistaCarritoContenidoDTOId item = VistaCarritoContenidoDTOId.builder()
                    .idUsuario(1L)
                    .idCarrito(2L)
                    .idProducto(1L)
                    .producto("Funko Pop Funkomania")
                    .image("image_url.png")
                    .cantidad(1)
                    .precioOriginalSinIVA(java.math.BigDecimal.valueOf(16.99))
                    .enOferta(false)
                    .fechaFinOferta(null)
                    .descuento(java.math.BigDecimal.ZERO)
                    .precioUnitarioSinIVA(java.math.BigDecimal.valueOf(16.99))
                    .ivaPorcentaje(java.math.BigDecimal.valueOf(21))
                    .precioUnitarioConIVA(java.math.BigDecimal.valueOf(20.56))
                    .subtotalPosicion(java.math.BigDecimal.valueOf(20.56))
                    .build();

            VistaCarritoTotalesContenidoDTOId response = VistaCarritoTotalesContenidoDTOId.builder()
                    .idCarrito(2L)
                    .idUsuario(1L)
                    .totalArticulosDiferentes(1)
                    .totalUnidadesFisicas(1)
                    .baseImponible(java.math.BigDecimal.valueOf(16.99))
                    .totalAPagar(java.math.BigDecimal.valueOf(20.56))
                    .items(List.of(item))
                    .build();
            when(carritoService.agregarProductoAlCarrito(1L, null)).thenReturn(response);

            // When & Then
            mockMvc.perform(post("/carrito/1")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.totalUnidadesFisicas").value(1));

            verify(carritoService, times(1)).agregarProductoAlCarrito(1L, null);
        }

        @Test
        @WithMockUser
        @DisplayName("POST /carrito/{idProducto} - Autenticado: Debería retornar 404 Not Found cuando el producto no existe")
        void agregarProductoAlCarrito_ProductoNoEncontrado() throws Exception {
            // Given
            when(carritoService.agregarProductoAlCarrito(999L, 1))
                    .thenThrow(new ProductoNotFoundException("Producto deseado no encontrado"));

            // When & Then
            mockMvc.perform(post("/carrito/999")
                            .param("cantidad", "1")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").exists());

            verify(carritoService, times(1)).agregarProductoAlCarrito(999L, 1);
        }

        @Test
        @DisplayName("POST /carrito/{idProducto} - Anónimo: Debería retornar 401 Unauthorized")
        void agregarProductoAlCarrito_Unauthorized() throws Exception {
            // Given
            // No mock needed

            // When & Then
            mockMvc.perform(post("/carrito/1")
                            .param("cantidad", "1")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(carritoService);
        }

        @Test
        @WithMockUser
        @DisplayName("POST /carrito/{idProducto} - Autenticado: Debería retornar 500 Internal Server Error con ProblemDetail")
        void agregarProductoAlCarrito_InternalServerError() throws Exception {
            // Given
            when(carritoService.agregarProductoAlCarrito(1L, 1))
                    .thenThrow(new RuntimeException("Error interno"));

            // When & Then
            mockMvc.perform(post("/carrito/1")
                            .param("cantidad", "1")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.title").exists());

            verify(carritoService, times(1)).agregarProductoAlCarrito(1L, 1);
        }
    }

    @Nested
    @DisplayName("actualizarProductoDelCarrito")
    class ActualizarProductoDelCarrito {

        @Test
        @WithMockUser
        @DisplayName("PUT /carrito/{idProducto} - Autenticado: Debería retornar 200 OK cuando la cantidad se actualiza correctamente")
        void actualizarProductoDelCarrito_Success() throws Exception {
            // Given
            VistaCarritoContenidoDTOId item = VistaCarritoContenidoDTOId.builder()
                    .idUsuario(1L)
                    .idCarrito(2L)
                    .idProducto(1L)
                    .producto("Funko Pop Funkomania")
                    .image("image_url.png")
                    .cantidad(3)
                    .precioOriginalSinIVA(java.math.BigDecimal.valueOf(16.99))
                    .enOferta(false)
                    .fechaFinOferta(null)
                    .descuento(java.math.BigDecimal.ZERO)
                    .precioUnitarioSinIVA(java.math.BigDecimal.valueOf(16.99))
                    .ivaPorcentaje(java.math.BigDecimal.valueOf(21))
                    .precioUnitarioConIVA(java.math.BigDecimal.valueOf(20.56))
                    .subtotalPosicion(java.math.BigDecimal.valueOf(61.68))
                    .build();

            VistaCarritoTotalesContenidoDTOId response = VistaCarritoTotalesContenidoDTOId.builder()
                    .idCarrito(2L)
                    .idUsuario(1L)
                    .totalArticulosDiferentes(1)
                    .totalUnidadesFisicas(3)
                    .baseImponible(java.math.BigDecimal.valueOf(16.99))
                    .totalAPagar(java.math.BigDecimal.valueOf(61.68))
                    .items(List.of(item))
                    .build();
            when(carritoService.actualizarCantidadProducto(1L, 3)).thenReturn(response);

            // When & Then
            mockMvc.perform(put("/carrito/1")
                            .param("cantidad", "3")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.totalUnidadesFisicas").value(3));

            verify(carritoService, times(1)).actualizarCantidadProducto(1L, 3);
        }

        @Test
        @WithMockUser
        @DisplayName("PUT /carrito/{idProducto} - Autenticado: Debería retornar 404 Not Found cuando el usuario no tiene carrito")
        void actualizarProductoDelCarrito_CarritoNoEncontrado() throws Exception {
            // Given
            when(carritoService.actualizarCantidadProducto(1L, 3))
                    .thenThrow(new CarritoNotFoundException("Carrito no encontrado"));

            // When & Then
            mockMvc.perform(put("/carrito/1")
                            .param("cantidad", "3")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").exists());

            verify(carritoService, times(1)).actualizarCantidadProducto(1L, 3);
        }

        @Test
        @WithMockUser
        @DisplayName("PUT /carrito/{idProducto} - Autenticado: Debería retornar 404 Not Found cuando el producto no está en el carrito")
        void actualizarProductoDelCarrito_ProductoNoEnCarrito() throws Exception {
            // Given
            when(carritoService.actualizarCantidadProducto(1L, 3))
                    .thenThrow(new ProductoNotFoundInCarritoException("El producto con id 1 no se encuentra en el carrito del usuario"));

            // When & Then
            mockMvc.perform(put("/carrito/1")
                            .param("cantidad", "3")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").exists());

            verify(carritoService, times(1)).actualizarCantidadProducto(1L, 3);
        }

        @Test
        @DisplayName("PUT /carrito/{idProducto} - Anónimo: Debería retornar 401 Unauthorized")
        void actualizarProductoDelCarrito_Unauthorized() throws Exception {
            // Given
            // No mock needed

            // When & Then
            mockMvc.perform(put("/carrito/1")
                            .param("cantidad", "3")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(carritoService);
        }

        @Test
        @WithMockUser
        @DisplayName("PUT /carrito/{idProducto} - Autenticado: Debería retornar 500 Internal Server Error con ProblemDetail")
        void actualizarProductoDelCarrito_InternalServerError() throws Exception {
            // Given
            when(carritoService.actualizarCantidadProducto(1L, 3))
                    .thenThrow(new RuntimeException("Error interno"));

            // When & Then
            mockMvc.perform(put("/carrito/1")
                            .param("cantidad", "3")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.title").exists());

            verify(carritoService, times(1)).actualizarCantidadProducto(1L, 3);
        }
    }

    @Nested
    @DisplayName("eliminarProductoDelCarrito")
    class EliminarProductoDelCarrito {

        @Test
        @WithMockUser
        @DisplayName("DELETE /carrito/{idProducto} - Autenticado: Debería retornar 200 OK cuando el producto se elimina correctamente")
        void eliminarProductoDelCarrito_Success() throws Exception {
            // Given
            VistaCarritoContenidoDTOId item = VistaCarritoContenidoDTOId.builder()
                    .idUsuario(1L)
                    .idCarrito(2L)
                    .idProducto(1L)
                    .producto("Funko Pop Funkomania")
                    .image("image_url.png")
                    .cantidad(1)
                    .precioOriginalSinIVA(java.math.BigDecimal.valueOf(16.99))
                    .enOferta(false)
                    .fechaFinOferta(null)
                    .descuento(java.math.BigDecimal.ZERO)
                    .precioUnitarioSinIVA(java.math.BigDecimal.valueOf(16.99))
                    .ivaPorcentaje(java.math.BigDecimal.valueOf(21))
                    .precioUnitarioConIVA(java.math.BigDecimal.valueOf(20.56))
                    .subtotalPosicion(java.math.BigDecimal.valueOf(20.56))
                    .build();

            VistaCarritoTotalesContenidoDTOId response = VistaCarritoTotalesContenidoDTOId.builder()
                    .idCarrito(2L)
                    .idUsuario(1L)
                    .totalArticulosDiferentes(0)
                    .totalUnidadesFisicas(0)
                    .baseImponible(java.math.BigDecimal.valueOf(0))
                    .totalAPagar(java.math.BigDecimal.valueOf(0))
                    .items(List.of())
                    .build();
            when(carritoService.eliminarProductoDelCarrito(1L)).thenReturn(response);

            // When & Then
            mockMvc.perform(delete("/carrito/1")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.totalArticulosDiferentes").value(0))
                    .andExpect(jsonPath("$.totalUnidadesFisicas").value(0));

            verify(carritoService, times(1)).eliminarProductoDelCarrito(1L);
        }

        @Test
        @WithMockUser
        @DisplayName("DELETE /carrito/{idProducto} - Autenticado: Debería retornar 404 Not Found cuando el usuario no tiene carrito")
        void eliminarProductoDelCarrito_CarritoNoEncontrado() throws Exception {
            // Given
            when(carritoService.eliminarProductoDelCarrito(1L))
                    .thenThrow(new CarritoNotFoundException("Carrito no encontrado"));

            // When & Then
            mockMvc.perform(delete("/carrito/1")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").exists());

            verify(carritoService, times(1)).eliminarProductoDelCarrito(1L);
        }

        @Test
        @WithMockUser
        @DisplayName("DELETE /carrito/{idProducto} - Autenticado: Debería retornar 404 Not Found cuando el producto no está en el carrito")
        void eliminarProductoDelCarrito_ProductoNoEnCarrito() throws Exception {
            // Given
            when(carritoService.eliminarProductoDelCarrito(1L))
                    .thenThrow(new ProductoNotFoundInCarritoException("El producto con id 1 no se encuentra en el carrito del usuario"));

            // When & Then
            mockMvc.perform(delete("/carrito/1")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").exists());

            verify(carritoService, times(1)).eliminarProductoDelCarrito(1L);
        }

        @Test
        @DisplayName("DELETE /carrito/{idProducto} - Anónimo: Debería retornar 401 Unauthorized")
        void eliminarProductoDelCarrito_Unauthorized() throws Exception {
            // Given
            // No mock needed

            // When & Then
            mockMvc.perform(delete("/carrito/1")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(carritoService);
        }

        @Test
        @WithMockUser
        @DisplayName("DELETE /carrito/{idProducto} - Autenticado: Debería retornar 500 Internal Server Error con ProblemDetail")
        void eliminarProductoDelCarrito_InternalServerError() throws Exception {
            // Given
            when(carritoService.eliminarProductoDelCarrito(1L))
                    .thenThrow(new RuntimeException("Error interno"));

            // When & Then
            mockMvc.perform(delete("/carrito/1")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.title").exists());

            verify(carritoService, times(1)).eliminarProductoDelCarrito(1L);
        }
    }

    @Nested
    @DisplayName("vaciarCarritoDelUsuario")
    class VaciarCarritoDelUsuario {

        @Test
        @WithMockUser
        @DisplayName("DELETE /carrito/ - Autenticado: Debería retornar 200 OK cuando el carrito se vacía satisfactoriamente")
        void vaciarCarritoDelUsuario_Success() throws Exception {
            // Given
            VistaCarritoTotalesContenidoDTOId response = VistaCarritoTotalesContenidoDTOId.builder()
                    .idCarrito(2L)
                    .idUsuario(1L)
                    .totalArticulosDiferentes(0)
                    .totalUnidadesFisicas(0)
                    .baseImponible(java.math.BigDecimal.valueOf(0))
                    .totalAPagar(java.math.BigDecimal.valueOf(0))
                    .items(List.of())
                    .build();
            when(carritoService.vaciarCarrito()).thenReturn(response);

            // When & Then
            mockMvc.perform(delete("/carrito/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.totalArticulosDiferentes").value(0))
                    .andExpect(jsonPath("$.totalUnidadesFisicas").value(0));

            verify(carritoService, times(1)).vaciarCarrito();
        }

        @Test
        @WithMockUser
        @DisplayName("DELETE /carrito/ - Autenticado: Debería retornar 404 Not Found cuando el usuario no tiene carrito")
        void vaciarCarritoDelUsuario_CarritoNoEncontrado() throws Exception {
            // Given
            when(carritoService.vaciarCarrito())
                    .thenThrow(new CarritoNotFoundException("Carrito no encontrado"));

            // When & Then
            mockMvc.perform(delete("/carrito/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").exists());

            verify(carritoService, times(1)).vaciarCarrito();
        }

        @Test
        @DisplayName("DELETE /carrito/ - Anónimo: Debería retornar 401 Unauthorized")
        void vaciarCarritoDelUsuario_Unauthorized() throws Exception {
            // Given
            // No mock needed

            // When & Then
            mockMvc.perform(delete("/carrito/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(carritoService);
        }

        @Test
        @WithMockUser
        @DisplayName("DELETE /carrito/ - Autenticado: Debería retornar 500 Internal Server Error con ProblemDetail")
        void vaciarCarritoDelUsuario_InternalServerError() throws Exception {
            // Given
            when(carritoService.vaciarCarrito())
                    .thenThrow(new RuntimeException("Error interno"));

            // When & Then
            mockMvc.perform(delete("/carrito/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.title").exists());

            verify(carritoService, times(1)).vaciarCarrito();
        }
    }
}
