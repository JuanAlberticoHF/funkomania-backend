package tfg.funkomania.funkomania_api.controllers;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tfg.funkomania.funkomania_api.AbstractFunkomaniaControllerTest;
import tfg.funkomania.funkomania_api.dtos.producto_dtos.VistaProductosCatalogoDTOId;
import tfg.funkomania.funkomania_api.services.ProductoServiceImpl;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

/**
 * Pruebas unitarias para el controlador {@link ProductoController}.
 *
 * <p>Esta clase extiende {@link AbstractFunkomaniaControllerTest} para mockear los beans de seguridad y JWT.</p>
 *
 * @author JuanAlbeticoHF
 * @version 1.0.0
 * @since 1.1.0
 */
@WebMvcTest(ProductoController.class)
@DisplayName("Unit tests for ProductoController")
class ProductoControllerTest extends AbstractFunkomaniaControllerTest {

    @MockitoBean
    private ProductoServiceImpl productoService;

    @Nested
    @DisplayName("getAllProductos")
    class GetAllProductos {

        @Test
        @DisplayName("GET /productos/ - Publico: Debería retornar 200 OK y la lista de productos")
        void getAllProductos_Success() throws Exception {
            // Given
            VistaProductosCatalogoDTOId producto = VistaProductosCatalogoDTOId.builder()
                    .id(1L)
                    .nombre("Figura Funkomania")
                    .precioOriginalSinIVA(new BigDecimal("14.99"))
                    .precioOriginalConIVA(new BigDecimal("18.14"))
                    .enOferta(true)
                    .descuento(new BigDecimal("10.00"))
                    .fechaFinOferta(java.time.LocalDateTime.now())
                    .precioFinalSinIVA(new BigDecimal("13.49"))
                    .precioFinalConIVA(new BigDecimal("16.32"))
                    .iva(new BigDecimal("21.00"))
                    .stock(120)
                    .imagen("funko_funkomania.jpg")
                    .descripcion("Descripción de prueba")
                    .activo(true)
                    .idCategoria(1L)
                    .nombreCategoria("Originales")
                    .nombreCategoriaPadre("Padre")
                    .build();

            when(productoService.getAllProductos(any(), any(), any(), any(), any(), any()))
                    .thenReturn(new PageImpl<>(List.of(producto)));

            // When & Then
            mockMvc.perform(get("/productos/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.content[0].nombre").value("Figura Funkomania"))
                    .andExpect(jsonPath("$.content[0].id").value(1));

            verify(productoService, times(1)).getAllProductos(any(), any(), any(), any(), any(), any());
        }

