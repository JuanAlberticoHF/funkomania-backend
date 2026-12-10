package tfg.funkomania.funkomania_api.controllers;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tfg.funkomania.funkomania_api.AbstractFunkomaniaControllerTest;
import tfg.funkomania.funkomania_api.services.ListaDeseosServiceImpl;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas unitarias para el controlador {@link ListaDeseosController}.
 *
 * <p>Esta clase extiende {@link AbstractFunkomaniaControllerTest} para mockear los beans de seguridad y JWT.</p>
 *
 * @author JuanAlbeticoHF
 * @version 1.0.0
 * @since 1.1.0
 */
@WebMvcTest(ListaDeseosController.class)
@DisplayName("Unit tests for ListaDeseosController")
class ListaDeseosControllerTest extends AbstractFunkomaniaControllerTest {

    @MockitoBean
    private ListaDeseosServiceImpl listaDeseosService;

    @Nested
    @DisplayName("obtenerListaDeseosDelUsuario")
    class ObtenerListaDeseosDelUsuario {

        @Test
        @WithMockUser
        @DisplayName("GET /usuario/lista-deseos/ - Autenticado: Debería retornar 200 OK y la lista de productos deseados cuando el servicio devuelve datos")
        void obtenerListaDeseosDelUsuario_Success() throws Exception {
            // Given
            tfg.funkomania.funkomania_api.dtos.producto_dtos.ProductoDTOId producto1 = new tfg.funkomania.funkomania_api.dtos.producto_dtos.ProductoDTOId(
                    tfg.funkomania.funkomania_api.persistence.entities.Producto.builder()
                            .id(1L)
                            .nombre("Producto 1")
                            .precio(java.math.BigDecimal.valueOf(10.00))
                            .iva(java.math.BigDecimal.valueOf(21.00))
                            .activo(true)
                            .enOferta(false)
                            .descuento(java.math.BigDecimal.valueOf(0.00))
                            .build());
            tfg.funkomania.funkomania_api.dtos.producto_dtos.ProductoDTOId producto2 = new tfg.funkomania.funkomania_api.dtos.producto_dtos.ProductoDTOId(
                    tfg.funkomania.funkomania_api.persistence.entities.Producto.builder()
                            .id(2L)
                            .nombre("Producto 2")
                            .precio(java.math.BigDecimal.valueOf(20.00))
                            .iva(java.math.BigDecimal.valueOf(21.00))
                            .activo(true)
                            .enOferta(false)
                            .descuento(java.math.BigDecimal.valueOf(0.00))
                            .build());
            
            when(listaDeseosService.obtenerListaDeseosDelUsuario()).thenReturn(List.of(producto1, producto2));

            // When & Then
            mockMvc.perform(get("/usuario/lista-deseos/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].id").value(1))
                    .andExpect(jsonPath("$[0].nombre").value("Producto 1"))
                    .andExpect(jsonPath("$[1].id").value(2))
                    .andExpect(jsonPath("$[1].nombre").value("Producto 2"));

            verify(listaDeseosService, times(1)).obtenerListaDeseosDelUsuario();
        }

        @Test
        @DisplayName("GET /usuario/lista-deseos/ - Anónimo: Debería retornar 401 Unauthorized cuando el usuario no está autenticado")
        void obtenerListaDeseosDelUsuario_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(get("/usuario/lista-deseos/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(listaDeseosService);
        }

        @Test
        @WithMockUser
        @DisplayName("GET /usuario/lista-deseos/ - Autenticado: Debería retornar 404 Not Found con ProblemDetail cuando el usuario no existe")
        void obtenerListaDeseosDelUsuario_NotFound() throws Exception {
            // Given
            when(listaDeseosService.obtenerListaDeseosDelUsuario())
                    .thenThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.UsuarioNotFoundException("Usuario no encontrado"));

            // When & Then
            mockMvc.perform(get("/usuario/lista-deseos/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").value("Usuario no encontrado"));

            verify(listaDeseosService, times(1)).obtenerListaDeseosDelUsuario();
        }

        @Test
        @WithMockUser
        @DisplayName("GET /usuario/lista-deseos/ - Autenticado: Debería retornar 500 Internal Server Error con ProblemDetail cuando falla el servicio")
        void obtenerListaDeseosDelUsuario_InternalServerError() throws Exception {
            // Given
            when(listaDeseosService.obtenerListaDeseosDelUsuario())
                    .thenThrow(new RuntimeException("Error interno"));

            // When & Then
            mockMvc.perform(get("/usuario/lista-deseos/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").exists());

            verify(listaDeseosService, times(1)).obtenerListaDeseosDelUsuario();
        }
    }

    @Nested
    @DisplayName("addProductoAListaDeseos")
    class AddProductoAListaDeseos {

        @Test
        @WithMockUser
        @DisplayName("POST /usuario/lista-deseos/{idProducto} - Autenticado: Debería retornar 200 OK cuando el producto se añade con éxito")
        void addProductoAListaDeseos_Success() throws Exception {
            // Given
            Long idProducto = 1L;
            doNothing().when(listaDeseosService).agregarProductoListaDeseosDelUsuario(idProducto);

            // When & Then
            mockMvc.perform(post("/usuario/lista-deseos/" + idProducto)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk());

            verify(listaDeseosService, times(1)).agregarProductoListaDeseosDelUsuario(idProducto);
        }

