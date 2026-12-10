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
import tfg.funkomania.funkomania_api.dtos.producto_dtos.ProductoDTOIdCategoria;
import tfg.funkomania.funkomania_api.dtos.producto_dtos.VistaProductosCatalogoDTOId;
import tfg.funkomania.funkomania_api.services.ProductoServiceImpl;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas unitarias para el controlador {@link ProductoAdminController}.
 *
 * <p>Esta clase extiende {@link AbstractFunkomaniaControllerTest} para mockear los beans de seguridad y JWT.</p>
 *
 * @author JuanAlbeticoHF
 * @version 1.0.0
 * @since 1.1.0
 */
@WebMvcTest(ProductoAdminController.class)
@DisplayName("Unit tests for ProductoAdminController")
class ProductoAdminControllerTest extends AbstractFunkomaniaControllerTest {

    @MockitoBean
    private ProductoServiceImpl productoService;

        @Test
        @DisplayName("GET /admin/productos/ - Rol ADMIN: Debería retornar 200 OK y la lista de productos")
        @WithMockUser(roles = "ADMIN")
        void getAllProductos_Success() throws Exception {
            // Given
            VistaProductosCatalogoDTOId p1 = new VistaProductosCatalogoDTOId(1L, "Producto 1", new BigDecimal("10.00"), new BigDecimal("11.00"), true, new BigDecimal("0.00"), null, new BigDecimal("11.00"), new BigDecimal("11.00"), new BigDecimal("21.00"), 10, "Img1", "Desc1", true, 1L, "Cat1", null);
            when(productoService.getAllProductos(null)).thenReturn(List.of(p1));

            // When & Then
            mockMvc.perform(get("/admin/productos/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].id").value(1))
                    .andExpect(jsonPath("$[0].nombre").value("Producto 1"));

            verify(productoService, times(1)).getAllProductos(null);
        }