        @Test
        @DisplayName("GET /productos/ - Publico: Debería retornar 200 OK y lista vacía cuando no hay productos")
        void getAllProductos_EmptyList() throws Exception {
            // Given
            when(productoService.getAllProductos(any(), any(), any(), any(), any(), any()))
                    .thenReturn(new PageImpl<>(List.of()));

            // When & Then
            mockMvc.perform(get("/productos/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isEmpty());

            verify(productoService, times(1)).getAllProductos(any(), any(), any(), any(), any(), any());
        }

        @Test
        @DisplayName("GET /productos/ - Publico: Debería retornar 200 OK y la lista de productos con filtros aplicados")
        void getAllProductos_WithFilters() throws Exception {
            // Given
            VistaProductosCatalogoDTOId producto = VistaProductosCatalogoDTOId.builder()
                    .id(1L)
                    .nombre("Figura Funkomania")
                    .precioOriginalSinIVA(new BigDecimal("14.99"))
                    .precioOriginalConIVA(new BigDecimal("18.14"))
                    .enOferta(true)
                    .descuento(new BigDecimal("10.00"))
                    .fechaFinOferta(java.time.LocalDateTime.now())
                    .precioFinalSinIVA(new BigDecimal("13.49"))
                    .precioFinalConIVA(new BigDecimal("16.32"))
                    .iva(new BigDecimal("21.00"))
                    .stock(120)
                    .imagen("funko_funkomania.jpg")
                    .descripcion("Descripción de prueba")
                    .activo(true)
                    .idCategoria(1L)
                    .nombreCategoria("Originales")
                    .nombreCategoriaPadre("Padre")
                    .build();

            when(productoService.getAllProductos(any(), any(), any(), any(), any(), any()))
                    .thenReturn(new PageImpl<>(List.of(producto)));

            // When & Then
            mockMvc.perform(get("/productos/")
                            .param("search", "vibranium")
                            .param("idCategoria", "1")
                            .param("precioMin", "10.0")
                            .param("precioMax", "50.0")
                            .param("oferta", "true")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].nombre").value("Figura Funkomania"));

            verify(productoService, times(1)).getAllProductos(any(), any(), any(), any(), any(), any());
        }

        @Test
        @DisplayName("GET /productos/ - Publico: Debería retornar 400 Bad Request cuando un parámetro de precio es no numérico")
        void getAllProductos_BadRequest_InvalidType() throws Exception {
            // When & Then
            mockMvc.perform(get("/productos/")
                            .param("precioMin", "no-es-numero")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").exists());

            verifyNoInteractions(productoService);
        }
    }

    @Nested
    @DisplayName("getAllProductosOfertas")
    class GetAllProductosOfertas {

        @Test
        @DisplayName("GET /productos/ofertas - Publico: Debería retornar 200 OK y la lista de productos en oferta")
        void getAllProductosOfertas_Success() throws Exception {
            // Given
            VistaProductosCatalogoDTOId producto = VistaProductosCatalogoDTOId.builder()
                    .id(1L)
                    .nombre("Figura Funkomania")
                    .precioOriginalSinIVA(new BigDecimal("14.99"))
                    .precioOriginalConIVA(new BigDecimal("18.14"))
                    .enOferta(true)
                    .descuento(new BigDecimal("10.00"))
                    .fechaFinOferta(java.time.LocalDateTime.now())
                    .precioFinalSinIVA(new BigDecimal("13.49"))
                    .precioFinalConIVA(new BigDecimal("16.32"))
                    .iva(new BigDecimal("21.00"))
                    .stock(120)
                    .imagen("funko_funkomania.jpg")
                    .descripcion("Descripción de prueba")
                    .activo(true)
                    .idCategoria(1L)
                    .nombreCategoria("Originales")
                    .nombreCategoriaPadre("Padre")
                    .build();

            when(productoService.getAllProductosEnOfertaActivos(any(), any(), any(), any(), any()))
                    .thenReturn(new PageImpl<>(List.of(producto)));

            // When & Then
            mockMvc.perform(get("/productos/ofertas")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.content[0].nombre").value("Figura Funkomania"));

            verify(productoService, times(1)).getAllProductosEnOfertaActivos(any(), any(), any(), any(), any());
        }

        @Test
        @DisplayName("GET /productos/ofertas - Publico: Debería retornar 200 OK y lista vacía cuando no hay productos en oferta")
        void getAllProductosOfertas_EmptyList() throws Exception {
            // Given
            when(productoService.getAllProductosEnOfertaActivos(any(), any(), any(), any(), any()))
                    .thenReturn(new PageImpl<>(List.of()));

            // When & Then
            mockMvc.perform(get("/productos/ofertas")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isEmpty());

            verify(productoService, times(1)).getAllProductosEnOfertaActivos(any(), any(), any(), any(), any());
        }

        @Test
        @DisplayName("GET /productos/ofertas - Publico: Debería retornar 200 OK y la lista de productos en oferta con filtros aplicados")
        void getAllProductosOfertas_WithFilters() throws Exception {
            // Given
            VistaProductosCatalogoDTOId producto = VistaProductosCatalogoDTOId.builder()
                    .id(1L)
                    .nombre("Figura Funkomania")
                    .precioOriginalSinIVA(new BigDecimal("14.99"))
                    .precioOriginalConIVA(new BigDecimal("18.14"))
                    .enOferta(true)
                    .descuento(new BigDecimal("10.00"))
                    .fechaFinOferta(java.time.LocalDateTime.now())
                    .precioFinalSinIVA(new BigDecimal("13.49"))
                    .precioFinalConIVA(new BigDecimal("16.32"))
                    .iva(new BigDecimal("21.00"))
                    .stock(120)
                    .imagen("funko_funkomania.jpg")
                    .descripcion("Descripción de prueba")
                    .activo(true)
                    .idCategoria(1L)
                    .nombreCategoria("Originales")
                    .nombreCategoriaPadre("Padre")
                    .build();

            when(productoService.getAllProductosEnOfertaActivos(any(), any(), any(), any(), any()))
                    .thenReturn(new PageImpl<>(List.of(producto)));

            // When & Then
            mockMvc.perform(get("/productos/ofertas")
                            .param("search", "vibranium")
                            .param("idCategoria", "1")
                            .param("precioMin", "10.0")
                            .param("precioMax", "50.0")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].nombre").value("Figura Funkomania"));

            verify(productoService, times(1)).getAllProductosEnOfertaActivos(any(), any(), any(), any(), any());
        }
    }

    @Nested
    @DisplayName("getProductoById")
    class GetProductoById {

        @Test
        @DisplayName("GET /productos/{id} - Publico: Debería retornar 200 OK cuando el producto existe")
        void getProductoById_Success() throws Exception {
            // Given
            VistaProductosCatalogoDTOId producto = VistaProductosCatalogoDTOId.builder()
                    .id(1L)
                    .nombre("Figura Funkomania")
                    .precioOriginalSinIVA(new BigDecimal("14.99"))
                    .precioOriginalConIVA(new BigDecimal("18.14"))
                    .enOferta(true)
                    .descuento(new BigDecimal("10.00"))
                    .fechaFinOferta(java.time.LocalDateTime.now())
                    .precioFinalSinIVA(new BigDecimal("13.49"))
                    .precioFinalConIVA(new BigDecimal("16.32"))
                    .iva(new BigDecimal("21.00"))
                    .stock(120)
                    .imagen("funko_funkomania.jpg")
                    .descripcion("Descripción de prueba")
                    .activo(true)
                    .idCategoria(1L)
                    .nombreCategoria("Originales")
                    .nombreCategoriaPadre("Padre")
                    .build();

            when(productoService.getProductoById(1L)).thenReturn(producto);

            // When & Then
            mockMvc.perform(get("/productos/1")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.nombre").value("Figura Funkomania"));

            verify(productoService, times(1)).getProductoById(1L);
        }

        @Test
        @DisplayName("GET /productos/{id} - Publico: Debería retornar 404 Not Found cuando el producto no existe")
        void getProductoById_NotFound() throws Exception {
            // Given
            when(productoService.getProductoById(999L))
                    .thenThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.ProductoNotFoundException("Producto solicitado no encontrado con ID: 999"));

            // When & Then
            mockMvc.perform(get("/productos/999")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Producto no encontrado"));

            verify(productoService, times(1)).getProductoById(999L);
        }

        @Test
        @DisplayName("GET /productos/{id} - Publico: Debería retornar 400 Bad Request cuando el ID no es un número")
        void getProductoById_BadRequest_InvalidId() throws Exception {
            // When & Then
            mockMvc.perform(get("/productos/abc")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").exists());

            verifyNoInteractions(productoService);
        }
    }
}
