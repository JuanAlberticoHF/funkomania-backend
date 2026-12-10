package tfg.funkomania.funkomania_api.controllers;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tfg.funkomania.funkomania_api.AbstractFunkomaniaControllerTest;
import tfg.funkomania.funkomania_api.persistence.entities.Categoria;
import tfg.funkomania.funkomania_api.services.CategoriaServiceImpl;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas unitarias para el controlador {@link CategoriaController}.
 *
 * <p>Esta clase extiende {@link AbstractFunkomaniaControllerTest} para mockear los beans de seguridad y JWT.</p>
 *
 * @author JuanAlbeticoHF
 * @version 1.0.0
 * @since 1.1.0
 */
@WebMvcTest(CategoriaController.class)
class CategoriaControllerTest extends AbstractFunkomaniaControllerTest {

    @MockitoBean
    private CategoriaServiceImpl categoriaService;

    @Test
    @DisplayName("GET /categorias/ - Publico: Debería retornar 200 OK y la lista de categorías cuando el servicio devuelve datos")
    void getAllCategorias_Success() throws Exception {
        // Given
        // - Categoría Padre
        Categoria cat1 = Categoria.builder()
                .id(1L)
                .nombre("Accesorios")
                .build();

        // - Categoría Hija
        Categoria cat2 = Categoria.builder()
                .id(2L)
                .nombre("Figuras")
                .categoriaPadre(cat1)
                .build();

        when(categoriaService.getAllCategorias()).thenReturn(List.of(cat1, cat2));

        // When & Then
        mockMvc.perform(get("/categorias/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Accesorios"))
                .andExpect(jsonPath("$[0].categoriaPadre").doesNotExist())
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].nombre").value("Figuras"))
                .andExpect(jsonPath("$[1].categoriaPadre").isNotEmpty())
                .andExpect(jsonPath("$[1].categoriaPadre.id").value(1))
                .andExpect(jsonPath("$[1].categoriaPadre.nombre").value("Accesorios"))
                .andExpect(jsonPath("$.length()").value(2));

        verify(categoriaService, times(1)).getAllCategorias();
    }

    @Test
    @DisplayName("GET /categorias/ - Publico: Debería retornar 500 (Internal Server Error) cuando el servicio lanza una excepción")
    void getAllCategorias_InternalError() throws Exception {
        // Given
        when(categoriaService.getAllCategorias()).thenThrow(new RuntimeException("Error interno"));

        // When & Then
        mockMvc.perform(get("/categorias/")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)) // o APPLICATION_JSON si no usas ProblemDetail
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.detail").exists());

        verify(categoriaService, times(1)).getAllCategorias();
    }
}