        @Test
        @DisplayName("GET /admin/productos/ - Anónimo: Debería retornar 401 Unauthorized")
        void getAllProductos_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(get("/admin/productos/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(productoService);
        }

        @Test
        @DisplayName("GET /admin/productos/ - Rol CLIENTE: Debería retornar 403 Forbidden")
        @WithMockUser(roles = "CLIENTE")
        void getAllProductos_Forbidden() throws Exception {
            // When & Then
            mockMvc.perform(get("/admin/productos/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isForbidden());

            verifyNoInteractions(productoService);
        }

    @Nested
    @DisplayName("addProducto")
    class AddProducto {

        @Test
        @DisplayName("POST /admin/productos/ - Rol ADMIN: Debería retornar 201 Created y guardar el producto")
        @WithMockUser(roles = "ADMIN")
        void addProducto_Success() throws Exception {
            // Given
            String requestJson = """
                    {
                        "idCategoria": 1,
                        "nombre": "Producto Nuevo",
                        "precio": 10.00,
                        "stock": 100,
                        "imagen": "img.jpg",
                        "descripcion": "Descripción",
                        "iva": 21.00,
                        "activo": true,
                        "enOferta": false,
                        "descuento": 0.00,
                        "fechaFinOferta": "2026-12-31T00:00:00"
                    }
                    """;
            doNothing().when(productoService).addProducto(any(ProductoDTOIdCategoria.class));

            // When & Then
            mockMvc.perform(post("/admin/productos/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isCreated());

            verify(productoService, times(1)).addProducto(any(ProductoDTOIdCategoria.class));
        }

        @Test
        @DisplayName("POST /admin/productos/ - Rol ADMIN: Debería retornar 400 Bad Request cuando el idCategoria es nulo")
        @WithMockUser(roles = "ADMIN")
        void addProducto_ValidationError() throws Exception {
            // Given
            String invalidJson = """
                    {
                        "idCategoria": null,
                        "nombre": "Producto Nuevo",
                        "precio": 10.00,
                        "stock": 100,
                        "imagen": "img.jpg",
                        "descripcion": "Descripción",
                        "iva": 21.00,
                        "activo": true,
                        "enOferta": false,
                        "descuento": 0.00,
                        "fechaFinOferta": "2026-12-31T00:00:00"
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/admin/productos/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").exists());

            verifyNoInteractions(productoService);
        }

        @Test
        @DisplayName("POST /admin/productos/ - Rol ADMIN: Debería retornar 404 Not Found cuando la categoría no existe")
        @WithMockUser(roles = "ADMIN")
        void addProducto_NotFound() throws Exception {
            // Given
            String requestJson = """
                    {
                        "idCategoria": 999,
                        "nombre": "Producto Nuevo",
                        "precio": 10.00,
                        "stock": 100,
                        "imagen": "img.jpg",
                        "descripcion": "Descripción",
                        "iva": 21.00,
                        "activo": true,
                        "enOferta": false,
                        "descuento": 0.00,
                        "fechaFinOferta": "2026-12-31T00:00:00"
                    }
                    """;
            doThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.CategoriaNotFoundException("Categoría no encontrada con ID: 999"))
                    .when(productoService).addProducto(any(ProductoDTOIdCategoria.class));

            // When & Then
            mockMvc.perform(post("/admin/productos/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Categoría no encontrada"))
                    .andExpect(jsonPath("$.detail").value("Categoría no encontrada con ID: 999"));

            verify(productoService, times(1)).addProducto(any(ProductoDTOIdCategoria.class));
        }

        @Test
        @DisplayName("POST /admin/productos/ - Anónimo: Debería retornar 401 Unauthorized")
        void addProducto_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(post("/admin/productos/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(productoService);
        }

        @Test
        @DisplayName("POST /admin/productos/ - Rol CLIENTE: Debería retornar 403 Forbidden")
        @WithMockUser(roles = "CLIENTE")
        void addProducto_Forbidden() throws Exception {
            // When & Then
            mockMvc.perform(post("/admin/productos/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isForbidden());

            verifyNoInteractions(productoService);
        }
    }

    @Nested
    @DisplayName("updateProducto")
    class UpdateProducto {

        @Test
        @DisplayName("PUT /admin/productos/{idProducto} - Rol ADMIN: Debería retornar 200 OK cuando la actualización es exitosa")
        @WithMockUser(roles = "ADMIN")
        void updateProducto_Success() throws Exception {
            // Given
            String requestJson = """
                    {
                        "idCategoria": 1,
                        "nombre": "Producto Actualizado",
                        "precio": 15.00,
                        "stock": 100,
                        "imagen": "img.jpg",
                        "descripcion": "Descripción actualizada",
                        "iva": 21.00,
                        "activo": true,
                        "enOferta": false,
                        "descuento": 0.00,
                        "fechaFinOferta": "2026-12-31T00:00:00"
                    }
                    """;
            doNothing().when(productoService).updateProducto(anyLong(), any(ProductoDTOIdCategoria.class));

            // When & Then
            mockMvc.perform(put("/admin/productos/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isOk());

            verify(productoService, times(1)).updateProducto(eq(1L), any(ProductoDTOIdCategoria.class));
        }

        @Test
        @DisplayName("PUT /admin/productos/{idProducto} - Rol ADMIN: Debería retornar 404 Not Found cuando el producto no existe")
        @WithMockUser(roles = "ADMIN")
        void updateProducto_NotFound() throws Exception {
            // Given
            String requestJson = """
                    {
                        "idCategoria": 1,
                        "nombre": "Producto Actualizado",
                        "precio": 15.00,
                        "stock": 100,
                        "imagen": "img.jpg",
                        "descripcion": "Descripción actualizada",
                        "iva": 21.00,
                        "activo": true,
                        "enOferta": false,
                        "descuento": 0.00,
                        "fechaFinOferta": "2026-12-31T00:00:00"
                    }
                    """;
            doThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.ProductoNotFoundException("No se puede actualizar el producto. Producto con ID 999 no encontrado."))
                    .when(productoService).updateProducto(eq(999L), any(ProductoDTOIdCategoria.class));

            // When & Then
            mockMvc.perform(put("/admin/productos/999")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Producto no encontrado"))
                    .andExpect(jsonPath("$.detail").value("No se puede actualizar el producto. Producto con ID 999 no encontrado."));

            verify(productoService, times(1)).updateProducto(eq(999L), any(ProductoDTOIdCategoria.class));
        }

        @Test
        @DisplayName("PUT /admin/productos/{idProducto} - Anónimo: Debería retornar 401 Unauthorized")
        void updateProducto_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(put("/admin/productos/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(productoService);
        }

        @Test
        @DisplayName("PUT /admin/productos/{idProducto} - Rol CLIENTE: Debería retornar 403 Forbidden")
        @WithMockUser(roles = "CLIENTE")
        void updateProducto_Forbidden() throws Exception {
            // When & Then
            mockMvc.perform(put("/admin/productos/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isForbidden());

            verifyNoInteractions(productoService);
        }
    }

    @Nested
    @DisplayName("deleteProducto")
    class DeleteProducto {

        @Test
        @DisplayName("DELETE /admin/productos/{idProducto} - Rol ADMIN: Debería retornar 200 OK cuando la eliminación es exitosa")
        @WithMockUser(roles = "ADMIN")
        void deleteProducto_Success() throws Exception {
            // Given
            doNothing().when(productoService).deleteProducto(1L);

            // When & Then
            mockMvc.perform(delete("/admin/productos/1"))
                    .andExpect(status().isOk());

            verify(productoService, times(1)).deleteProducto(1L);
        }

        @Test
        @DisplayName("DELETE /admin/productos/{idProducto} - Rol ADMIN: Debería retornar 404 Not Found cuando el producto no existe")
        @WithMockUser(roles = "ADMIN")
        void deleteProducto_NotFound() throws Exception {
            // Given
            doThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.ProductoNotFoundException("No se puede actualizar el producto. Producto con ID 999 no encontrado."))
                    .when(productoService).deleteProducto(999L);

            // When & Then
            mockMvc.perform(delete("/admin/productos/999"))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Producto no encontrado"))
                    .andExpect(jsonPath("$.detail").value("No se puede actualizar el producto. Producto con ID 999 no encontrado."));

            verify(productoService, times(1)).deleteProducto(999L);
        }

        @Test
        @DisplayName("DELETE /admin/productos/{idProducto} - Rol ADMIN: Debería retornar 409 Conflict cuando el producto no puede ser eliminado")
        @WithMockUser(roles = "ADMIN")
        void deleteProducto_Conflict() throws Exception {
            // Given
            doThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.ProductoNoEliminadoException("El producto con ID 1 no pudo ser eliminado."))
                    .when(productoService).deleteProducto(1L);

            // When & Then
            mockMvc.perform(delete("/admin/productos/1"))
                    .andExpect(status().isConflict())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(409))
                    .andExpect(jsonPath("$.title").value("No se pudo eliminar el producto"))
                    .andExpect(jsonPath("$.detail").value("El producto con ID 1 no pudo ser eliminado."));

            verify(productoService, times(1)).deleteProducto(1L);
        }

        @Test
        @DisplayName("DELETE /admin/productos/{idProducto} - Anónimo: Debería retornar 401 Unauthorized")
        void deleteProducto_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(delete("/admin/productos/1"))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(productoService);
        }

        @Test
        @DisplayName("DELETE /admin/productos/{idProducto} - Rol CLIENTE: Debería retornar 403 Forbidden")
        @WithMockUser(roles = "CLIENTE")
        void deleteProducto_Forbidden() throws Exception {
            // When & Then
            mockMvc.perform(delete("/admin/productos/1"))
                    .andExpect(status().isForbidden());

            verifyNoInteractions(productoService);
        }
    }
}
