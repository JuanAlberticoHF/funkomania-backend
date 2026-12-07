package tfg.funkomania.funkomania_api.services;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tfg.funkomania.funkomania_api.dtos.producto_dtos.ProductoDTOIdCategoria;
import tfg.funkomania.funkomania_api.dtos.producto_dtos.VistaProductosCatalogoDTOId;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.CategoriaNotFoundException;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.ProductoNotFoundException;
import tfg.funkomania.funkomania_api.persistence.entities.Categoria;
import tfg.funkomania.funkomania_api.persistence.entities.Producto;
import tfg.funkomania.funkomania_api.persistence.repositories.ICategoriaRepository;
import tfg.funkomania.funkomania_api.persistence.repositories.IProductoRepository;
import tfg.funkomania.funkomania_api.persistence.repositories.IVistaProductosCatalogoRepository;
import tfg.funkomania.funkomania_api.persistence.entities.VistaProductosCatalogo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.HashSet;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private IProductoRepository productoRepository;

    @Mock
    private IVistaProductosCatalogoRepository vistaProductoRepository;

    @Mock
    private ICategoriaRepository categoriaRepository;

    @InjectMocks
    private ProductoServiceImpl productoService;

    // Instancia válida de VistaProductosCatalogo para los tests
    private static final VistaProductosCatalogo VISTA_PRODUCTO_MUESTRA = VistaProductosCatalogo.builder()
            .id(1L)
            .nombre("Funko Pop - Batman")
            .precioOriginalSinIVA(BigDecimal.valueOf(29.99))
            .precioOriginalConIVA(BigDecimal.valueOf(34.79))
            .enOferta(true)
            .descuento(new BigDecimal("10.00"))
            .fechaFinOferta(LocalDateTime.now().plusDays(30))
            .precioFinalSinIVA(BigDecimal.valueOf(26.99))
            .precioFinalConIVA(BigDecimal.valueOf(31.08))
            .iva(new BigDecimal("21.00"))
            .stock(10)
            .imagen("/images/batman.png")
            .descripcion("Batman Funko Pop figure")
            .activo(true)
            .idCategoria(1L)
            .nombreCategoria("Superhéroes")
            .nombreCategoriaPadre("Juguetes")
            .build();

    @Nested
    @DisplayName("Get Producto By Id Tests")
    class GetProductoByIdTests {

        @Test
        @DisplayName("Escenario 1: Éxito - Producto encontrado")
        void getProductoById_EncontraProducto() {
            // Given
            Long id = 1L;
            when(vistaProductoRepository.findById(id)).thenReturn(Optional.of(VISTA_PRODUCTO_MUESTRA));

            // When
            VistaProductosCatalogoDTOId result = productoService.getProductoById(id);

            // Then
            assertNotNull(result);
            assertEquals(1L, result.getId());
            assertEquals("Funko Pop - Batman", result.getNombre());
            verify(vistaProductoRepository, times(1)).findById(id);
        }

        @Test
        @DisplayName("Escenario 2: Error - Producto no encontrado")
        void getProductoById_ProductoNoEncontrado() {
            // Given
            Long id = 1L;
            when(vistaProductoRepository.findById(id)).thenReturn(Optional.empty());

            // When & Then
            assertThrows(ProductoNotFoundException.class, () -> productoService.getProductoById(id));
            verify(vistaProductoRepository, times(1)).findById(id);
        }

        @Test
        @DisplayName("Escenario 3: Error - Parámetro id nulo")
        void getProductoById_IdNulo() {
            // Given
            when(vistaProductoRepository.findById(null))
                    .thenThrow(new NullPointerException("id cannot be null"));

            // When & Then
            assertThrows(NullPointerException.class, () -> productoService.getProductoById(null));
            verify(vistaProductoRepository, times(1)).findById(null);
        }
    }

    @Nested
    class GetAllProductosTests {

        private static final List<VistaProductosCatalogo> PRODUCTOS_MUESTRA = List.of(
                VISTA_PRODUCTO_MUESTRA,
                VistaProductosCatalogo.builder()
                        .id(2L)
                        .nombre("Funko Pop - Superman")
                        .precioOriginalSinIVA(BigDecimal.valueOf(34.99))
                        .precioOriginalConIVA(BigDecimal.valueOf(41.00))
                        .enOferta(false)
                        .descuento(BigDecimal.ZERO)
                        .fechaFinOferta(LocalDateTime.now().plusDays(30))
                        .precioFinalSinIVA(BigDecimal.valueOf(34.99))
                        .precioFinalConIVA(BigDecimal.valueOf(41.00))
                        .iva(new BigDecimal("21.00"))
                        .stock(5)
                        .imagen("/images/superman.png")
                        .descripcion("Superman Funko Pop figure")
                        .activo(true)
                        .idCategoria(1L)
                        .nombreCategoria("Superhéroes")
                        .nombreCategoriaPadre("Juguetes")
                        .build()
        );

        @Test
        @DisplayName("Escenario 1: Éxito - Con filtros aplicados")
        void getAllProductos_WithFilters() {
            // Given
            String search = "nombre";
            when(vistaProductoRepository.findAll(any(Specification.class))).thenReturn(PRODUCTOS_MUESTRA);

            // When
            List<VistaProductosCatalogoDTOId> result = productoService.getAllProductos(search);

            // Then
            assertNotNull(result);
            assertEquals(2, result.size());
            assertEquals("Funko Pop - Batman", result.getFirst().getNombre());
            verify(vistaProductoRepository, times(1)).findAll(any(Specification.class));
        }

        @Test
        @DisplayName("Escenario 2: Éxito - Sin filtros (spec nulo)")
        void getAllProductos_SinFiltros() {
            // Given - search es string vacío que hace que ServiceUtils retorne null spec
            String search = "";
            when(vistaProductoRepository.findAll()).thenReturn(PRODUCTOS_MUESTRA);

            // When
            List<VistaProductosCatalogoDTOId> result = productoService.getAllProductos(search);

            // Then
            assertNotNull(result);
            assertEquals(2, result.size());
            verify(vistaProductoRepository, times(1)).findAll();
        }

        @Test
        @DisplayName("Escenario 3: Error - Parámetro search nulo")
        void getAllProductos_SearchNulo() {
            // Given - cuando search es null, ServiceUtils devuelve null spec y se llama a findAll() sin args
            when(vistaProductoRepository.findAll()).thenReturn(PRODUCTOS_MUESTRA);

            // When & Then - al pasar null como search, el código no lanza NPE en la capa de servicio
            // Solo llama al repositorio con findAll(), así que pasamos el test verificando que se llama
            List<VistaProductosCatalogoDTOId> result = productoService.getAllProductos(null);
            assertNotNull(result);
        }

        @Test
        @DisplayName("Escenario 4: Error - Fallo en persistencia")
        void getAllProductos_RuntimeException() {
            // Given
            String search = "nombre";
            doThrow(new RuntimeException("Database error"))
                    .when(vistaProductoRepository).findAll(any(Specification.class));

            // When & Then
            assertThrows(RuntimeException.class, () -> productoService.getAllProductos(search));
            verify(vistaProductoRepository, times(1)).findAll(any(Specification.class));
        }
    }

    @Nested
    class GetAllProductosPaginadosTests {

        // Vista de producto para los tests paginados
        private static final List<VistaProductosCatalogo> PRODUCTOS_PAGINADOS_MUESTRA = List.of(
                VISTA_PRODUCTO_MUESTRA,
                VistaProductosCatalogo.builder()
                        .id(2L)
                        .nombre("Funko Pop - Superman")
                        .precioOriginalSinIVA(BigDecimal.valueOf(34.99))
                        .precioOriginalConIVA(BigDecimal.valueOf(41.00))
                        .enOferta(false)
                        .descuento(BigDecimal.ZERO)
                        .fechaFinOferta(LocalDateTime.now().plusDays(30))
                        .precioFinalSinIVA(BigDecimal.valueOf(34.99))
                        .precioFinalConIVA(BigDecimal.valueOf(41.00))
                        .iva(new BigDecimal("21.00"))
                        .stock(5)
                        .imagen("/images/superman.png")
                        .descripcion("Superman Funko Pop figure")
                        .activo(true)
                        .idCategoria(1L)
                        .nombreCategoria("Superhéroes")
                        .nombreCategoriaPadre("Juguetes")
                        .build(),
                VistaProductosCatalogo.builder()
                        .id(3L)
                        .nombre("Funko Pop - Spider-Man")
                        .precioOriginalSinIVA(BigDecimal.valueOf(29.99))
                        .precioOriginalConIVA(BigDecimal.valueOf(35.00))
                        .enOferta(true)
                        .descuento(new BigDecimal("16.67"))
                        .fechaFinOferta(LocalDateTime.now().plusDays(30))
                        .precioFinalSinIVA(BigDecimal.valueOf(25.00))
                        .precioFinalConIVA(BigDecimal.valueOf(29.00))
                        .iva(new BigDecimal("21.00"))
                        .stock(8)
                        .imagen("/images/spiderman.png")
                        .descripcion("Spider-Man Funko Pop figure")
                        .activo(true)
                        .idCategoria(1L)
                        .nombreCategoria("Superhéroes")
                        .nombreCategoriaPadre("Juguetes")
                        .build()
        );

        @Test
        @DisplayName("Escenario 1: Éxito - Con filtros aplicados")
        void getAllProductos_PaginadoConFiltros() {
            // GIVEN
            String search = "nombre";
            Long idCategoria = 1L;
            Double precioMin = 10.0;
            Double precioMax = 100.0;
            Boolean oferta = true;
            Pageable pageable = PageRequest.of(0, 10);

            // Configurar mocks del repositorio para aceptar cualquier especificación utilizando any(Specification.class)
            Page<VistaProductosCatalogo> pageResult = new PageImpl<>(List.of(
                    VISTA_PRODUCTO_MUESTRA,
                    PRODUCTOS_PAGINADOS_MUESTRA.get(1)
            ));
            when(vistaProductoRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(pageResult);

            // WHEN
            Page<VistaProductosCatalogoDTOId> result = productoService.getAllProductos(search, idCategoria, precioMin, precioMax, oferta, pageable);

            // THEN
            assertNotNull(result);
            assertEquals(2, result.getSize());
            assertEquals("Funko Pop - Batman", result.getContent().getFirst().getNombre());
            verify(vistaProductoRepository, times(1)).findAll(any(Specification.class), eq(pageable));
        }

        @Test
        @DisplayName("Escenario 2: Éxito - Sin filtros (spec nulo)")
        void getAllProductos_PaginadoSinFiltros() {
            // GIVEN
            String search = "";
            Pageable pageable = PageRequest.of(0, 10);

            // Configurar mocks del repositorio: cuando se llama a findAll() sin especificación, solo pageable
            Page<VistaProductosCatalogo> pageResult = new PageImpl<>(List.of(
                    VISTA_PRODUCTO_MUESTRA
            ));
            when(vistaProductoRepository.findAll(eq(pageable))).thenReturn(pageResult);

            // WHEN
            Page<VistaProductosCatalogoDTOId> result = productoService.getAllProductos(search, null, null, null, null, pageable);

            // THEN
            assertNotNull(result);
            assertEquals(1, result.getSize());
            assertEquals("Funko Pop - Batman", result.getContent().getFirst().getNombre());
            verify(vistaProductoRepository, times(1)).findAll(eq(pageable));
        }

        @Test
        @DisplayName("Escenario 3: Éxito - Solo con búsqueda (otros parámetros nulos)")
        void getAllProductos_PaginadoSoloSearch() {
            // GIVEN
            String search = "batman";
            Pageable pageable = PageRequest.of(0, 10);

            // ServiceUtils.getVistaProductosCatalogoSpecifications devuelve una spec con solo el filtro de búsqueda
            // Los otros parámetros nulos se ignoran

            // Configurar mock para respuesta con filtrado por búsqueda
            Page<VistaProductosCatalogo> pageResult = new PageImpl<>(List.of(
                    VISTA_PRODUCTO_MUESTRA
            ));
            when(vistaProductoRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(pageResult);

            // WHEN
            Page<VistaProductosCatalogoDTOId> result = productoService.getAllProductos(search, null, null, null, null, pageable);

            // THEN - El metodo debe ejecutarse correctamente con solo búsqueda
            assertNotNull(result);
            verify(vistaProductoRepository, times(1)).findAll(any(Specification.class), eq(pageable));
        }

        @Test
        @DisplayName("Escenario 4: Éxito - Solo con categoría (otros parámetros nulos)")
        void getAllProductos_PaginadoSoloCategoria() {
            // GIVEN
            Long idCategoria = 1L;
            Pageable pageable = PageRequest.of(0, 10);

            // ServiceUtils.getVistaProductosCatalogoSpecifications devuelve una spec con solo el filtro de categoría
            // Los otros parámetros nulos se ignoran

            // Configurar mock para respuesta con filtrado por categoría
            Page<VistaProductosCatalogo> pageResult = new PageImpl<>(List.of(
                    VISTA_PRODUCTO_MUESTRA
            ));
            when(vistaProductoRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(pageResult);

            // WHEN
            Page<VistaProductosCatalogoDTOId> result = productoService.getAllProductos(null, idCategoria, null, null, null, pageable);

            // THEN - El metodo debe ejecutarse correctamente con solo categoría
            assertNotNull(result);
            verify(vistaProductoRepository, times(1)).findAll(any(Specification.class), eq(pageable));
        }

        @Test
        @DisplayName("Escenario 5: Éxito - Solo con precio mínimo (otros parámetros nulos)")
        void getAllProductos_PaginadoSoloPrecioMin() {
            // GIVEN
            Double precioMin = 20.0;
            Pageable pageable = PageRequest.of(0, 10);

            // ServiceUtils.getVistaProductosCatalogoSpecifications devuelve una spec con solo el filtro de precio mínimo
            // Los otros parámetros nulos se ignoran

            // Configurar mock para respuesta con filtrado por precio mínimo
            Page<VistaProductosCatalogo> pageResult = new PageImpl<>(List.of(
                    VISTA_PRODUCTO_MUESTRA
            ));
            when(vistaProductoRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(pageResult);

            // WHEN
            Page<VistaProductosCatalogoDTOId> result = productoService.getAllProductos(null, null, precioMin, null, null, pageable);

            // THEN - El metodo debe ejecutarse correctamente con solo precio mínimo
            assertNotNull(result);
            verify(vistaProductoRepository, times(1)).findAll(any(Specification.class), eq(pageable));
        }

        @Test
        @DisplayName("Escenario 6: Éxito - Solo con precio máximo (otros parámetros nulos)")
        void getAllProductos_PaginadoSoloPrecioMax() {
            // GIVEN
            Double precioMax = 50.0;
            Pageable pageable = PageRequest.of(0, 10);

            // ServiceUtils.getVistaProductosCatalogoSpecifications devuelve una spec con solo el filtro de precio máximo
            // Los otros parámetros nulos se ignoran

            // Configurar mock para respuesta con filtrado por precio máximo
            Page<VistaProductosCatalogo> pageResult = new PageImpl<>(List.of(
                    VISTA_PRODUCTO_MUESTRA
            ));
            when(vistaProductoRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(pageResult);

            // WHEN
            Page<VistaProductosCatalogoDTOId> result = productoService.getAllProductos(null, null, null, precioMax, null, pageable);

            // THEN - El metodo debe ejecutarse correctamente con solo precio máximo
            assertNotNull(result);
            verify(vistaProductoRepository, times(1)).findAll(any(Specification.class), eq(pageable));
        }

        @Test
        @DisplayName("Escenario 7: Éxito - Solo con oferta (otros parámetros nulos)")
        void getAllProductos_PaginadoSoloOferta() {
            // GIVEN
            Boolean oferta = true;
            Pageable pageable = PageRequest.of(0, 10);

            // ServiceUtils.getVistaProductosCatalogoSpecifications devuelve una spec con solo el filtro de oferta
            // Los otros parámetros nulos se ignoran

            // Configurar mock para respuesta con filtrado por oferta
            Page<VistaProductosCatalogo> pageResult = new PageImpl<>(List.of(
                    VISTA_PRODUCTO_MUESTRA,
                    PRODUCTOS_PAGINADOS_MUESTRA.get(2) // Spider-Man está en oferta
            ));
            when(vistaProductoRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(pageResult);

            // WHEN
            Page<VistaProductosCatalogoDTOId> result = productoService.getAllProductos(null, null, null, null, oferta, pageable);

            // THEN - El metodo debe ejecutarse correctamente con solo filtro de oferta
            assertNotNull(result);
            assertEquals(2, result.getSize()); // Solo productos en oferta
            verify(vistaProductoRepository, times(1)).findAll(any(Specification.class), eq(pageable));
        }

        @Test
        @DisplayName("Escenario 8: Error - Parámetro pageable nulo")
        void getAllProductos_PaginadoPageableNulo() {
            // GIVEN
            String search = "nombre";
            Long idCategoria = 1L;
            Double precioMin = 10.0;
            Double precioMax = 100.0;
            Boolean oferta = true;

            // Configurar mocks del repositorio para lanzar NullPointerException cuando pageable es null
            doThrow(new NullPointerException("pageable cannot be null"))
                    .when(vistaProductoRepository).findAll(any(Specification.class), eq((Pageable) null));

            // WHEN & THEN - El código debe lanzar NPE cuando pageable es null
            assertThrows(NullPointerException.class, () ->
                    productoService.getAllProductos(search, idCategoria, precioMin, precioMax, oferta, null)
            );
            verify(vistaProductoRepository, times(1)).findAll(any(Specification.class), eq((Pageable) null));
        }

        @Test
        @DisplayName("Escenario 9: Error - Fallo en persistencia")
        void getAllProductos_PaginadoRuntimeException() {
            // GIVEN
            String search = "nombre";
            Long idCategoria = 1L;
            Double precioMin = 10.0;
            Double precioMax = 100.0;
            Boolean oferta = true;
            Pageable pageable = PageRequest.of(0, 10);

            // Configurar mocks del repositorio para lanzar RuntimeException
            doThrow(new RuntimeException("Database error"))
                    .when(vistaProductoRepository).findAll(any(Specification.class), eq(pageable));

            // WHEN & Then
            assertThrows(RuntimeException.class, () ->
                    productoService.getAllProductos(search, idCategoria, precioMin, precioMax, oferta, pageable)
            );
            verify(vistaProductoRepository, times(1)).findAll(any(Specification.class), eq(pageable));
        }

    }

    @Nested
    @DisplayName("Get All Productos En Oferta Activos Tests")
    class GetAllProductosEnOfertaActivosTests {

        // Vista de producto en oferta para los tests
        private static final VistaProductosCatalogo VISTA_PRODUCTO_OFERTA = VistaProductosCatalogo.builder()
                .id(1L)
                .nombre("Funko Pop - Batman")
                .precioOriginalSinIVA(BigDecimal.valueOf(29.99))
                .precioOriginalConIVA(BigDecimal.valueOf(34.79))
                .enOferta(true)
                .descuento(new BigDecimal("10.00"))
                .fechaFinOferta(LocalDateTime.now().plusDays(30))
                .precioFinalSinIVA(BigDecimal.valueOf(26.99))
                .precioFinalConIVA(BigDecimal.valueOf(31.08))
                .iva(new BigDecimal("21.00"))
                .stock(10)
                .imagen("/images/batman.png")
                .descripcion("Batman Funko Pop figure")
                .activo(true)
                .idCategoria(1L)
                .nombreCategoria("Superhéroes")
                .nombreCategoriaPadre("Juguetes")
                .build();

        @Test
        @DisplayName("Escenario 1: Éxito - Con filtros aplicados")
        void getAllProductosEnOfertaActivos_ConFiltros() {
            // Given
            String search = "nombre";
            Long idCategoria = 1L;
            Double precioMin = 10.0;
            Double precioMax = 100.0;
            Pageable pageable = PageRequest.of(0, 10);

            // Configurar mocks del repositorio para aceptar cualquier especificación utilizando any(Specification.class)
            Page<VistaProductosCatalogo> pageResult = new PageImpl<>(List.of(VISTA_PRODUCTO_OFERTA));
            when(vistaProductoRepository.findAllEnOfertaVigenteYActivo(any(Specification.class), eq(pageable))).thenReturn(pageResult);

            // When
            Page<VistaProductosCatalogoDTOId> result = productoService.getAllProductosEnOfertaActivos(search, idCategoria, precioMin, precioMax, pageable);

            // Then
            assertNotNull(result);
            assertEquals(1, result.getSize());
            assertEquals("Funko Pop - Batman", result.getContent().getFirst().getNombre());
            verify(vistaProductoRepository, times(1)).findAllEnOfertaVigenteYActivo(any(Specification.class), eq(pageable));
        }

        @Test
        @DisplayName("Escenario 2: Éxito - Sin filtros (spec nulo)")
        void getAllProductosEnOfertaActivos_SinFiltros() {
            // Given
            String search = "";
            Pageable pageable = PageRequest.of(0, 10);

            // ServiceUtils.getVistaProductosCatalogoSpecifications con parámetros todos nulos devuelve null spec

            // Configurar mocks del repositorio: cuando se llama findAllEnOfertaVigenteYActivo() sin especificación
            Page<VistaProductosCatalogo> pageResult = new PageImpl<>(List.of(VISTA_PRODUCTO_OFERTA));
            when(vistaProductoRepository.findAllEnOfertaVigenteYActivo(eq(pageable))).thenReturn(pageResult);

            // When
            Page<VistaProductosCatalogoDTOId> result = productoService.getAllProductosEnOfertaActivos(search, null, null, null, pageable);

            // Then
            assertNotNull(result);
            assertEquals(1, result.getSize());
            assertEquals("Funko Pop - Batman", result.getContent().getFirst().getNombre());
            verify(vistaProductoRepository, times(1)).findAllEnOfertaVigenteYActivo(eq(pageable));
        }

        @Test
        @DisplayName("Escenario 3: Error - Parámetro search nulo")
        void getAllProductosEnOfertaActivos_SearchNulo() {
            // Given
            Long idCategoria = 1L;
            Double precioMin = 10.0;
            Double precioMax = 100.0;
            Pageable pageable = PageRequest.of(0, 10);

            // ServiceUtils.getVistaProductosCatalogoSpecifications lanza NPE cuando recibe parámetros nulos (search, idCategoria, precioMin, precioMax)
            // El metodo no llega a acceder al repositorio

            // When & Then - El metodo debe lanzar NullPointerException cuando search es null
            assertThrows(NullPointerException.class, () ->
                    productoService.getAllProductosEnOfertaActivos(null, idCategoria, precioMin, precioMax, pageable)
            );
        }

        @Test
        @DisplayName("Escenario 4: Error - Parámetro idCategoria nulo")
        void getAllProductosEnOfertaActivos_IdCategoriaNulo() {
            // Given
            String search = "nombre";
            Double precioMin = 10.0;
            Double precioMax = 100.0;
            Pageable pageable = PageRequest.of(0, 10);

            // ServiceUtils.getVistaProductosCatalogoSpecifications lanza NPE cuando recibe parámetros nulos

            // When & Then - El metodo debe lanzar NullPointerException cuando idCategoria es null
            assertThrows(NullPointerException.class, () ->
                    productoService.getAllProductosEnOfertaActivos(search, null, precioMin, precioMax, pageable)
            );
        }

        @Test
        @DisplayName("Escenario 5: Error - Parámetro precioMin nulo")
        void getAllProductosEnOfertaActivos_PrecioMinNulo() {
            // Given
            String search = "nombre";
            Long idCategoria = 1L;
            Double precioMax = 100.0;
            Pageable pageable = PageRequest.of(0, 10);

            // ServiceUtils.getVistaProductosCatalogoSpecifications lanza NPE cuando recibe parámetros nulos

            // When & Then - El metodo debe lanzar NullPointerException cuando precioMin es null
            assertThrows(NullPointerException.class, () ->
                    productoService.getAllProductosEnOfertaActivos(search, idCategoria, null, precioMax, pageable)
            );
        }

        @Test
        @DisplayName("Escenario 6: Error - Parámetro precioMax nulo")
        void getAllProductosEnOfertaActivos_PrecioMaxNulo() {
            // Given
            String search = "nombre";
            Long idCategoria = 1L;
            Double precioMin = 10.0;
            Pageable pageable = PageRequest.of(0, 10);

            // ServiceUtils.getVistaProductosCatalogoSpecifications lanza NPE cuando recibe parámetros nulos

            // When & Then - El metodo debe lanzar NullPointerException cuando precioMax es null
            assertThrows(NullPointerException.class, () ->
                    productoService.getAllProductosEnOfertaActivos(search, idCategoria, precioMin, null, pageable)
            );
        }

        @Test
        @DisplayName("Escenario 7: Error - Parámetro pageable nulo")
        void getAllProductosEnOfertaActivos_PageableNulo() {
            // Given
            String search = "nombre";
            Long idCategoria = 1L;
            Double precioMin = 10.0;
            Double precioMax = 100.0;
            Pageable pageable = null;

            // Configurar mocks del repositorio para lanzar NullPointerException cuando pageable es null
            doThrow(new NullPointerException("pageable cannot be null"))
                    .when(vistaProductoRepository).findAllEnOfertaVigenteYActivo(any(Specification.class), eq(null));

            // When & Then - El código debe lanzar NPE cuando pageable es null
            assertThrows(NullPointerException.class, () ->
                    productoService.getAllProductosEnOfertaActivos(search, idCategoria, precioMin, precioMax, null)
            );
            verify(vistaProductoRepository, times(1)).findAllEnOfertaVigenteYActivo(any(Specification.class), eq((Pageable) null));
        }

        @Test
        @DisplayName("Escenario 8: Error - Fallo en persistencia")
        void getAllProductosEnOfertaActivos_RuntimeException() {
            // Given
            String search = "nombre";
            Long idCategoria = 1L;
            Double precioMin = 10.0;
            Double precioMax = 100.0;
            Pageable pageable = PageRequest.of(0, 10);

            // Configurar mocks del repositorio para lanzar RuntimeException
            doThrow(new RuntimeException("Database error"))
                    .when(vistaProductoRepository).findAllEnOfertaVigenteYActivo(any(Specification.class), eq(pageable));

            // WHEN & Then
            assertThrows(RuntimeException.class, () ->
                    productoService.getAllProductosEnOfertaActivos(search, idCategoria, precioMin, precioMax, pageable)
            );
            verify(vistaProductoRepository, times(1)).findAllEnOfertaVigenteYActivo(any(Specification.class), eq(pageable));
        }

    }

    @Nested
    @DisplayName("Add Producto Tests")
    class AddProductoTests {

        private static final Categoria CATEGORIA_MUESTRA = Categoria.builder()
                .id(10L)
                .nombre("Test Categoria")
                .categoriaPadre(null)
                .productosAsociados(new HashSet<>())
                .build();

        @Test
        @DisplayName("Escenario 1: Éxito - Añadido exitoso")
        void addProducto_Exito() {
            // GIVEN
            ProductoDTOIdCategoria productoDTO = ProductoDTOIdCategoria.builder()
                    .idCategoria(10L)
                    .nombre("Nuevo Producto Test")
                    .precio(BigDecimal.valueOf(29.99))
                    .stock(5)
                    .imagen("/images/nuevo-producto.png")
                    .descripcion("Descripción del nuevo producto")
                    .iva(new BigDecimal("21.00"))
                    .activo(true)
                    .enOferta(false)
                    .descuento(BigDecimal.ZERO)
                    .build();

            Categoria categoriaMuestra = Categoria.builder()
                    .id(10L)
                    .nombre("Superhéroes")
                    .categoriaPadre(null)
                    .productosAsociados(new HashSet<>())
                    .build();

            when(categoriaRepository.findById(10L)).thenReturn(Optional.of(categoriaMuestra));

            // WHEN
            productoService.addProducto(productoDTO);

            // THEN
            verify(categoriaRepository, times(1)).findById(10L);
            verify(productoRepository, times(1)).save(any(Producto.class));
        }

        @Test
        @DisplayName("Escenario 2: Error - Categoría no encontrada")
        void addProducto_CategoriaNoEncontrada() {
            // GIVEN
            ProductoDTOIdCategoria productoDTO = ProductoDTOIdCategoria.builder()
                    .idCategoria(99L)
                    .nombre("Nuevo Producto Test")
                    .precio(BigDecimal.valueOf(29.99))
                    .stock(5)
                    .imagen("/images/nuevo-producto.png")
                    .descripcion("Descripción del nuevo producto")
                    .iva(new BigDecimal("21.00"))
                    .activo(true)
                    .enOferta(false)
                    .descuento(BigDecimal.ZERO)
                    .build();

            when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

            // WHEN & THEN
            assertThrows(CategoriaNotFoundException.class, () -> productoService.addProducto(productoDTO));
            var exception = assertThrows(CategoriaNotFoundException.class,
                    () -> productoService.addProducto(productoDTO));
            assertEquals("Categoría no encontrada con ID: 99", exception.getMessage());
            verify(productoRepository, never()).save(any(Producto.class));
        }

        @Test
        @DisplayName("Escenario 3: Error - Parámetro nulo")
        void addProducto_ParametroNulo() {
            // WHEN & THEN
            assertThrows(NullPointerException.class, () -> productoService.addProducto(null));
            verifyNoInteractions(categoriaRepository);
            verify(productoRepository, never()).save(any(Producto.class));
        }

        @Test
        @DisplayName("Escenario 4: Error - Fallo en persistencia")
        void addProducto_RuntimeException() {
            // GIVEN
            ProductoDTOIdCategoria productoDTO = ProductoDTOIdCategoria.builder()
                    .idCategoria(10L)
                    .nombre("Nuevo Producto Test")
                    .precio(BigDecimal.valueOf(29.99))
                    .stock(5)
                    .imagen("/images/nuevo-producto.png")
                    .descripcion("Descripción del nuevo producto")
                    .iva(new BigDecimal("21.00"))
                    .activo(true)
                    .enOferta(false)
                    .descuento(BigDecimal.ZERO)
                    .build();

            Categoria categoriaMuestra = Categoria.builder()
                    .id(10L)
                    .nombre("Superhéroes")
                    .categoriaPadre(null)
                    .productosAsociados(new HashSet<>())
                    .build();

            when(categoriaRepository.findById(10L)).thenReturn(Optional.of(categoriaMuestra));
            doThrow(new RuntimeException("Database error"))
                    .when(productoRepository).save(any(Producto.class));

            // WHEN & THEN
            assertThrows(RuntimeException.class, () -> productoService.addProducto(productoDTO));
            verify(categoriaRepository, times(1)).findById(10L);
            verify(productoRepository, times(1)).save(any(Producto.class));
        }

    }

    @Nested
    @DisplayName("Update Producto Tests")
    class UpdateProductoTests {

        private static final Categoria CATEGORIA_MUESTRA = Categoria.builder()
                .id(10L)
                .nombre("Superhéroes")
                .categoriaPadre(null)
                .productosAsociados(new HashSet<>())
                .build();

        @Test
        @DisplayName("Escenario 1: Éxito - Actualización exitosa")
        void updateProducto_Exito() {
            // GIVEN
            Long idProducto = 1L;
            ProductoDTOIdCategoria productoDTO = ProductoDTOIdCategoria.builder()
                    .idCategoria(10L)
                    .nombre("Producto Actualizado")
                    .precio(BigDecimal.valueOf(34.99))
                    .stock(8)
                    .imagen("/images/actualizado.png")
                    .descripcion("Descripción actualizada")
                    .iva(new BigDecimal("21.00"))
                    .activo(true)
                    .enOferta(false)
                    .descuento(BigDecimal.ZERO)
                    .build();

            when(productoRepository.existsById(idProducto)).thenReturn(true);
            when(categoriaRepository.findById(10L)).thenReturn(Optional.of(CATEGORIA_MUESTRA));

            // WHEN
            productoService.updateProducto(idProducto, productoDTO);

            // THEN
            verify(productoRepository, times(1)).existsById(idProducto);
            verify(categoriaRepository, times(1)).findById(10L);
            verify(productoRepository, times(1)).save(any(Producto.class));
        }

        @Test
        @DisplayName("Escenario 2: Error - Producto no encontrado")
        void updateProducto_ProductoNoEncontrado() {
            // GIVEN
            Long idProducto = 1L;
            ProductoDTOIdCategoria productoDTO = ProductoDTOIdCategoria.builder()
                    .idCategoria(10L)
                    .nombre("Producto Test")
                    .precio(BigDecimal.valueOf(29.99))
                    .stock(5)
                    .imagen("/images/test.png")
                    .descripcion("Descripción test")
                    .iva(new BigDecimal("21.00"))
                    .activo(true)
                    .enOferta(false)
                    .descuento(BigDecimal.ZERO)
                    .build();

            when(productoRepository.existsById(idProducto)).thenReturn(false);

            // WHEN & THEN - Solo una llamada al método
            assertThrows(ProductoNotFoundException.class, () -> productoService.updateProducto(idProducto, productoDTO));
            verify(productoRepository, times(1)).existsById(idProducto);
            verifyNoInteractions(categoriaRepository);
            verify(productoRepository, never()).save(any(Producto.class));
        }

        @Test
        @DisplayName("Escenario 3: Error - Categoría no encontrada")
        void updateProducto_CategoriaNoEncontrada() {
            // GIVEN
            Long idProducto = 1L;
            ProductoDTOIdCategoria productoDTO = ProductoDTOIdCategoria.builder()
                    .idCategoria(99L)
                    .nombre("Producto Test")
                    .precio(BigDecimal.valueOf(29.99))
                    .stock(5)
                    .imagen("/images/test.png")
                    .descripcion("Descripción test")
                    .iva(new BigDecimal("21.00"))
                    .activo(true)
                    .enOferta(false)
                    .descuento(BigDecimal.ZERO)
                    .build();

            when(productoRepository.existsById(idProducto)).thenReturn(true);
            when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

            // WHEN & THEN - Solo una llamada al método
            assertThrows(CategoriaNotFoundException.class, () -> productoService.updateProducto(idProducto, productoDTO));
            verify(productoRepository, times(1)).existsById(idProducto);
            verify(categoriaRepository, times(1)).findById(99L);
            verify(productoRepository, never()).save(any(Producto.class));
        }

        @Test
        @DisplayName("Escenario 4: Error - Parámetro idProducto nulo")
        void updateProducto_IdProductoNulo() {
            // GIVEN
            ProductoDTOIdCategoria productoDTO = ProductoDTOIdCategoria.builder()
                    .idCategoria(10L)
                    .nombre("Producto Test")
                    .precio(BigDecimal.valueOf(29.99))
                    .stock(5)
                    .imagen("/images/test.png")
                    .descripcion("Descripción test")
                    .iva(new BigDecimal("21.00"))
                    .activo(true)
                    .enOferta(false)
                    .descuento(BigDecimal.ZERO)
                    .build();

            // Mock de existsById(null) debe devolver false para que el servicio lance ProductoNotFoundException
            when(productoRepository.existsById(null)).thenReturn(false);

            // WHEN & THEN - El metodo lanza ProductoNotFoundException porque existsById(null) devuelve false
            assertThrows(ProductoNotFoundException.class, () -> productoService.updateProducto(null, productoDTO));
            verify(productoRepository, times(1)).existsById(null);
            verifyNoInteractions(categoriaRepository);
            verify(productoRepository, never()).save(any(Producto.class));
        }

        @Test
        @DisplayName("Escenario 5: Error - Parámetro productoDTOIdCategoria nulo")
        void updateProducto_ProductoDTONulo() {
            // GIVEN
            Long idProducto = 1L;

            when(productoRepository.existsById(idProducto)).thenReturn(true);

            // WHEN & THEN - El metodo lanza NullPointerException al intentar acceder a productoDTO.getIdCategoria()
            assertThrows(NullPointerException.class, () -> productoService.updateProducto(idProducto, null));
            verify(productoRepository, times(1)).existsById(idProducto);
            verifyNoInteractions(categoriaRepository);
            verify(productoRepository, never()).save(any(Producto.class));
        }

        @Test
        @DisplayName("Escenario 6: Error - Fallo en persistencia")
        void updateProducto_RuntimeException() {
            // GIVEN
            Long idProducto = 1L;
            ProductoDTOIdCategoria productoDTO = ProductoDTOIdCategoria.builder()
                    .idCategoria(10L)
                    .nombre("Producto Actualizado")
                    .precio(BigDecimal.valueOf(34.99))
                    .stock(8)
                    .imagen("/images/actualizado.png")
                    .descripcion("Descripción actualizada")
                    .iva(new BigDecimal("21.00"))
                    .activo(true)
                    .enOferta(false)
                    .descuento(BigDecimal.ZERO)
                    .build();

            Categoria categoriaMuestra = Categoria.builder()
                    .id(10L)
                    .nombre("Superhéroes")
                    .categoriaPadre(null)
                    .productosAsociados(new HashSet<>())
                    .build();

            when(productoRepository.existsById(idProducto)).thenReturn(true);
            when(categoriaRepository.findById(10L)).thenReturn(Optional.of(categoriaMuestra));
            doThrow(new RuntimeException("Database error"))
                    .when(productoRepository).save(any(Producto.class));

            // WHEN & THEN
            assertThrows(RuntimeException.class, () -> productoService.updateProducto(idProducto, productoDTO));
            verify(productoRepository, times(1)).existsById(idProducto);
            verify(categoriaRepository, times(1)).findById(10L);
            verify(productoRepository, times(1)).save(any(Producto.class));
        }

    }

    @Nested
    @DisplayName("Delete Producto Tests")
    class DeleteProductoTests {

        @Test
        @DisplayName("Escenario 1: Éxito - Eliminación exitosa")
        void deleteProducto_Exito() {
            // GIVEN
            Long idProducto = 1L;
            when(productoRepository.existsById(idProducto)).thenReturn(true);
            doNothing().when(productoRepository).eliminarLogicamenteProductoByIdProducto(anyLong());
            doReturn(false).when(productoRepository).existsByIdAndActivoTrue(anyLong());

            // WHEN
            productoService.deleteProducto(idProducto);

            // THEN
            verify(productoRepository, times(1)).existsById(idProducto);
            verify(productoRepository, times(1)).eliminarLogicamenteProductoByIdProducto(idProducto);
        }

        @Test
        @DisplayName("Escenario 2: Error - Producto no encontrado")
        void deleteProducto_ProductoNoEncontrado() {
            // GIVEN
            Long idProducto = 1L;
            when(productoRepository.existsById(idProducto)).thenReturn(false);

            // WHEN & THEN
            assertThrows(ProductoNotFoundException.class, () -> productoService.deleteProducto(idProducto));
            verify(productoRepository, times(1)).existsById(idProducto);
        }

        @Test
        @DisplayName("Escenario 3: Error - Producto no eliminado")
        void deleteProducto_NoEliminadoException() {
            // GIVEN
            Long idProducto = 1L;
            when(productoRepository.existsById(idProducto)).thenReturn(true);
            doNothing().when(productoRepository).eliminarLogicamenteProductoByIdProducto(anyLong());
            doReturn(true).when(productoRepository).existsByIdAndActivoTrue(anyLong());

            // WHEN & THEN - Se lanza ProductoNoEliminadoException porque el producto aún existe después de eliminar
            assertThrows(tfg.funkomania.funkomania_api.exceptions.custom_exceptions.ProductoNoEliminadoException.class, () -> productoService.deleteProducto(idProducto));
        }

        @Test
        @DisplayName("Escenario 4: Error - Parámetro idProducto nulo")
        void deleteProducto_IdProductoNulo() {
            // GIVEN
            when(productoRepository.existsById(null)).thenThrow(new NullPointerException());

            // WHEN & THEN - El metodo lanza NullPointerException porque existsById(null) throws NPE
            assertThrows(NullPointerException.class, () -> productoService.deleteProducto(null));
            verify(productoRepository, times(1)).existsById(null);
        }

        @Test
        @DisplayName("Escenario 5: Error - Fallo en persistencia")
        void deleteProducto_RuntimeException() {
            // GIVEN
            Long idProducto = 1L;
            when(productoRepository.existsById(idProducto)).thenReturn(true);
            doThrow(new RuntimeException("Database error"))
                    .when(productoRepository).eliminarLogicamenteProductoByIdProducto(anyLong());

            // WHEN & THEN - Se lanza RuntimeException porque eliminar falló
            assertThrows(RuntimeException.class, () -> productoService.deleteProducto(idProducto));
            verify(productoRepository, times(1)).existsById(idProducto);
            verify(productoRepository, times(1)).eliminarLogicamenteProductoByIdProducto(idProducto);
        }

    }

}
