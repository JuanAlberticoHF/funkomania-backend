package tfg.funkomania.funkomania_api.controllers;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tfg.funkomania.funkomania_api.AbstractFunkomaniaControllerTest;
import tfg.funkomania.funkomania_api.dtos.direccion_dtos.DireccionDTO;
import tfg.funkomania.funkomania_api.dtos.direccion_dtos.DireccionDTOId;
import tfg.funkomania.funkomania_api.services.DireccionServiceImpl;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas unitarias para el controlador {@link DireccionController}.
 *
 * <p>Esta clase extiende {@link AbstractFunkomaniaControllerTest} para mockear los beans de seguridad y JWT.</p>
 *
 * @author JuanAlbeticoHF
 * @version 1.0.0
 * @since 1.1.0
 */
@WebMvcTest(DireccionController.class)
@DisplayName("Unit tests for DireccionController")
class DireccionControllerTest extends AbstractFunkomaniaControllerTest {

    @MockitoBean
    private DireccionServiceImpl direccionService;

    @Nested
    @DisplayName("getAllDirecciones")
    class GetAllDirecciones {

        @Test
        @WithMockUser
        @DisplayName("GET /usuario/direcciones/ - Autenticado: Debería retornar 200 OK y la lista de direcciones cuando el servicio devuelve datos")
        void getAllDirecciones_Success() throws Exception {
            // Given
            DireccionDTOId dir1 = DireccionDTOId.builder().id(1L).calle("Calle 1").numero("1").piso("1").puerta("1").ciudad("Ciudad 1").municipio("Municipio 1").provincia("Provincia 1").codigoPostal("12345").activo(true).build();
            DireccionDTOId dir2 = DireccionDTOId.builder().id(2L).calle("Calle 2").numero("2").piso("2").puerta("2").ciudad("Ciudad 2").municipio("Municipio 2").provincia("Provincia 2").codigoPostal("54321").activo(true).build();
            when(direccionService.getDirecciones()).thenReturn(List.of(dir1, dir2));

            // When & Then
            mockMvc.perform(get("/usuario/direcciones/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].calle").value("Calle 1"))
                    .andExpect(jsonPath("$[1].calle").value("Calle 2"));

            verify(direccionService, times(1)).getDirecciones();
        }

