package tfg.funkomania.funkomania_api.services;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tfg.funkomania.funkomania_api.persistence.repositories.ICategoriaRepository;
import tfg.funkomania.funkomania_api.persistence.entities.Categoria;
import tfg.funkomania.funkomania_api.dtos.categoria_dtos.CategoriaDTORequest;
import tfg.funkomania.funkomania_api.dtos.categoria_dtos.CategoriaDTOIdProductosAsociados;
import tfg.funkomania.funkomania_api.dtos.producto_dtos.VistaProductosCatalogoDTOId;
import tfg.funkomania.funkomania_api.persistence.entities.Producto;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.CategoriaNotFoundException;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.CategoriaConProductosException;

import java.util.List;
import java.util.HashSet;
import java.util.Optional;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private ICategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaServiceImpl categoriaService;

    @Nested
    @DisplayName("GetAllCategoriasTests")
    class GetAllCategoriasTests {
        @Test
        @DisplayName("Escenario 1: Obtener todas las categorías - Camino feliz")
        void deberiaRetornarTodasLasCategorias_CuandoExistenCategorias() {
            // Given
            Categoria cat1 = Categoria.builder().nombre("Categoría 1").build();
            Categoria cat2 = Categoria.builder().nombre("Categoría 2").build();
            Categoria cat3 = Categoria.builder().nombre("Categoría 3").build();
            List<Categoria> categorias = List.of(cat1, cat2, cat3);

            when(categoriaRepository.findAll()).thenReturn(categorias);

            // When
            List<Categoria> result = categoriaService.getAllCategorias();

            // Then
            assertNotNull(result);
            assertEquals(3, result.size());
            verify(categoriaRepository, times(1)).findAll();
        }

        @Test
        @DisplayName("Escenario 2: Lista vacía")
        void deberiaRetornarListaVacia_CuandoNoExistenCategorias() {
            // Given
            when(categoriaRepository.findAll()).thenReturn(List.of());

            // When
            List<Categoria> result = categoriaService.getAllCategorias();

            // Then
            assertNotNull(result);
            assertTrue(result.isEmpty());
            verify(categoriaRepository, times(1)).findAll();
        }
    }

    @Nested
    @DisplayName("ObtenerListadoCategoriasConProductosAsociadosTests")
    class ObtenerListadoCategoriasConProductosAsociadosTests {
        @Test
        @DisplayName("Escenario 1: Obtener listado con productos - Camino feliz")
        void deberiaRetornarListadoConProductos_CuandoExistenCategorias() {
            // Given
            Categoria cat1 = Categoria.builder().nombre("Categoría 1").build();
            cat1.setProductosAsociados(new HashSet<>());
            Categoria cat2 = Categoria.builder().nombre("Categoría 2").build();
            cat2.setProductosAsociados(new HashSet<>());
            List<Categoria> categorias = List.of(cat1, cat2);

            when(categoriaRepository.findAllConProductos()).thenReturn(categorias);

            // When
            List<CategoriaDTOIdProductosAsociados> result = categoriaService.obtenerListadoCategoriasConProductosAsociados();

            // Then
            assertNotNull(result);
            assertEquals(2, result.size());
            verify(categoriaRepository, times(1)).findAllConProductos();
        }

        @Test
        @DisplayName("Escenario 2: Lista vacía")
        void deberiaRetornarListaVacia_CuandoNoExistenCategorias() {
            // Given
            when(categoriaRepository.findAllConProductos()).thenReturn(List.of());

            // When
            List<CategoriaDTOIdProductosAsociados> result = categoriaService.obtenerListadoCategoriasConProductosAsociados();

            // Then
            assertNotNull(result);
            assertTrue(result.isEmpty());
            verify(categoriaRepository, times(1)).findAllConProductos();
        }
    }

    @Nested
    @DisplayName("ObtenerProductosAsociadosDeUnaCategoriaTests")
    class ObtenerProductosAsociadosDeUnaCategoriaTests {
        @Test
        @DisplayName("Escenario 1: Obtener productos asociados - Camino feliz")
        void deberiaRetornarProductosAsociados_CuandoLaCategoriaExiste() {
            // Given
            Long idCategoria = 1L;
            Categoria categoria = Categoria.builder()
                    .id(idCategoria)
                    .nombre("Categoría 1")
                    .build();

            Producto producto1 = Producto.builder()
                    .id(1L)
                    .nombre("Producto 1")
                    .precio(new BigDecimal("10.00"))
                    .stock(10)
                    .imagen("url1")
                    .descripcion("Desc 1")
                    .iva(new BigDecimal("10.00"))
                    .activo(true)
                    .enOferta(false)
                    .descuento(BigDecimal.ZERO)
                    .fechaFinOferta(null)
                    .categoria(categoria)
                    .build();

            Producto producto2 = Producto.builder()
                    .id(2L)
                    .nombre("Producto 2")
                    .precio(new BigDecimal("20.00"))
                    .stock(20)
                    .imagen("url2")
                    .descripcion("Desc 2")
                    .iva(new BigDecimal("10.00"))
                    .activo(true)
                    .enOferta(false)
                    .descuento(BigDecimal.ZERO)
                    .fechaFinOferta(null)
                    .categoria(categoria)
                    .build();

            categoria.setProductosAsociados(new HashSet<>(List.of(producto1, producto2)));

            when(categoriaRepository.findCategoriaByIdConProductosParaAdmin(idCategoria)).thenReturn(Optional.of(categoria));

            // When
            List<VistaProductosCatalogoDTOId> result = categoriaService.obtenerProductosAsociadosDeUnaCategoria(idCategoria);

            // Then
            assertNotNull(result);
            assertEquals(2, result.size());
            verify(categoriaRepository, times(1)).findCategoriaByIdConProductosParaAdmin(idCategoria);
        }

        @Test
        @DisplayName("Escenario 2: Categoría no existe")
        void deberiaLanzarException_CuandoLaCategoriaNoExiste() {
            // Given
            Long idCategoria = 1L;
            when(categoriaRepository.findCategoriaByIdConProductosParaAdmin(idCategoria)).thenReturn(Optional.empty());

            // When & Then
            CategoriaNotFoundException exception = assertThrows(CategoriaNotFoundException.class, () -> 
                categoriaService.obtenerProductosAsociadosDeUnaCategoria(idCategoria));
            
            assertEquals("No se encontró la categoría con ID: 1", exception.getMessage());
            verify(categoriaRepository, times(1)).findCategoriaByIdConProductosParaAdmin(idCategoria);
        }

        @Test
        @DisplayName("Escenario 3: idCategoria es nulo")
        void deberiaLanzarException_CuandoElIdEsNulo() {
            // Given
            Long idCategoria = null;
            when(categoriaRepository.findCategoriaByIdConProductosParaAdmin(null)).thenReturn(Optional.empty());

            // When & Then
            CategoriaNotFoundException exception = assertThrows(CategoriaNotFoundException.class, () -> 
                categoriaService.obtenerProductosAsociadosDeUnaCategoria(null));
            
            assertEquals("No se encontró la categoría con ID: null", exception.getMessage());
            verify(categoriaRepository, times(1)).findCategoriaByIdConProductosParaAdmin(null);
        }
    }

    @Nested
    @DisplayName("CrearCategoriaTests")
    class CrearCategoriaTests {
        @Test
        @DisplayName("Escenario 1: Crear categoría exitosamente - Camino feliz")
        void deberiaCrearCategoria_CuandoSeProporcionanDatosValidos() {
            // Given
            CategoriaDTORequest categoriaDTORequest = new CategoriaDTORequest("Nueva Cat", 2L);
            Categoria categoriaPadre = Categoria.builder()
                    .id(2L)
                    .nombre("Padre Nom")
                    .build();
            when(categoriaRepository.findById(2L)).thenReturn(Optional.of(categoriaPadre));

            // When
            categoriaService.crearCategoria(categoriaDTORequest);

            // Then
            verify(categoriaRepository, times(1)).findById(2L);
            verify(categoriaRepository, times(1)).save(any(Categoria.class));
        }

        @Test
        @DisplayName("Escenario 2: Parámetro idCategoriaPadre es nulo")
        void deberiaCrearCategoria_CuandoIdCategoriaPadreEsNulo() {
            // Given
            CategoriaDTORequest categoriaDTORequest = new CategoriaDTORequest("Nueva Cat", null);

            // When
            categoriaService.crearCategoria(categoriaDTORequest);

            // Then
            verify(categoriaRepository, never()).findById(any());
            verify(categoriaRepository, times(1)).save(any(Categoria.class));
        }

        @Test
        @DisplayName("Escenario 3: Parámetro categoriaDTORequest es nulo")
        void deberiaLanzarNullPointerException_CuandoCategoriaDTORequestEsNulo() {
            // When & Then
            assertThrows(NullPointerException.class, () -> categoriaService.crearCategoria(null));
        }

        @Test
        @DisplayName("Escenario 4: Categoría padre no existe")
        void deberiaLanzarCategoriaNotFoundException_CuandoLaCategoriaPadreNoExiste() {
            // Given
            CategoriaDTORequest categoriaDTORequest = new CategoriaDTORequest("Nueva Cat", 2L);
            when(categoriaRepository.findById(2L)).thenReturn(Optional.empty());

            // When & Then
            CategoriaNotFoundException exception = assertThrows(CategoriaNotFoundException.class, () -> 
                categoriaService.crearCategoria(categoriaDTORequest));
            
            assertEquals("La categoría padre con ID 2 no existe.", exception.getMessage());
            verify(categoriaRepository, times(1)).findById(2L);
            verify(categoriaRepository, never()).save(any(Categoria.class));
        }

        @Test
        @DisplayName("Escenario 5: Fallo en persistencia al guardar")
        void deberiaLanzarRuntimeException_CuandoHayFalloEnPersistencia() {
            // Given
            CategoriaDTORequest categoriaDTORequest = new CategoriaDTORequest("Nueva Cat", 2L);
            Categoria categoriaPadre = Categoria.builder()
                    .id(2L)
                    .nombre("Padre Nom")
                    .build();
            when(categoriaRepository.findById(2L)).thenReturn(Optional.of(categoriaPadre));
            when(categoriaRepository.save(any(Categoria.class))).thenThrow(new RuntimeException("DB Error"));

            // When & Then
            assertThrows(RuntimeException.class, () -> categoriaService.crearCategoria(categoriaDTORequest));
            verify(categoriaRepository, times(1)).findById(2L);
            verify(categoriaRepository, times(1)).save(any(Categoria.class));
        }
    }

    @Nested
    @DisplayName("ActualizarCategoriaTests")
    class ActualizarCategoriaTests {
        @Test
        @DisplayName("Escenario 1: Actualizar categoría exitosamente - Camino feliz")
        void deberiaActualizarCategoria_CuandoSeProporcionanDatosValidos() {
            // Given
            Long idCategoria = 1L;
            Long idCategoriaPadre = 2L;
            CategoriaDTORequest categoriaDTORequest = new CategoriaDTORequest("Nueva Nom", idCategoriaPadre);
            Categoria categoria = Categoria.builder()
                    .id(idCategoria)
                    .nombre("Old Nom")
                    .build();
            Categoria categoriaPadre = Categoria.builder()
                    .id(idCategoriaPadre)
                    .nombre("Padre Nom")
                    .build();
            
            when(categoriaRepository.findById(idCategoria)).thenReturn(Optional.of(categoria));
            when(categoriaRepository.findById(idCategoriaPadre)).thenReturn(Optional.of(categoriaPadre));
            
            // When
            categoriaService.actualizarCategoria(idCategoria, categoriaDTORequest);
            
            // Then
            verify(categoriaRepository, times(1)).findById(idCategoria);
            verify(categoriaRepository, times(1)).findById(idCategoriaPadre);
            verify(categoriaRepository, times(1)).save(categoria);
        }
        
        @Test
        @DisplayName("Escenario 2: Parámetro idCategoria es nulo")
        void deberiaLanzarCategoriaNotFoundException_CuandoElIdEsNulo() {
            // Given
            Long idCategoria = null;
            CategoriaDTORequest categoriaDTORequest = new CategoriaDTORequest("Nueva Nom", 2L);
            when(categoriaRepository.findById(null)).thenReturn(Optional.empty());
            
            // When & Then
            CategoriaNotFoundException exception = assertThrows(CategoriaNotFoundException.class, () -> 
                categoriaService.actualizarCategoria(null, categoriaDTORequest));
            
            assertEquals("La categoría con ID null no existe.", exception.getMessage());
            verify(categoriaRepository, times(1)).findById(null);
            verify(categoriaRepository, never()).findById(2L);
            verify(categoriaRepository, never()).save(any(Categoria.class));
        }
        
        @Test
        @DisplayName("Escenario 3: Parámetro categoriaDTORequest es nulo")
        void deberiaLanzarNullPointerException_CuandoCategoriaDTORequestEsNulo() {
            // Given
            Long idCategoria = 1L;
            // El requisito pide que findById(1L) devuelva una categoria para que al acceder a categoriaDTORequest lance NPE
            Categoria categoria = Categoria.builder()
                    .id(idCategoria)
                    .nombre("Old Nom")
                    .build();
            when(categoriaRepository.findById(idCategoria)).thenReturn(Optional.of(categoria));
            
            // When & Then
            assertThrows(NullPointerException.class, () -> categoriaService.actualizarCategoria(idCategoria, null));
            verify(categoriaRepository, times(1)).findById(idCategoria);
        }
        
        @Test
        @DisplayName("Escenario 4: Categoría con ID no existe")
        void deberiaLanzarCategoriaNotFoundException_CuandoLaCategoriaNoExiste() {
            // Given
            Long idCategoria = 1L;
            CategoriaDTORequest categoriaDTORequest = new CategoriaDTORequest("Nueva Nom", 2L);
            when(categoriaRepository.findById(idCategoria)).thenReturn(Optional.empty());
            
            // When & Then
            CategoriaNotFoundException exception = assertThrows(CategoriaNotFoundException.class, () -> 
                categoriaService.actualizarCategoria(idCategoria, categoriaDTORequest));
            
            assertEquals("La categoría con ID 1 no existe.", exception.getMessage());
            verify(categoriaRepository, times(1)).findById(idCategoria);
            verify(categoriaRepository, never()).findById(2L);
            verify(categoriaRepository, never()).save(any(Categoria.class));
        }
        
        @Test
        @DisplayName("Escenario 5: Categoría padre no existe")
        void deberiaLanzarCategoriaNotFoundException_CuandoLaCategoriaPadreNoExiste() {
            // Given
            Long idCategoria = 1L;
            Long idCategoriaPadre = 2L;
            CategoriaDTORequest categoriaDTORequest = new CategoriaDTORequest("Nueva Nom", idCategoriaPadre);
            Categoria categoria = Categoria.builder()
                    .id(idCategoria)
                    .nombre("Old Nom")
                    .build();
            
            when(categoriaRepository.findById(idCategoria)).thenReturn(Optional.of(categoria));
            when(categoriaRepository.findById(idCategoriaPadre)).thenReturn(Optional.empty());
            
            // When & Then
            CategoriaNotFoundException exception = assertThrows(CategoriaNotFoundException.class, () -> 
                categoriaService.actualizarCategoria(idCategoria, categoriaDTORequest));
            
            assertEquals("La categoría padre con ID 2 no existe.", exception.getMessage());
            verify(categoriaRepository, times(1)).findById(idCategoria);
            verify(categoriaRepository, times(1)).findById(idCategoriaPadre);
            verify(categoriaRepository, never()).save(any(Categoria.class));
        }
        
        @Test
        @DisplayName("Escenario 6: Fallo en persistencia al guardar")
        void deberiaLanzarRuntimeException_CuandoHayFalloEnPersistencia() {
            // Given
            Long idCategoria = 1L;
            Long idCategoriaPadre = 2L;
            CategoriaDTORequest categoriaDTORequest = new CategoriaDTORequest("Nueva Nom", idCategoriaPadre);
            Categoria categoria = Categoria.builder()
                    .id(idCategoria)
                    .nombre("Old Nom")
                    .build();
            Categoria categoriaPadre = Categoria.builder()
                    .id(idCategoriaPadre)
                    .nombre("Padre Nom")
                    .build();
            
            when(categoriaRepository.findById(idCategoria)).thenReturn(Optional.of(categoria));
            when(categoriaRepository.findById(idCategoriaPadre)).thenReturn(Optional.of(categoriaPadre));
            when(categoriaRepository.save(any(Categoria.class))).thenThrow(new RuntimeException("DB Error"));
            
            // When & Then
            assertThrows(RuntimeException.class, () -> categoriaService.actualizarCategoria(idCategoria, categoriaDTORequest));
            verify(categoriaRepository, times(1)).findById(idCategoria);
            verify(categoriaRepository, times(1)).findById(idCategoriaPadre);
            verify(categoriaRepository, times(1)).save(any(Categoria.class));
        }
    }

    @Nested
    @DisplayName("EliminarCategoriaTests")
    class EliminarCategoriaTests {
        @Test
        @DisplayName("Escenario 1: Eliminar categoría exitosamente - Camino feliz")
        void deberiaEliminarCategoria_CuandoNoTieneProductosAsociados() {
            // Given
            Long idCategoria = 1L;
            Categoria categoria = Categoria.builder()
                    .id(idCategoria)
                    .nombre("Categoría 1")
                    .build();
            
            when(categoriaRepository.findById(idCategoria)).thenReturn(Optional.of(categoria));
            when(categoriaRepository.tieneProductosAsociados(idCategoria)).thenReturn(false);
            
            // When
            categoriaService.eliminarCategoria(idCategoria);
            
            // Then
            verify(categoriaRepository, times(1)).findById(idCategoria);
            verify(categoriaRepository, times(1)).tieneProductosAsociados(idCategoria);
            verify(categoriaRepository, times(1)).delete(any(Categoria.class));
        }
        
        @Test
        @DisplayName("Escenario 2: Categoría no existe")
        void deberiaLanzarCategoriaNotFoundException_CuandoLaCategoriaNoExiste() {
            // Given
            Long idCategoria = 1L;
            when(categoriaRepository.findById(idCategoria)).thenReturn(Optional.empty());
            
            // When & Then
            CategoriaNotFoundException exception = assertThrows(CategoriaNotFoundException.class, () -> 
                categoriaService.eliminarCategoria(idCategoria));
            
            assertEquals("La categoría con ID 1 no existe.", exception.getMessage());
            verify(categoriaRepository, times(1)).findById(idCategoria);
            verify(categoriaRepository, never()).tieneProductosAsociados(anyLong());
            verify(categoriaRepository, never()).delete(any(Categoria.class));
        }
        
        @Test
        @DisplayName("Escenario 3: Categoría tiene productos asociados")
        void deberiaLanzarCategoriaConProductosException_CuandoTieneProductosAsociados() {
            // Given
            Long idCategoria = 1L;
            Categoria categoria = Categoria.builder()
                    .id(idCategoria)
                    .nombre("Categoría 1")
                    .build();
            
            when(categoriaRepository.findById(idCategoria)).thenReturn(Optional.of(categoria));
            when(categoriaRepository.tieneProductosAsociados(idCategoria)).thenReturn(true);
            
            // When & Then
            CategoriaConProductosException exception = assertThrows(CategoriaConProductosException.class, () -> 
                categoriaService.eliminarCategoria(idCategoria));
            
            assertEquals("No se puede eliminar la categoría con ID 1 porque tiene productos asociados.", exception.getMessage());
            verify(categoriaRepository, times(1)).findById(idCategoria);
            verify(categoriaRepository, times(1)).tieneProductosAsociados(idCategoria);
            verify(categoriaRepository, never()).delete(any(Categoria.class));
        }
        
        @Test
        @DisplayName("Escenario 4: Fallo en persistencia al eliminar")
        void deberiaLanzarRuntimeException_CuandoHayFalloEnPersistencia() {
            // Given
            Long idCategoria = 1L;
            Categoria categoria = Categoria.builder()
                    .id(idCategoria)
                    .nombre("Categoría 1")
                    .build();
            
            when(categoriaRepository.findById(idCategoria)).thenReturn(Optional.of(categoria));
            when(categoriaRepository.tieneProductosAsociados(idCategoria)).thenReturn(false);
            doThrow(new RuntimeException("DB Error")).when(categoriaRepository).delete(any(Categoria.class));
            
            // When & Then
            assertThrows(RuntimeException.class, () -> categoriaService.eliminarCategoria(idCategoria));
            verify(categoriaRepository, times(1)).findById(idCategoria);
            verify(categoriaRepository, times(1)).tieneProductosAsociados(idCategoria);
            verify(categoriaRepository, times(1)).delete(any(Categoria.class));
        }
    }
}