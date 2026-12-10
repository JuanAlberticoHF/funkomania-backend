package tfg.funkomania.funkomania_api.controllers.admin_controllers;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tfg.funkomania.funkomania_api.AbstractFunkomaniaControllerTest;
import tfg.funkomania.funkomania_api.controllers.NotificacionController;
import tfg.funkomania.funkomania_api.dtos.categoria_dtos.CategoriaDTOId;
import tfg.funkomania.funkomania_api.dtos.categoria_dtos.CategoriaDTOIdProductosAsociados;
import tfg.funkomania.funkomania_api.dtos.categoria_dtos.CategoriaDTORequest;
import tfg.funkomania.funkomania_api.dtos.producto_dtos.VistaProductosCatalogoDTOId;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.CategoriaConProductosException;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.CategoriaNotFoundException;
import tfg.funkomania.funkomania_api.persistence.entities.Categoria;
import tfg.funkomania.funkomania_api.services.CategoriaServiceImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas unitarias para el controlador {@link CategoriaAdminController}.
 *
 * <p>Esta clase extiende {@link AbstractFunkomaniaControllerTest} para mockear los beans de seguridad y JWT.</p>
 *
 * @author JuanAlbeticoHF
 * @version 1.0.0
 * @since 1.1.0
 */
@WebMvcTest(CategoriaAdminController.class)
@DisplayName("Unit tests for CategoriaAdminController")
class CategoriaAdminControllerTest extends AbstractFunkomaniaControllerTest {

    @MockitoBean
    private CategoriaServiceImpl categoriaService;

    @Nested
    @DisplayName("getAllCategoriasConProductosAsociados")
    class GetAllCategoriasConProductosAsociados {

        @Test
        @DisplayName("GET /admin/categorias/ - Rol ADMIN: Debería retornar 200 OK y la lista de categorías con productos")
        @WithMockUser(roles = "ADMIN")
        void getAllCategoriasConProductosAsociados_Success() throws Exception {
            // Given
            CategoriaDTOIdProductosAsociados cat1 = CategoriaDTOIdProductosAsociados.builder()
                    .id(1L)
                    .nombre("Categoría 1")
                    .productosAsociados(Set.of(new VistaProductosCatalogoDTOId()))
                    .build();
            when(categoriaService.obtenerListadoCategoriasConProductosAsociados()).thenReturn(List.of(cat1));

            // When & Then
            mockMvc.perform(get("/admin/categorias/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].id").value(1))
                    .andExpect(jsonPath("$[0].nombre").value("Categoría 1"));

            verify(categoriaService, times(1)).obtenerListadoCategoriasConProductosAsociados();
        }