        @Test
        @DisplayName("POST /usuario/lista-deseos/{idProducto} - Anónimo: Debería retornar 401 Unauthorized")
        void addProductoAListaDeseos_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(post("/usuario/lista-deseos/1")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(listaDeseosService);
        }

        @Test
        @WithMockUser
        @DisplayName("POST /usuario/lista-deseos/{idProducto} - Autenticado: Debería retornar 404 Not Found cuando el producto no existe")
        void addProductoAListaDeseos_NotFound() throws Exception {
            // Given
            Long idProducto = 999L;
            doThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.ProductoNotFoundException("No se encontró un producto con el id: 999"))
                    .when(listaDeseosService).agregarProductoListaDeseosDelUsuario(idProducto);

            // When & Then
            mockMvc.perform(post("/usuario/lista-deseos/" + idProducto)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").value("No se encontró un producto con el id: 999"));

            verify(listaDeseosService, times(1)).agregarProductoListaDeseosDelUsuario(idProducto);
        }

        @Test
        @WithMockUser
        @DisplayName("POST /usuario/lista-deseos/{idProducto} - Autenticado: Debería retornar 409 Conflict cuando el producto ya está en la lista de deseos")
        void addProductoAListaDeseos_Conflict() throws Exception {
            // Given
            Long idProducto = 1L;
            doThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.ProductoYaEnListaDeseadosException("El producto ya está en la lista"))
                    .when(listaDeseosService).agregarProductoListaDeseosDelUsuario(idProducto);

            // When & Then
            mockMvc.perform(post("/usuario/lista-deseos/" + idProducto)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isConflict())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(409))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").value("El producto ya está en la lista"));

            verify(listaDeseosService, times(1)).agregarProductoListaDeseosDelUsuario(idProducto);
        }

        @Test
        @WithMockUser
        @DisplayName("POST /usuario/lista-deseos/{idProducto} - Autenticado: Debería retornar 500 Internal Server Error cuando falla el servicio")
        void addProductoAListaDeseos_InternalServerError() throws Exception {
            // Given
            Long idProducto = 1L;
            doThrow(new RuntimeException("Error interno"))
                    .when(listaDeseosService).agregarProductoListaDeseosDelUsuario(idProducto);

            // When & Then
            mockMvc.perform(post("/usuario/lista-deseos/" + idProducto)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").exists());

            verify(listaDeseosService, times(1)).agregarProductoListaDeseosDelUsuario(idProducto);
        }
    }

    @Nested
    @DisplayName("eliminarProductoDeListaDeseos")
    class EliminarProductoDeListaDeseos {

        @Test
        @WithMockUser
        @DisplayName("DELETE /usuario/lista-deseos/{idProducto} - Autenticado: Debería retornar 200 OK cuando el producto se elimina con éxito")
        void eliminarProductoDeListaDeseos_Success() throws Exception {
            // Given
            Long idProducto = 1L;
            doNothing().when(listaDeseosService).eliminarProductoListaDeseosDelUsuario(idProducto);

            // When & Then
            mockMvc.perform(delete("/usuario/lista-deseos/" + idProducto)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk());

            verify(listaDeseosService, times(1)).eliminarProductoListaDeseosDelUsuario(idProducto);
        }

        @Test
        @DisplayName("DELETE /usuario/lista-deseos/{idProducto} - Anónimo: Debería retornar 401 Unauthorized")
        void eliminarProductoDeListaDeseos_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(delete("/usuario/lista-deseos/1")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(listaDeseosService);
        }

        @Test
        @WithMockUser
        @DisplayName("DELETE /usuario/lista-deseos/{idProducto} - Autenticado: Debería retornar 404 Not Found cuando el producto no existe en la lista")
        void eliminarProductoDeListaDeseos_NotFound() throws Exception {
            // Given
            Long idProducto = 999L;
            doThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.ProductoNotFoundException("El producto con id: 999 no existe en la lista de deseos"))
                    .when(listaDeseosService).eliminarProductoListaDeseosDelUsuario(idProducto);

            // When & Then
            mockMvc.perform(delete("/usuario/lista-deseos/" + idProducto)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").value("El producto con id: 999 no existe en la lista de deseos"));

            verify(listaDeseosService, times(1)).eliminarProductoListaDeseosDelUsuario(idProducto);
        }

        @Test
        @WithMockUser
        @DisplayName("DELETE /usuario/lista-deseos/{idProducto} - Autenticado: Debería retornar 500 Internal Server Error cuando falla el servicio")
        void eliminarProductoDeListaDeseos_InternalServerError() throws Exception {
            // Given
            Long idProducto = 1L;
            doThrow(new RuntimeException("Error interno"))
                    .when(listaDeseosService).eliminarProductoListaDeseosDelUsuario(idProducto);

            // When & Then
            mockMvc.perform(delete("/usuario/lista-deseos/" + idProducto)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").exists());

            verify(listaDeseosService, times(1)).eliminarProductoListaDeseosDelUsuario(idProducto);
        }
    }
}