        @Test
        @WithMockUser
        @DisplayName("GET /usuario/direcciones/ - Autenticado: Debería retornar 200 OK y lista vacía cuando no hay direcciones")
        void getAllDirecciones_Empty() throws Exception {
            // Given
            when(direccionService.getDirecciones()).thenReturn(List.of());

            // When & Then
            mockMvc.perform(get("/usuario/direcciones/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));

            verify(direccionService, times(1)).getDirecciones();
        }

        @Test
        @WithMockUser
        @DisplayName("GET /usuario/direcciones/ - Autenticado: Debería retornar 404 Not Found con ProblemDetail cuando el usuario no existe")
        void getAllDirecciones_UsuarioNotFound() throws Exception {
            // Given
            when(direccionService.getDirecciones()).thenThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.UsuarioNotFoundException("Usuario no encontrado"));

            // When & Then
            mockMvc.perform(get("/usuario/direcciones/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Usuario no encontrado"));

            verify(direccionService, times(1)).getDirecciones();
        }

        @Test
        @DisplayName("GET /usuario/direcciones/ - Anónimo: Debería retornar 401 Unauthorized")
        void getAllDirecciones_Anonimo() throws Exception {
            // When & Then
            mockMvc.perform(get("/usuario/direcciones/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(direccionService);
        }

        @Test
        @WithMockUser
        @DisplayName("GET /usuario/direcciones/ - Autenticado: Debería retornar 500 Internal Server Error con ProblemDetail cuando falla el servicio")
        void getAllDirecciones_ErrorInterno() throws Exception {
            // Given
            when(direccionService.getDirecciones()).thenThrow(new RuntimeException("Error interno"));

            // When & Then
            mockMvc.perform(get("/usuario/direcciones/")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.title").exists());

            verify(direccionService, times(1)).getDirecciones();
        }
    }

    @Nested
    @DisplayName("addDireccion")
    class AddDireccion {

        @Test
        @WithMockUser
        @DisplayName("POST /usuario/direcciones/ - Autenticado: Debería retornar 200 OK cuando el payload es válido")
        void addDireccion_Success() throws Exception {
            // Given
            String requestJson = """
                    {
                        "calle": "Calle Nueva",
                        "numero": "10",
                        "piso": "3",
                        "puerta": "A",
                        "ciudad": "Ciudad Nueva",
                        "municipio": "Municipio Nuevo",
                        "provincia": "Provincia Nueva",
                        "codigoPostal": "99999",
                        "activo": true
                    }
                    """;
            doNothing().when(direccionService).addDireccion(any(DireccionDTO.class));

            // When & Then
            mockMvc.perform(post("/usuario/direcciones/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isOk());

            verify(direccionService, times(1)).addDireccion(any(DireccionDTO.class));
        }

        @Test
        @WithMockUser
        @DisplayName("POST /usuario/direcciones/ - Autenticado: Debería retornar 400 Bad Request cuando el nombre está vacío")
        void addDireccion_ValidationError() throws Exception {
            // Given
            String invalidJson = """
                    {
                        "calle": "",
                        "numero": "10",
                        "piso": "3",
                        "puerta": "A",
                        "ciudad": "Ciudad Nueva",
                        "municipio": "Municipio Nuevo",
                        "provincia": "Provincia Nueva",
                        "codigoPostal": "99999",
                        "activo": true
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/usuario/direcciones/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").exists());

            verifyNoInteractions(direccionService);
        }

        @Test
        @DisplayName("POST /usuario/direcciones/ - Anónimo: Debería retornar 401 Unauthorized")
        void addDireccion_Anonimo() throws Exception {
            // Given
            String requestJson = """
                    {
                        "calle": "Calle Nueva",
                        "numero": "10",
                        "piso": "3",
                        "puerta": "A",
                        "ciudad": "Ciudad Nueva",
                        "municipio": "Municipio Nuevo",
                        "provincia": "Provincia Nueva",
                        "codigoPostal": "99999",
                        "activo": true
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/usuario/direcciones/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(direccionService);
        }

        @Test
        @WithMockUser
        @DisplayName("POST /usuario/direcciones/ - Autenticado: Debería retornar 404 Not Found con ProblemDetail cuando no se encuentra el usuario")
        void addDireccion_UsuarioNotFound() throws Exception {
            // Given
            String requestJson = """
                    {
                        "calle": "Calle Nueva",
                        "numero": "10",
                        "piso": "3",
                        "puerta": "A",
                        "ciudad": "Ciudad Nueva",
                        "municipio": "Municipio Nuevo",
                        "provincia": "Provincia Nueva",
                        "codigoPostal": "99999",
                        "activo": true
                    }
                    """;
            doThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.UsuarioNotFoundException("Usuario no encontrado"))
                    .when(direccionService).addDireccion(any(DireccionDTO.class));

            // When & Then
            mockMvc.perform(post("/usuario/direcciones/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Usuario no encontrado"));

            verify(direccionService, times(1)).addDireccion(any(DireccionDTO.class));
        }

        @Test
        @WithMockUser
        @DisplayName("POST /usuario/direcciones/ - Autenticado: Debería retornar 500 Internal Server Error con ProblemDetail cuando falla el servicio")
        void addDireccion_ErrorInterno() throws Exception {
            // Given
            String requestJson = """
                    {
                        "calle": "Calle Nueva",
                        "numero": "10",
                        "piso": "3",
                        "puerta": "A",
                        "ciudad": "Ciudad Nueva",
                        "municipio": "Municipio Nuevo",
                        "provincia": "Provincia Nueva",
                        "codigoPostal": "99999",
                        "activo": true
                    }
                    """;
            doThrow(new RuntimeException("Error interno")).when(direccionService).addDireccion(any(DireccionDTO.class));

            // When & Then
            mockMvc.perform(post("/usuario/direcciones/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.title").exists());

            verify(direccionService, times(1)).addDireccion(any(DireccionDTO.class));
        }
    }

    @Nested
    @DisplayName("updateDireccion")
    class UpdateDireccion {

        @Test
        @WithMockUser
        @DisplayName("PUT /usuario/direcciones/{idDireccion} - Autenticado: Debería retornar 200 OK cuando la dirección existe")
        void updateDireccion_Success() throws Exception {
            // Given
            Long idDireccion = 1L;
            String requestJson = """
                    {
                        "calle": "Calle Actualizada",
                        "numero": "11",
                        "piso": "4",
                        "puerta": "B",
                        "ciudad": "Ciudad Actualizada",
                        "municipio": "Municipio Actualizado",
                        "provincia": "Provincia Actualizada",
                        "codigoPostal": "11111",
                        "activo": true
                    }
                    """;
            doNothing().when(direccionService).updateDireccion(anyLong(), any(DireccionDTO.class));

            // When & Then
            mockMvc.perform(put("/usuario/direcciones/{idDireccion}", idDireccion)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isOk());

            verify(direccionService, times(1)).updateDireccion(eq(idDireccion), any(DireccionDTO.class));
        }

        @Test
        @WithMockUser
        @DisplayName("PUT /usuario/direcciones/{idDireccion} - Autenticado: Debería retornar 404 Not Found con ProblemDetail cuando la dirección no existe")
        void updateDireccion_NotFound() throws Exception {
            // Given
            Long idDireccion = 999L;
            String requestJson = """
                    {
                        "calle": "Calle Actualizada",
                        "numero": "11",
                        "piso": "4",
                        "puerta": "B",
                        "ciudad": "Ciudad Actualizada",
                        "municipio": "Municipio Actualizado",
                        "provincia": "Provincia Actualizada",
                        "codigoPostal": "11111",
                        "activo": true
                    }
                    """;
            doThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.DireccionNotFoundException("Dirección no encontrada"))
                    .when(direccionService).updateDireccion(eq(idDireccion), any(DireccionDTO.class));

            // When & Then
            mockMvc.perform(put("/usuario/direcciones/{idDireccion}", idDireccion)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Direccion no encontrada"));

            verify(direccionService, times(1)).updateDireccion(eq(idDireccion), any(DireccionDTO.class));
        }

        @Test
        @WithMockUser
        @DisplayName("PUT /usuario/direcciones/{idDireccion} - Autenticado: Debería retornar 400 Bad Request cuando el payload es inválido")
        void updateDireccion_ValidationError() throws Exception {
            // Given
            Long idDireccion = 1L;
            String invalidJson = """
                    {
                        "calle": "",
                        "numero": "11",
                        "piso": "4",
                        "puerta": "B",
                        "ciudad": "Ciudad Actualizada",
                        "municipio": "Municipio Actualizado",
                        "provincia": "Provincia Actualizada",
                        "codigoPostal": "11111",
                        "activo": true
                    }
                    """;

            // When & Then
            mockMvc.perform(put("/usuario/direcciones/{idDireccion}", idDireccion)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").exists());

            verifyNoInteractions(direccionService);
        }

        @Test
        @DisplayName("PUT /usuario/direcciones/{idDireccion} - Anónimo: Debería retornar 401 Unauthorized")
        void updateDireccion_Anonimo() throws Exception {
            // When & Then
            mockMvc.perform(put("/usuario/direcciones/{idDireccion}", 1L)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(direccionService);
        }

        @Test
        @WithMockUser
        @DisplayName("PUT /usuario/direcciones/{idDireccion} - Autenticado: Debería retornar 500 Internal Server Error con ProblemDetail cuando falla el servicio")
        void updateDireccion_ErrorInterno() throws Exception {
            // Given
            Long idDireccion = 1L;
            String requestJson = """
                    {
                        "calle": "Calle Actualizada",
                        "numero": "11",
                        "piso": "4",
                        "puerta": "B",
                        "ciudad": "Ciudad Actualizada",
                        "municipio": "Municipio Actualizado",
                        "provincia": "Provincia Actualizada",
                        "codigoPostal": "11111",
                        "activo": true
                    }
                    """;
            doThrow(new RuntimeException("Error interno")).when(direccionService).updateDireccion(anyLong(), any(DireccionDTO.class));

            // When & Then
            mockMvc.perform(put("/usuario/direcciones/{idDireccion}", idDireccion)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.title").exists());

            verify(direccionService, times(1)).updateDireccion(eq(idDireccion), any(DireccionDTO.class));
        }
    }

    @Nested
    @DisplayName("activarDireccion")
    class ActivarDireccion {

        @Test
        @WithMockUser
        @DisplayName("PUT /usuario/direcciones/{idDireccion}/activar - Autenticado: Debería retornar 200 OK cuando la dirección existe")
        void activarDireccion_Success() throws Exception {
            // Given
            Long idDireccion = 1L;
            doNothing().when(direccionService).activarDireccion(idDireccion);

            // When & Then
            mockMvc.perform(put("/usuario/direcciones/{idDireccion}/activar", idDireccion))
                            .andExpect(status().isOk());

            verify(direccionService, times(1)).activarDireccion(idDireccion);
        }

        @Test
        @WithMockUser
        @DisplayName("PUT /usuario/direcciones/{idDireccion}/activar - Autenticado: Debería retornar 404 Not Found con ProblemDetail cuando la dirección no existe")
        void activarDireccion_NotFound() throws Exception {
            // Given
            Long idDireccion = 999L;
            doThrow(new tfg.funkomania.funkomania_api.exceptions.custom_exceptions.DireccionNotFoundException("Dirección no encontrada"))
                    .when(direccionService).activarDireccion(idDireccion);

            // When & Then
            mockMvc.perform(put("/usuario/direcciones/{idDireccion}/activar", idDireccion))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Direccion no encontrada"));

            verify(direccionService, times(1)).activarDireccion(idDireccion);
        }

        @Test
        @DisplayName("PUT /usuario/direcciones/{idDireccion}/activar - Anónimo: Debería retornar 401 Unauthorized")
        void activarDireccion_Anonimo() throws Exception {
            // When & Then
            mockMvc.perform(put("/usuario/direcciones/{idDireccion}/activar", 1L))
                    .andExpect(status().isUnauthorized());

            verifyNoInteractions(direccionService);
        }

        @Test
        @WithMockUser
        @DisplayName("PUT /usuario/direcciones/{idDireccion}/activar - Autenticado: Debería retornar 500 Internal Server Error con ProblemDetail cuando falla el servicio")
        void activarDireccion_ErrorInterno() throws Exception {
            // Given
            Long idDireccion = 1L;
            doThrow(new RuntimeException("Error interno")).when(direccionService).activarDireccion(idDireccion);

            // When & Then
            mockMvc.perform(put("/usuario/direcciones/{idDireccion}/activar", idDireccion))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.title").exists());

            verify(direccionService, times(1)).activarDireccion(idDireccion);
        }
    }
}