        @Test
        @DisplayName("GET /admin/categorias/ - Anónimo: Debería retornar 401 Unauthorized")
        void getAllCategoriasConProductosAsociados_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(get("/admin/categorias/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(categoriaService);
        }

        @Test
        @DisplayName("GET /admin/categorias/ - Rol CLIENTE: Debería retornar 403 Forbidden")
        @WithMockUser(roles = "CLIENTE")
        void getAllCategoriasConProductosAsociados_Forbidden() throws Exception {
            // When & Then
            mockMvc.perform(get("/admin/categorias/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isForbidden());

            verifyNoInteractions(categoriaService);
        }

        @Test
        @DisplayName("GET /admin/categorias/ - Rol ADMIN: Debería retornar 500 Internal Server Error con ProblemDetail cuando falla el servicio")
        @WithMockUser(roles = "ADMIN")
        void getAllCategoriasConProductosAsociados_InternalServerError() throws Exception {
            // Given
            when(categoriaService.obtenerListadoCategoriasConProductosAsociados())
                    .thenThrow(new RuntimeException("Error interno"));

            // When & Then
            mockMvc.perform(get("/admin/categorias/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").exists());

            verify(categoriaService, times(1)).obtenerListadoCategoriasConProductosAsociados();
        }
    }

    @Nested
    @DisplayName("getProductosAsociadosDeUnaCategorias")
    class GetProductosAsociadosDeUnaCategorias {

        @Test
        @DisplayName("GET /admin/categorias/{idCategoria} - Rol ADMIN: Debería retornar 200 OK y la lista de productos")
        @WithMockUser(roles = "ADMIN")
        void getProductosAsociadosDeUnaCategorias_Success() throws Exception {
            // Given
            Long idCategoria = 1L;
            when(categoriaService.obtenerProductosAsociadosDeUnaCategoria(idCategoria))
                    .thenReturn(List.of(new VistaProductosCatalogoDTOId()));

            // When & Then
            mockMvc.perform(get("/admin/categorias/{idCategoria}", idCategoria)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.length()").value(1));

            verify(categoriaService, times(1)).obtenerProductosAsociadosDeUnaCategoria(idCategoria);
        }

        @Test
        @DisplayName("GET /admin/categorias/{idCategoria} - Rol ADMIN: Debería retornar 404 Not Found cuando la categoría no existe")
        @WithMockUser(roles = "ADMIN")
        void getProductosAsociadosDeUnaCategorias_NotFound() throws Exception {
            // Given
            Long idCategoria = 999L;
            when(categoriaService.obtenerProductosAsociadosDeUnaCategoria(idCategoria))
                    .thenThrow(new CategoriaNotFoundException("Categoría no encontrada"));

            // When & Then
            mockMvc.perform(get("/admin/categorias/{idCategoria}", idCategoria)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").value("Categoría no encontrada"));

            verify(categoriaService, times(1)).obtenerProductosAsociadosDeUnaCategoria(idCategoria);
        }

        @Test
        @DisplayName("GET /admin/categorias/{idCategoria} - Anónimo: Debería retornar 401 Unauthorized")
        void getProductosAsociadosDeUnaCategorias_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(get("/admin/categorias/{idCategoria}", 1L)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(categoriaService);
        }

        @Test
        @DisplayName("GET /admin/categorias/{idCategoria} - Rol CLIENTE: Debería retornar 403 Forbidden")
        @WithMockUser(roles = "CLIENTE")
        void getProductosAsociadosDeUnaCategorias_Forbidden() throws Exception {
            // When & Then
            mockMvc.perform(get("/admin/categorias/{idCategoria}", 1L)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isForbidden());

            verifyNoInteractions(categoriaService);
        }
    }

    @Nested
    @DisplayName("crearNuevaCategoria")
    class CrearNuevaCategoria {

        @Test
        @DisplayName("POST /admin/categorias/ - Rol ADMIN: Debería retornar 200 OK cuando el payload es válido")
        @WithMockUser(roles = "ADMIN")
        void crearNuevaCategoria_Success() throws Exception {
            // Given
            String requestJson = """
                    {
                        "nombre": "Categoría Nueva",
                        "idCategoriaPadre": 1
                    }
                    """;


            // When & Then
            mockMvc.perform(post("/admin/categorias/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isOk());

            verify(categoriaService, times(1)).crearCategoria(any(CategoriaDTORequest.class));
        }

        @Test
        @DisplayName("POST /admin/categorias/ - Rol ADMIN: Debería retornar 404 Not Found cuando la categoría padre no existe")
        @WithMockUser(roles = "ADMIN")
        void crearNuevaCategoria_ParentNotFound() throws Exception {
            // Given
            String requestJson = """
                    {
                        "nombre": "Categoría Nueva",
                        "idCategoriaPadre": 999
                    }
                    """;
            doThrow(new CategoriaNotFoundException("La categoría padre con ID 999 no existe."))
                    .when(categoriaService).crearCategoria(any());

            // When & Then
            mockMvc.perform(post("/admin/categorias/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.detail").value("La categoría padre con ID 999 no existe."));

            verify(categoriaService, times(1)).crearCategoria(any(CategoriaDTORequest.class));
        }

        @Test
        @DisplayName("POST /admin/categorias/ - Rol ADMIN: Debería retornar 400 Bad Request cuando el nombre es inválido")
        @WithMockUser(roles = "ADMIN")
        void crearNuevaCategoria_ValidationError() throws Exception {
            // Given
            String invalidJson = """
                    {
                        "nombre": "",
                        "idCategoriaPadre": 1
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/admin/categorias/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(400));

            verifyNoInteractions(categoriaService);
        }

        @Test
        @DisplayName("POST /admin/categorias/ - Anónimo: Debería retornar 401 Unauthorized")
        void crearNuevaCategoria_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(post("/admin/categorias/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"nombre\":\"Test\"}"))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(categoriaService);
        }

        @Test
        @DisplayName("POST /admin/categorias/ - Rol CLIENTE: Debería retornar 403 Forbidden")
        @WithMockUser(roles = "CLIENTE")
        void crearNuevaCategoria_Forbidden() throws Exception {
            // When & Then
            mockMvc.perform(post("/admin/categorias/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"nombre\":\"Test\"}"))
                    .andExpect(status().isForbidden());

            verifyNoInteractions(categoriaService);
        }
    }

    @Nested
    @DisplayName("actualizarUnaCategoria")
    class ActualizarUnaCategoria {

        @Test
        @DisplayName("PUT /admin/categorias/{idCategoria} - Rol ADMIN: Debería retornar 200 OK cuando la categoría existe")
        @WithMockUser(roles = "ADMIN")
        void actualizarUnaCategoria_Success() throws Exception {
            // Given
            Long idCategoria = 1L;
            String requestJson = """
                    {
                        "nombre": "Nombre Actualizado",
                        "idCategoriaPadre": 1
                    }
                    """;


            // When & Then
            mockMvc.perform(put("/admin/categorias/{idCategoria}", idCategoria)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isOk());

            verify(categoriaService, times(1)).actualizarCategoria(eq(idCategoria), any(CategoriaDTORequest.class));
        }

        @Test
        @DisplayName("PUT /admin/categorias/{idCategoria} - Rol ADMIN: Debería retornar 404 Not Found cuando la categoría no existe")
        @WithMockUser(roles = "ADMIN")
        void actualizarUnaCategoria_NotFound() throws Exception {
            // Given
            Long idCategoria = 999L;
            String requestJson = """
                    {
                        "nombre": "Nombre",
                        "idCategoriaPadre": 1
                    }
                    """;
            doThrow(new CategoriaNotFoundException("La categoría con ID 999 no existe."))
                    .when(categoriaService).actualizarCategoria(eq(idCategoria), any(CategoriaDTORequest.class));

            // When & Then
            mockMvc.perform(put("/admin/categorias/{idCategoria}", idCategoria)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.detail").value("La categoría con ID 999 no existe."));

            verify(categoriaService, times(1)).actualizarCategoria(eq(idCategoria), any(CategoriaDTORequest.class));
        }

        @Test
        @DisplayName("PUT /admin/categorias/{idCategoria} - Anónimo: Debería retornar 401 Unauthorized")
        void actualizarUnaCategoria_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(put("/admin/categorias/{idCategoria}", 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"nombre\":\"Test\"}"))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(categoriaService);
        }

        @Test
        @DisplayName("PUT /admin/categorias/{idCategoria} - Rol CLIENTE: Debería retornar 403 Forbidden")
        @WithMockUser(roles = "CLIENTE")
        void actualizarUnaCategoria_Forbidden() throws Exception {
            // When & Then
            mockMvc.perform(put("/admin/categorias/{idCategoria}", 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"nombre\":\"Test\"}"))
                    .andExpect(status().isForbidden());

            verifyNoInteractions(categoriaService);
        }
    }

    @Nested
    @DisplayName("eliminarUnaCategoria")
    class EliminarUnaCategoria {

        @Test
        @DisplayName("DELETE /admin/categorias/{idCategoria} - Rol ADMIN: Debería retornar 200 OK cuando la categoría no tiene productos")
        @WithMockUser(roles = "ADMIN")
        void eliminarUnaCategoria_Success() throws Exception {
            // Given
            Long idCategoria = 1L;


            // When & Then
            mockMvc.perform(delete("/admin/categorias/{idCategoria}", idCategoria))
                    .andExpect(status().isOk());

            verify(categoriaService, times(1)).eliminarCategoria(idCategoria);
        }

        @Test
        @DisplayName("DELETE /admin/categorias/{idCategoria} - Rol ADMIN: Debería retornar 404 Not Found cuando la categoría no existe")
        @WithMockUser(roles = "ADMIN")
        void eliminarUnaCategoria_NotFound() throws Exception {
            // Given
            Long idCategoria = 999L;
            doThrow(new CategoriaNotFoundException("La categoría con ID 999 no existe."))
                    .when(categoriaService).eliminarCategoria(idCategoria);

            // When & Then
            mockMvc.perform(delete("/admin/categorias/{idCategoria}", idCategoria))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.detail").value("La categoría con ID 999 no existe."));

            verify(categoriaService, times(1)).eliminarCategoria(idCategoria);
        }

        @Test
        @DisplayName("DELETE /admin/categorias/{idCategoria} - Rol ADMIN: Debería retornar 409 Conflict cuando la categoría tiene productos")
        @WithMockUser(roles = "ADMIN")
        void eliminarUnaCategoria_Conflict() throws Exception {
            // Given
            Long idCategoria = 1L;
            doThrow(new CategoriaConProductosException("No se puede eliminar la categoría con ID 1 porque tiene productos asociados."))
                    .when(categoriaService).eliminarCategoria(idCategoria);

            // When & Then
            mockMvc.perform(delete("/admin/categorias/{idCategoria}", idCategoria))
                    .andExpect(status().isConflict())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(409))
                    .andExpect(jsonPath("$.title").exists())
                    .andExpect(jsonPath("$.detail").value("No se puede eliminar la categoría con ID 1 porque tiene productos asociados."));

            verify(categoriaService, times(1)).eliminarCategoria(idCategoria);
        }

        @Test
        @DisplayName("DELETE /admin/categorias/{idCategoria} - Anónimo: Debería retornar 401 Unauthorized")
        void eliminarUnaCategoria_Unauthorized() throws Exception {
            // When & Then
            mockMvc.perform(delete("/admin/categorias/{idCategoria}", 1L))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(categoriaService);
        }

        @Test
        @DisplayName("DELETE /admin/categorias/{idCategoria} - Rol CLIENTE: Debería retornar 403 Forbidden")
        @WithMockUser(roles = "CLIENTE")
        void eliminarUnaCategoria_Forbidden() throws Exception {
            // When & Then
            mockMvc.perform(delete("/admin/categorias/{idCategoria}", 1L))
                    .andExpect(status().isForbidden());

            verifyNoInteractions(categoriaService);
        }
    }
}
