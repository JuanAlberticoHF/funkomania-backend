package tfg.funkomania.funkomania_api.services;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import tfg.funkomania.funkomania_api.dtos.carrito_dtos.VistaCarritoTotalesContenidoDTOId;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.*;
import tfg.funkomania.funkomania_api.persistence.entities.*;
import tfg.funkomania.funkomania_api.persistence.enums.RoleEnum;
import tfg.funkomania.funkomania_api.persistence.repositories.*;
import tfg.funkomania.funkomania_api.utils.ServiceUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Unit tests for the CarritoService class")
class CarritoServiceTest {

    @Mock
    private ICarritoRepository carritoRepository;

    @Mock
    private IDetalleCarritoRepository detalleCarritoRepository;

    @Mock
    private IProductoRepository productoRepository;

    @Mock
    private EntityManager entityManager;

    @Mock
    private ServiceUtils serviceUtils;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private CarritoServiceImpl carritoServiceImpl;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.setContext(securityContext);
        lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Nested
    @DisplayName("ObtenerCarritoCompletoUsuarioTests")
    class ObtenerCarritoCompletoUsuarioTests {

        @Test
        @DisplayName("Escenario 1: Obtención exitosa - Carrito ya existe")
        void obtenerCarritoCompletoUsuario_CarritoYaExiste() {
            // Given
            Usuario usuario = Usuario.builder()
                    .idUsuario(1L)
                    .nombre("Juan")
                    .activo(true)
                    .rol(RoleEnum.CLIENTE)
                    .build();
            Carrito carrito = Carrito.builder()
                    .idCarrito(10L)
                    .usuario(usuario)
                    .fechaCreacion(LocalDateTime.now())
                    .fechaActualizacion(LocalDateTime.now())
                    .estado(tfg.funkomania.funkomania_api.persistence.enums.EstadoCarritoEnum.ACTIVO)
                    .build();
            usuario.setCarrito(carrito);

            VistaCarritoTotalesContenidoDTOId vistaCarrito = VistaCarritoTotalesContenidoDTOId.builder()
                    .idCarrito(10L)
                    .idUsuario(1L)
                    .totalArticulosDiferentes(1)
                    .totalUnidadesFisicas(1)
                    .baseImponible(BigDecimal.TEN)
                    .totalAPagar(BigDecimal.TEN)
                    .items(new ArrayList<>())
                    .build();

            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuario);
            when(serviceUtils.obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carrito.getIdCarrito())).thenReturn(vistaCarrito);

            // When
            VistaCarritoTotalesContenidoDTOId resultado = carritoServiceImpl.obtenerCarritoCompletoUsuario();

            // Then
            assertNotNull(resultado);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
            verify(serviceUtils, times(1)).obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carrito.getIdCarrito());
        }

        @Test
        @DisplayName("Escenario 2: Obtención exitosa - Carrito no existe (Creación automática)")
        void obtenerCarritoCompletoUsuario_CarritoNoExiste() {
            // Given
            Usuario usuarioSinCarrito = Usuario.builder()
                    .idUsuario(2L)
                    .nombre("Maria")
                    .activo(true)
                    .rol(RoleEnum.CLIENTE)
                    .build();
            usuarioSinCarrito.setCarrito(null);

            Usuario usuarioConCarrito = Usuario.builder()
                    .idUsuario(2L)
                    .nombre("Maria")
                    .activo(true)
                    .rol(RoleEnum.CLIENTE)
                    .build();
            Carrito carrito = Carrito.builder()
                    .idCarrito(20L)
                    .usuario(usuarioConCarrito)
                    .fechaCreacion(LocalDateTime.now())
                    .fechaActualizacion(LocalDateTime.now())
                    .estado(tfg.funkomania.funkomania_api.persistence.enums.EstadoCarritoEnum.ACTIVO)
                    .build();
            usuarioConCarrito.setCarrito(carrito);

            VistaCarritoTotalesContenidoDTOId vistaCarrito = VistaCarritoTotalesContenidoDTOId.builder()
                    .idCarrito(20L)
                    .idUsuario(2L)
                    .totalArticulosDiferentes(1)
                    .totalUnidadesFisicas(1)
                    .baseImponible(BigDecimal.TEN)
                    .totalAPagar(BigDecimal.TEN)
                    .items(new ArrayList<>())
                    .build();

            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuarioSinCarrito);
            when(serviceUtils.crearCarritoParaUsuario(usuarioSinCarrito)).thenReturn(usuarioConCarrito);
            when(serviceUtils.obtenerCarritoCompletoDelUsuario(usuarioConCarrito.getIdUsuario(), carrito.getIdCarrito())).thenReturn(vistaCarrito);

            // When
            VistaCarritoTotalesContenidoDTOId resultado = carritoServiceImpl.obtenerCarritoCompletoUsuario();

            // Then
            assertNotNull(resultado);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
            verify(serviceUtils, times(1)).crearCarritoParaUsuario(usuarioSinCarrito);
            verify(serviceUtils, times(1)).obtenerCarritoCompletoDelUsuario(usuarioConCarrito.getIdUsuario(), carrito.getIdCarrito());
        }

        @Test
        @DisplayName("Escenario 3: Error - Fallo de autenticación")
        void obtenerCarritoCompletoUsuario_FalloAutenticacion() {
            // Given
            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(null);

            // When & Then
            assertThrows(NullPointerException.class, () -> carritoServiceImpl.obtenerCarritoCompletoUsuario());
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
        }
    }

    @Nested
    @DisplayName("AgregarProductoAlCarritoTests")
    class AgregarProductoAlCarritoTests {

        @Test
        @DisplayName("Escenario 1: Agregar producto nuevo - Éxito")
        void agregarProductoAlCarrito_ProductoNuevo_Exito() {
            // Given
            Long idProducto = 1L;
            Integer cantidad = 5;
            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto 1")
                    .precio(java.math.BigDecimal.TEN)
                    .stock(100)
                    .activo(true)
                    .enOferta(false)
                    .descuento(java.math.BigDecimal.ZERO)
                    .iva(java.math.BigDecimal.ZERO)
                    .build();
            
            Usuario usuario = Usuario.builder()
                    .idUsuario(1L)
                    .nombre("Juan")
                    .activo(true)
                    .rol(RoleEnum.CLIENTE)
                    .build();
            Carrito carritoUsuario = Carrito.builder()
                    .idCarrito(10L)
                    .usuario(usuario)
                    .fechaCreacion(java.time.LocalDateTime.now())
                    .fechaActualizacion(java.time.LocalDateTime.now())
                    .estado(tfg.funkomania.funkomania_api.persistence.enums.EstadoCarritoEnum.ACTIVO)
                    .build();
            usuario.setCarrito(carritoUsuario);

            when(productoRepository.findById(idProducto)).thenReturn(Optional.of(producto));
            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuario);
            when(detalleCarritoRepository.findById(any(DetalleCarritoId.class))).thenReturn(Optional.empty());
            
            VistaCarritoTotalesContenidoDTOId vistaCarrito = VistaCarritoTotalesContenidoDTOId.builder()
                    .idCarrito(10L)
                    .idUsuario(1L)
                    .totalArticulosDiferentes(1)
                    .totalUnidadesFisicas(1)
                    .baseImponible(BigDecimal.TEN)
                    .totalAPagar(BigDecimal.TEN)
                    .items(new ArrayList<>())
                    .build();
            when(serviceUtils.obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito())).thenReturn(vistaCarrito);

            // When
            VistaCarritoTotalesContenidoDTOId resultado = carritoServiceImpl.agregarProductoAlCarrito(idProducto, cantidad);

            // Then
            assertNotNull(resultado);
            verify(productoRepository, times(1)).findById(idProducto);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
            verify(detalleCarritoRepository, times(1)).agregarProductoAlCarrito(usuario.getIdUsuario(), producto.getId(), cantidad);
            verify(carritoRepository, times(1)).updateFechaActualizacionByIdCarrito(carritoUsuario.getIdCarrito());
            verify(serviceUtils, times(1)).obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito());
        }

        @Test
        @DisplayName("Escenario 2: Error - Producto no encontrado")
        void agregarProductoAlCarrito_ProductoNoEncontrado() {
            // Given
            Long idProducto = null;
            Integer cantidad = 5;
            
            when(productoRepository.findById(idProducto)).thenReturn(Optional.empty());

            // When & Then
            assertThrows(ProductoNotFoundException.class, 
                () -> carritoServiceImpl.agregarProductoAlCarrito(idProducto, cantidad));
            
            verify(productoRepository, times(1)).findById(idProducto);
            verifyNoInteractions(detalleCarritoRepository);
            verifyNoInteractions(carritoRepository);
        }

        @Test
        @DisplayName("Escenario 3: Agregar producto - Carrito no existe (Creación automática)")
        void agregarProductoAlCarrito_CarritoNoExiste() {
            // Given
            Long idProducto = 1L;
            Integer cantidad = 5;
            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto 1")
                    .precio(java.math.BigDecimal.TEN)
                    .stock(100)
                    .activo(true)
                    .enOferta(false)
                    .descuento(java.math.BigDecimal.ZERO)
                    .iva(java.math.BigDecimal.ZERO)
                    .build();
            
            Usuario usuarioSinCarrito = Usuario.builder()
                    .idUsuario(2L)
                    .nombre("Maria")
                    .activo(true)
                    .rol(RoleEnum.CLIENTE)
                    .build();
            usuarioSinCarrito.setCarrito(null);

            Usuario usuarioConCarrito = Usuario.builder()
                    .idUsuario(2L)
                    .nombre("Maria")
                    .activo(true)
                    .rol(RoleEnum.CLIENTE)
                    .build();
            Carrito carritoUsuario = Carrito.builder()
                    .idCarrito(20L)
                    .usuario(usuarioConCarrito)
                    .fechaCreacion(java.time.LocalDateTime.now())
                    .fechaActualizacion(java.time.LocalDateTime.now())
                    .estado(tfg.funkomania.funkomania_api.persistence.enums.EstadoCarritoEnum.ACTIVO)
                    .build();
            usuarioConCarrito.setCarrito(carritoUsuario);

            when(productoRepository.findById(idProducto)).thenReturn(Optional.of(producto));
            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuarioSinCarrito);
            when(serviceUtils.crearCarritoParaUsuario(usuarioSinCarrito)).thenReturn(usuarioConCarrito);
            when(detalleCarritoRepository.findById(any(DetalleCarritoId.class))).thenReturn(Optional.empty());
            
            VistaCarritoTotalesContenidoDTOId vistaCarrito = VistaCarritoTotalesContenidoDTOId.builder()
                    .idCarrito(20L)
                    .idUsuario(2L)
                    .totalArticulosDiferentes(1)
                    .totalUnidadesFisicas(1)
                    .baseImponible(BigDecimal.TEN)
                    .totalAPagar(BigDecimal.TEN)
                    .items(new ArrayList<>())
                    .build();
            when(serviceUtils.obtenerCarritoCompletoDelUsuario(usuarioConCarrito.getIdUsuario(), carritoUsuario.getIdCarrito())).thenReturn(vistaCarrito);

            // When
            VistaCarritoTotalesContenidoDTOId resultado = carritoServiceImpl.agregarProductoAlCarrito(idProducto, cantidad);

            // Then
            assertNotNull(resultado);
            verify(productoRepository, times(1)).findById(idProducto);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
            verify(serviceUtils, times(1)).crearCarritoParaUsuario(usuarioSinCarrito);
            verify(detalleCarritoRepository, times(1)).agregarProductoAlCarrito(usuarioConCarrito.getIdUsuario(), producto.getId(), cantidad);
            verify(carritoRepository, times(1)).updateFechaActualizacionByIdCarrito(carritoUsuario.getIdCarrito());
            verify(serviceUtils, times(1)).obtenerCarritoCompletoDelUsuario(usuarioConCarrito.getIdUsuario(), carritoUsuario.getIdCarrito());
        }

        @Test
        @DisplayName("Escenario 4: Agregar producto existente - Error en persistencia (save)")
        void agregarProductoAlCarrito_ExistenteErrorSave() {
            // Given
            Long idProducto = 1L;
            Integer cantidad = 5;
            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto 1")
                    .precio(java.math.BigDecimal.TEN)
                    .stock(100)
                    .activo(true)
                    .enOferta(false)
                    .descuento(java.math.BigDecimal.ZERO)
                    .iva(java.math.BigDecimal.ZERO)
                    .build();
            
            Usuario usuario = Usuario.builder()
                    .idUsuario(1L)
                    .nombre("Juan")
                    .activo(true)
                    .rol(RoleEnum.CLIENTE)
                    .build();
            Carrito carritoUsuario = Carrito.builder()
                    .idCarrito(10L)
                    .usuario(usuario)
                    .fechaCreacion(java.time.LocalDateTime.now())
                    .fechaActualizacion(java.time.LocalDateTime.now())
                    .estado(tfg.funkomania.funkomania_api.persistence.enums.EstadoCarritoEnum.ACTIVO)
                    .build();
            usuario.setCarrito(carritoUsuario);

            DetalleCarrito detalleCarrito = DetalleCarrito.builder()
                    .id(new DetalleCarritoId(carritoUsuario.getIdCarrito(), idProducto))
                    .carrito(carritoUsuario)
                    .producto(producto)
                    .cantidad(1)
                    .build();

            when(productoRepository.findById(idProducto)).thenReturn(Optional.of(producto));
            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuario);
            when(detalleCarritoRepository.findById(any(DetalleCarritoId.class))).thenReturn(Optional.of(detalleCarrito));
            when(detalleCarritoRepository.save(any(DetalleCarrito.class))).thenThrow(new RuntimeException("Error save"));

            // When & Then
            assertThrows(RuntimeException.class, () -> carritoServiceImpl.agregarProductoAlCarrito(idProducto, cantidad));
            
            verify(productoRepository, times(1)).findById(idProducto);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
            verify(detalleCarritoRepository, times(1)).save(any(DetalleCarrito.class));
            verify(carritoRepository, never()).updateFechaActualizacionByIdCarrito(any());
        }

        @Test
        @DisplayName("Escenario 5: Agregar producto nuevo - Error en persistencia (agregarProductoAlCarrito)")
        void agregarProductoAlCarrito_NuevoErrorAgregar() {
            // Given
            Long idProducto = 1L;
            Integer cantidad = 5;
            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto 1")
                    .precio(java.math.BigDecimal.TEN)
                    .stock(100)
                    .activo(true)
                    .enOferta(false)
                    .descuento(java.math.BigDecimal.ZERO)
                    .iva(java.math.BigDecimal.ZERO)
                    .build();
            
            Usuario usuario = Usuario.builder()
                    .idUsuario(1L)
                    .nombre("Juan")
                    .activo(true)
                    .rol(RoleEnum.CLIENTE)
                    .build();
            Carrito carritoUsuario = Carrito.builder()
                    .idCarrito(10L)
                    .usuario(usuario)
                    .fechaCreacion(java.time.LocalDateTime.now())
                    .fechaActualizacion(java.time.LocalDateTime.now())
                    .estado(tfg.funkomania.funkomania_api.persistence.enums.EstadoCarritoEnum.ACTIVO)
                    .build();
            usuario.setCarrito(carritoUsuario);

            when(productoRepository.findById(idProducto)).thenReturn(Optional.of(producto));
            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuario);
            when(detalleCarritoRepository.findById(any(DetalleCarritoId.class))).thenReturn(Optional.empty());
            doThrow(new RuntimeException("Error agregar")).when(detalleCarritoRepository).agregarProductoAlCarrito(anyLong(), anyLong(), anyInt());

            // When & Then
            assertThrows(RuntimeException.class, () -> carritoServiceImpl.agregarProductoAlCarrito(idProducto, cantidad));
            
            verify(productoRepository, times(1)).findById(idProducto);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
            verify(detalleCarritoRepository, times(1)).agregarProductoAlCarrito(anyLong(), anyLong(), anyInt());
            verifyNoInteractions(carritoRepository);
        }

        @Test
        @DisplayName("Escenario 6: Error - Fallo de autenticación")
        void agregarProductoAlCarrito_FalloAutenticacion() {
            // Given
            Long idProducto = 1L;
            Integer cantidad = 5;
            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto 1")
                    .precio(java.math.BigDecimal.TEN)
                    .stock(100)
                    .activo(true)
                    .enOferta(false)
                    .descuento(java.math.BigDecimal.ZERO)
                    .iva(java.math.BigDecimal.ZERO)
                    .build();

            when(productoRepository.findById(idProducto)).thenReturn(Optional.of(producto));
            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(null);

            // When & Then
            assertThrows(NullPointerException.class, () -> carritoServiceImpl.agregarProductoAlCarrito(idProducto, cantidad));
            
            verify(productoRepository, times(1)).findById(idProducto);
            verifyNoInteractions(detalleCarritoRepository);
            verifyNoInteractions(carritoRepository);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
        }
    }

    @Nested
    @DisplayName("ActualizarCantidadProductoTests")
    class ActualizarCantidadProductoTests {

        @Test
        @DisplayName("Escenario 1: Actualización exitosa - Producto con suficiente stock")
        void actualizarCantidadProducto_ExitoSuficienteStock() {
            // Given
            Long idProducto = 1L;
            Integer cantidad = 5;
            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto 1")
                    .precio(java.math.BigDecimal.TEN)
                    .stock(10)
                    .activo(true)
                    .enOferta(false)
                    .descuento(java.math.BigDecimal.ZERO)
                    .iva(java.math.BigDecimal.ZERO)
                    .build();

            Usuario usuario = Usuario.builder()
                    .idUsuario(1L)
                    .nombre("Juan")
                    .activo(true)
                    .rol(RoleEnum.CLIENTE)
                    .build();
            Carrito carritoUsuario = Carrito.builder()
                    .idCarrito(10L)
                    .usuario(usuario)
                    .fechaCreacion(java.time.LocalDateTime.now())
                    .fechaActualizacion(java.time.LocalDateTime.now())
                    .estado(tfg.funkomania.funkomania_api.persistence.enums.EstadoCarritoEnum.ACTIVO)
                    .build();
            usuario.setCarrito(carritoUsuario);

            DetalleCarrito detalleCarrito = DetalleCarrito.builder()
                    .id(new DetalleCarritoId(carritoUsuario.getIdCarrito(), idProducto))
                    .carrito(carritoUsuario)
                    .producto(producto)
                    .cantidad(1)
                    .build();

            VistaCarritoTotalesContenidoDTOId vistaCarrito = VistaCarritoTotalesContenidoDTOId.builder()
                    .idCarrito(10L)
                    .idUsuario(1L)
                    .totalArticulosDiferentes(1)
                    .totalUnidadesFisicas(1)
                    .baseImponible(BigDecimal.TEN)
                    .totalAPagar(BigDecimal.TEN)
                    .items(new ArrayList<>())
                    .build();

            when(productoRepository.findById(idProducto)).thenReturn(Optional.of(producto));
            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuario);
            when(detalleCarritoRepository.findById(any(DetalleCarritoId.class))).thenReturn(Optional.of(detalleCarrito));
            when(serviceUtils.obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito())).thenReturn(vistaCarrito);

            // When
            VistaCarritoTotalesContenidoDTOId resultado = carritoServiceImpl.actualizarCantidadProducto(idProducto, cantidad);

            // Then
            assertNotNull(resultado);
            verify(productoRepository, times(1)).findById(idProducto);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();

            ArgumentCaptor<DetalleCarrito> detalleCaptor = ArgumentCaptor.forClass(DetalleCarrito.class);
            verify(detalleCarritoRepository, times(1)).save(detalleCaptor.capture());
            assertEquals(5, detalleCaptor.getValue().getCantidad());

            verify(carritoRepository, times(1)).updateFechaActualizacionByIdCarrito(carritoUsuario.getIdCarrito());
            verify(serviceUtils, times(1)).obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito());
        }

        @Test
        @DisplayName("Escenario 2: Éxito sin efecto - Stock insuficiente para actualización")
        void actualizarCantidadProducto_SinEfectoStockInsuficiente() {
            // Given
            Long idProducto = 1L;
            Integer cantidad = 20;
            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto 1")
                    .precio(java.math.BigDecimal.TEN)
                    .stock(10)
                    .activo(true)
                    .enOferta(false)
                    .descuento(java.math.BigDecimal.ZERO)
                    .iva(java.math.BigDecimal.ZERO)
                    .build();

            Usuario usuario = Usuario.builder()
                    .idUsuario(1L)
                    .nombre("Juan")
                    .activo(true)
                    .rol(RoleEnum.CLIENTE)
                    .build();
            Carrito carritoUsuario = Carrito.builder()
                    .idCarrito(10L)
                    .usuario(usuario)
                    .fechaCreacion(java.time.LocalDateTime.now())
                    .fechaActualizacion(java.time.LocalDateTime.now())
                    .estado(tfg.funkomania.funkomania_api.persistence.enums.EstadoCarritoEnum.ACTIVO)
                    .build();
            usuario.setCarrito(carritoUsuario);

            DetalleCarrito detalleCarrito = DetalleCarrito.builder()
                    .id(new DetalleCarritoId(carritoUsuario.getIdCarrito(), idProducto))
                    .carrito(carritoUsuario)
                    .producto(producto)
                    .cantidad(1)
                    .build();

            VistaCarritoTotalesContenidoDTOId vistaCarrito = VistaCarritoTotalesContenidoDTOId.builder()
                    .idCarrito(10L)
                    .idUsuario(1L)
                    .totalArticulosDiferentes(1)
                    .totalUnidadesFisicas(1)
                    .baseImponible(BigDecimal.TEN)
                    .totalAPagar(BigDecimal.TEN)
                    .items(new ArrayList<>())
                    .build();

            when(productoRepository.findById(idProducto)).thenReturn(Optional.of(producto));
            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuario);
            when(detalleCarritoRepository.findById(any(DetalleCarritoId.class))).thenReturn(Optional.of(detalleCarrito));
            when(serviceUtils.obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito())).thenReturn(vistaCarrito);

            // When
            VistaCarritoTotalesContenidoDTOId resultado = carritoServiceImpl.actualizarCantidadProducto(idProducto, cantidad);

            // Then
            assertNotNull(resultado);
            verify(productoRepository, times(1)).findById(idProducto);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
            verify(detalleCarritoRepository, times(1)).findById(any());
            verify(detalleCarritoRepository, never()).save(any());
            verify(carritoRepository, never()).updateFechaActualizacionByIdCarrito(any());
            verify(serviceUtils, times(1)).obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito());
        }

        @Test
        @DisplayName("Escenario 3: Error - Producto no encontrado")
        void actualizarCantidadProducto_ErrorProductoNoEncontrado() {
            // Given
            Long idProducto = null;
            Integer cantidad = 5;

            when(productoRepository.findById(idProducto)).thenReturn(Optional.empty());

            // When & Then
            ProductoNotFoundException exception = assertThrows(ProductoNotFoundException.class,
                    () -> carritoServiceImpl.actualizarCantidadProducto(idProducto, cantidad));
            assertEquals("Producto deseado no encontrado", exception.getMessage());

            verify(productoRepository, times(1)).findById(idProducto);
            verifyNoInteractions(detalleCarritoRepository);
            verifyNoInteractions(carritoRepository);
        }

        @Test
        @DisplayName("Escenario 4: Error - Carrito no encontrado")
        void actualizarCantidadProducto_ErrorCarritoNoEncontrado() {
            // Given
            Long idProducto = 1L;
            Integer cantidad = 5;
            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto 1")
                    .precio(java.math.BigDecimal.TEN)
                    .stock(10)
                    .activo(true)
                    .enOferta(false)
                    .descuento(java.math.BigDecimal.ZERO)
                    .iva(java.math.BigDecimal.ZERO)
                    .build();

            Usuario usuario = Usuario.builder()
                    .idUsuario(1L)
                    .nombre("Juan")
                    .activo(true)
                    .rol(RoleEnum.CLIENTE)
                    .build();
            usuario.setCarrito(null);

            when(productoRepository.findById(idProducto)).thenReturn(Optional.of(producto));
            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuario);

            // When & Then
            CarritoNotFoundException exception = assertThrows(CarritoNotFoundException.class,
                    () -> carritoServiceImpl.actualizarCantidadProducto(idProducto, cantidad));
            assertEquals("Carrito no encontrado", exception.getMessage());

            verify(productoRepository, times(1)).findById(idProducto);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
            verifyNoInteractions(detalleCarritoRepository);
            verifyNoInteractions(carritoRepository);
        }

        @Test
        @DisplayName("Escenario 5: Error - Producto no encontrado en el carrito")
        void actualizarCantidadProducto_ErrorProductoNoEncontradoEnCarrito() {
            // Given
            Long idProducto = 1L;
            Integer cantidad = 5;
            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto 1")
                    .precio(java.math.BigDecimal.TEN)
                    .stock(10)
                    .activo(true)
                    .enOferta(false)
                    .descuento(java.math.BigDecimal.ZERO)
                    .iva(java.math.BigDecimal.ZERO)
                    .build();

            Usuario usuario = Usuario.builder()
                    .idUsuario(1L)
                    .nombre("Juan")
                    .activo(true)
                    .rol(RoleEnum.CLIENTE)
                    .build();
            Carrito carritoUsuario = Carrito.builder()
                    .idCarrito(10L)
                    .usuario(usuario)
                    .fechaCreacion(java.time.LocalDateTime.now())
                    .fechaActualizacion(java.time.LocalDateTime.now())
                    .estado(tfg.funkomania.funkomania_api.persistence.enums.EstadoCarritoEnum.ACTIVO)
                    .build();
            usuario.setCarrito(carritoUsuario);

            when(productoRepository.findById(idProducto)).thenReturn(Optional.of(producto));
            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuario);
            when(detalleCarritoRepository.findById(any(DetalleCarritoId.class))).thenReturn(Optional.empty());

            // When & Then
            ProductoNotFoundInCarritoException exception = assertThrows(ProductoNotFoundInCarritoException.class,
                    () -> carritoServiceImpl.actualizarCantidadProducto(idProducto, cantidad));
            assertEquals("El producto con id " + idProducto + " no se encuentra en el carrito del usuario", exception.getMessage());

            verify(productoRepository, times(1)).findById(idProducto);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
            verify(detalleCarritoRepository, times(1)).findById(any());
            verify(detalleCarritoRepository, never()).save(any());
            verifyNoInteractions(carritoRepository);
        }

        @Test
        @DisplayName("Escenario 6: Error - Fallo en persistencia al guardar detalle")
        void actualizarCantidadProducto_ErrorFalloPersistencia() {
            // Given
            Long idProducto = 1L;
            Integer cantidad = 5;
            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto 1")
                    .precio(java.math.BigDecimal.TEN)
                    .stock(10)
                    .activo(true)
                    .enOferta(false)
                    .descuento(java.math.BigDecimal.ZERO)
                    .iva(java.math.BigDecimal.ZERO)
                    .build();

            Usuario usuario = Usuario.builder()
                    .idUsuario(1L)
                    .nombre("Juan")
                    .activo(true)
                    .rol(RoleEnum.CLIENTE)
                    .build();
            Carrito carritoUsuario = Carrito.builder()
                    .idCarrito(10L)
                    .usuario(usuario)
                    .fechaCreacion(java.time.LocalDateTime.now())
                    .fechaActualizacion(java.time.LocalDateTime.now())
                    .estado(tfg.funkomania.funkomania_api.persistence.enums.EstadoCarritoEnum.ACTIVO)
                    .build();
            usuario.setCarrito(carritoUsuario);

            DetalleCarrito detalleCarrito = DetalleCarrito.builder()
                    .id(new DetalleCarritoId(carritoUsuario.getIdCarrito(), idProducto))
                    .carrito(carritoUsuario)
                    .producto(producto)
                    .cantidad(1)
                    .build();

            when(productoRepository.findById(idProducto)).thenReturn(Optional.of(producto));
            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuario);
            when(detalleCarritoRepository.findById(any(DetalleCarritoId.class))).thenReturn(Optional.of(detalleCarrito));
            doThrow(new RuntimeException("Error save")).when(detalleCarritoRepository).save(any(DetalleCarrito.class));

            // When & Then
            assertThrows(RuntimeException.class, () -> carritoServiceImpl.actualizarCantidadProducto(idProducto, cantidad));

            verify(productoRepository, times(1)).findById(idProducto);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
            verify(detalleCarritoRepository, times(1)).findById(any());
            verify(detalleCarritoRepository, times(1)).save(any(DetalleCarrito.class));
            verify(carritoRepository, never()).updateFechaActualizacionByIdCarrito(any());
        }

        @Test
        @DisplayName("Escenario 7: Error - Fallo de autenticación")
        void actualizarCantidadProducto_ErrorFalloAutenticacion() {
            // Given
            Long idProducto = 1L;
            Integer cantidad = 5;
            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto 1")
                    .precio(java.math.BigDecimal.TEN)
                    .stock(10)
                    .activo(true)
                    .enOferta(false)
                    .descuento(java.math.BigDecimal.ZERO)
                    .iva(java.math.BigDecimal.ZERO)
                    .build();

            when(productoRepository.findById(idProducto)).thenReturn(Optional.of(producto));
            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(null);

            // When & Then
            assertThrows(NullPointerException.class, () -> carritoServiceImpl.actualizarCantidadProducto(idProducto, cantidad));

            verify(productoRepository, times(1)).findById(idProducto);
            verifyNoInteractions(detalleCarritoRepository);
            verifyNoInteractions(carritoRepository);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
        }

        @Test
        @DisplayName("Escenario 8: Error - Cantidad nula (NullPointerException)")
        void actualizarCantidadProducto_ErrorCantidadNula() {
            // Given
            Long idProducto = 1L;
            Integer cantidad = null;
            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto 1")
                    .precio(java.math.BigDecimal.TEN)
                    .stock(10)
                    .activo(true)
                    .enOferta(false)
                    .descuento(java.math.BigDecimal.ZERO)
                    .iva(java.math.BigDecimal.ZERO)
                    .build();

            Usuario usuario = Usuario.builder()
                    .idUsuario(1L)
                    .nombre("Juan")
                    .activo(true)
                    .rol(RoleEnum.CLIENTE)
                    .build();
            Carrito carritoUsuario = Carrito.builder()
                    .idCarrito(10L)
                    .usuario(usuario)
                    .fechaCreacion(java.time.LocalDateTime.now())
                    .fechaActualizacion(java.time.LocalDateTime.now())
                    .estado(tfg.funkomania.funkomania_api.persistence.enums.EstadoCarritoEnum.ACTIVO)
                    .build();
            usuario.setCarrito(carritoUsuario);

            DetalleCarrito detalleCarrito = DetalleCarrito.builder()
                    .id(new DetalleCarritoId(carritoUsuario.getIdCarrito(), idProducto))
                    .carrito(carritoUsuario)
                    .producto(producto)
                    .cantidad(1)
                    .build();

            when(productoRepository.findById(idProducto)).thenReturn(Optional.of(producto));
            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuario);
            when(detalleCarritoRepository.findById(any(DetalleCarritoId.class))).thenReturn(Optional.of(detalleCarrito));

            // When & Then
            assertThrows(NullPointerException.class, () -> carritoServiceImpl.actualizarCantidadProducto(idProducto, cantidad));

            verify(productoRepository, times(1)).findById(idProducto);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
            verify(detalleCarritoRepository, times(1)).findById(any());
        }
    }

    @Nested
    @DisplayName("EliminarProductoDelCarritoTests")
    class EliminarProductoDelCarritoTests {

        @Test
        @DisplayName("Escenario 1: Eliminación exitosa")
        void eliminarProductoDelCarrito_Exito() {
            // Given
            Long idProducto = 1L;
            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto 1")
                    .precio(java.math.BigDecimal.TEN)
                    .stock(10)
                    .activo(true)
                    .enOferta(false)
                    .descuento(java.math.BigDecimal.ZERO)
                    .iva(java.math.BigDecimal.ZERO)
                    .build();

            Usuario usuario = Usuario.builder()
                    .idUsuario(1L)
                    .nombre("Juan")
                    .activo(true)
                    .rol(RoleEnum.CLIENTE)
                    .build();
            Carrito carritoUsuario = Carrito.builder()
                    .idCarrito(10L)
                    .usuario(usuario)
                    .fechaCreacion(java.time.LocalDateTime.now())
                    .fechaActualizacion(java.time.LocalDateTime.now())
                    .estado(tfg.funkomania.funkomania_api.persistence.enums.EstadoCarritoEnum.ACTIVO)
                    .build();
            usuario.setCarrito(carritoUsuario);

            DetalleCarrito detalleCarrito = DetalleCarrito.builder()
                    .id(new DetalleCarritoId(carritoUsuario.getIdCarrito(), idProducto))
                    .carrito(carritoUsuario)
                    .producto(producto)
                    .cantidad(1)
                    .build();

            VistaCarritoTotalesContenidoDTOId vistaCarrito = VistaCarritoTotalesContenidoDTOId.builder()
                    .idCarrito(10L)
                    .idUsuario(1L)
                    .totalArticulosDiferentes(1)
                    .totalUnidadesFisicas(1)
                    .baseImponible(BigDecimal.TEN)
                    .totalAPagar(BigDecimal.TEN)
                    .items(new ArrayList<>())
                    .build();

            when(productoRepository.findById(idProducto)).thenReturn(Optional.of(producto));
            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuario);
            when(detalleCarritoRepository.findById(any(DetalleCarritoId.class))).thenReturn(Optional.of(detalleCarrito));
            when(serviceUtils.obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito())).thenReturn(vistaCarrito);

            // When
            VistaCarritoTotalesContenidoDTOId resultado = carritoServiceImpl.eliminarProductoDelCarrito(idProducto);

            // Then
            assertNotNull(resultado);
            verify(productoRepository, times(1)).findById(idProducto);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
            verify(detalleCarritoRepository, times(1)).delete(detalleCarrito);
            verify(carritoRepository, times(1)).updateFechaActualizacionByIdCarrito(carritoUsuario.getIdCarrito());
            verify(serviceUtils, times(1)).obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito());
        }

        @Test
        @DisplayName("Escenario 2: Error - Producto no encontrado")
        void eliminarProductoDelCarrito_ProductoNoEncontrado() {
            // Given
            Long idProducto = null;
            when(productoRepository.findById(idProducto)).thenReturn(Optional.empty());

            // When & Then
            ProductoNotFoundException exception = assertThrows(ProductoNotFoundException.class,
                    () -> carritoServiceImpl.eliminarProductoDelCarrito(idProducto));
            assertEquals("Producto deseado no encontrado", exception.getMessage());

            verify(productoRepository, times(1)).findById(idProducto);
            verifyNoInteractions(detalleCarritoRepository);
            verifyNoInteractions(carritoRepository);
        }

        @Test
        @DisplayName("Escenario 3: Error - Carrito no encontrado")
        void eliminarProductoDelCarrito_CarritoNoEncontrado() {
            // Given
            Long idProducto = 1L;
            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto 1")
                    .precio(java.math.BigDecimal.TEN)
                    .stock(10)
                    .activo(true)
                    .enOferta(false)
                    .descuento(java.math.BigDecimal.ZERO)
                    .iva(java.math.BigDecimal.ZERO)
                    .build();

            Usuario usuario = Usuario.builder()
                    .idUsuario(1L)
                    .nombre("Juan")
                    .activo(true)
                    .rol(RoleEnum.CLIENTE)
                    .build();
            usuario.setCarrito(null);

            when(productoRepository.findById(idProducto)).thenReturn(Optional.of(producto));
            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuario);

            // When & Then
            CarritoNotFoundException exception = assertThrows(CarritoNotFoundException.class,
                    () -> carritoServiceImpl.eliminarProductoDelCarrito(idProducto));
            assertEquals("Carrito no encontrado", exception.getMessage());

            verify(productoRepository, times(1)).findById(idProducto);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
            verifyNoInteractions(detalleCarritoRepository);
            verifyNoInteractions(carritoRepository);
        }

        @Test
        @DisplayName("Escenario 4: Error - Producto no encontrado en el carrito")
        void eliminarProductoDelCarrito_ProductoNoEncontradoEnCarrito() {
            // Given
            Long idProducto = 1L;
            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto 1")
                    .precio(java.math.BigDecimal.TEN)
                    .stock(10)
                    .activo(true)
                    .enOferta(false)
                    .descuento(java.math.BigDecimal.ZERO)
                    .iva(java.math.BigDecimal.ZERO)
                    .build();

            Usuario usuario = Usuario.builder()
                    .idUsuario(1L)
                    .nombre("Juan")
                    .activo(true)
                    .rol(RoleEnum.CLIENTE)
                    .build();
            Carrito carritoUsuario = Carrito.builder()
                    .idCarrito(10L)
                    .usuario(usuario)
                    .fechaCreacion(java.time.LocalDateTime.now())
                    .fechaActualizacion(java.time.LocalDateTime.now())
                    .estado(tfg.funkomania.funkomania_api.persistence.enums.EstadoCarritoEnum.ACTIVO)
                    .build();
            usuario.setCarrito(carritoUsuario);

            when(productoRepository.findById(idProducto)).thenReturn(Optional.of(producto));
            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuario);
            when(detalleCarritoRepository.findById(any(DetalleCarritoId.class))).thenReturn(Optional.empty());

            // When & Then
            ProductoNotFoundInCarritoException exception = assertThrows(ProductoNotFoundInCarritoException.class,
                    () -> carritoServiceImpl.eliminarProductoDelCarrito(idProducto));
            assertEquals("El producto con id " + idProducto + " no se encuentra en el carrito del usuario", exception.getMessage());

            verify(productoRepository, times(1)).findById(idProducto);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
            verify(detalleCarritoRepository, times(1)).findById(any());
            verify(detalleCarritoRepository, never()).delete(any());
            verifyNoInteractions(carritoRepository);
        }

        @Test
        @DisplayName("Escenario 5: Error - Fallo en persistencia al eliminar")
        void eliminarProductoDelCarrito_ErrorPersistencia() {
            // Given
            Long idProducto = 1L;
            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto 1")
                    .precio(java.math.BigDecimal.TEN)
                    .stock(10)
                    .activo(true)
                    .enOferta(false)
                    .descuento(java.math.BigDecimal.ZERO)
                    .iva(java.math.BigDecimal.ZERO)
                    .build();

            Usuario usuario = Usuario.builder()
                    .idUsuario(1L)
                    .nombre("Juan")
                    .activo(true)
                    .rol(RoleEnum.CLIENTE)
                    .build();
            Carrito carritoUsuario = Carrito.builder()
                    .idCarrito(10L)
                    .usuario(usuario)
                    .fechaCreacion(java.time.LocalDateTime.now())
                    .fechaActualizacion(java.time.LocalDateTime.now())
                    .estado(tfg.funkomania.funkomania_api.persistence.enums.EstadoCarritoEnum.ACTIVO)
                    .build();
            usuario.setCarrito(carritoUsuario);

            DetalleCarrito detalleCarrito = DetalleCarrito.builder()
                    .id(new DetalleCarritoId(carritoUsuario.getIdCarrito(), idProducto))
                    .carrito(carritoUsuario)
                    .producto(producto)
                    .cantidad(1)
                    .build();

            when(productoRepository.findById(idProducto)).thenReturn(Optional.of(producto));
            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuario);
            when(detalleCarritoRepository.findById(any(DetalleCarritoId.class))).thenReturn(Optional.of(detalleCarrito));
            doThrow(new RuntimeException("Error delete")).when(detalleCarritoRepository).delete(detalleCarrito);

            // When & Then
            assertThrows(RuntimeException.class, () -> carritoServiceImpl.eliminarProductoDelCarrito(idProducto));

            verify(productoRepository, times(1)).findById(idProducto);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
            verify(detalleCarritoRepository, times(1)).delete(detalleCarrito);
            verify(carritoRepository, never()).updateFechaActualizacionByIdCarrito(any());
        }

        @Test
        @DisplayName("Escenario 6: Error - Fallo de autenticación")
        void eliminarProductoDelCarrito_ErrorAutenticacion() {
            // Given
            Long idProducto = 1L;
            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto 1")
                    .precio(java.math.BigDecimal.TEN)
                    .stock(10)
                    .activo(true)
                    .enOferta(false)
                    .descuento(java.math.BigDecimal.ZERO)
                    .iva(java.math.BigDecimal.ZERO)
                    .build();

            when(productoRepository.findById(idProducto)).thenReturn(Optional.of(producto));
            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(null);

            // When & Then
            assertThrows(NullPointerException.class, () -> carritoServiceImpl.eliminarProductoDelCarrito(idProducto));

            verify(productoRepository, times(1)).findById(idProducto);
            verifyNoInteractions(detalleCarritoRepository);
            verifyNoInteractions(carritoRepository);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
        }
    }


    @Nested
    @DisplayName("VaciarCarritoTests")
    class VaciarCarritoTests {

        @Test
        @DisplayName("Escenario 1: Vaciar carrito - Éxito")
        void vaciarCarrito_Exito() {
            // Given
            Usuario usuario = Usuario.builder()
                    .idUsuario(1L)
                    .nombre("Juan")
                    .activo(true)
                    .rol(RoleEnum.CLIENTE)
                    .build();
            Carrito carritoUsuario = Carrito.builder()
                    .idCarrito(10L)
                    .usuario(usuario)
                    .fechaCreacion(LocalDateTime.now())
                    .fechaActualizacion(LocalDateTime.now())
                    .estado(tfg.funkomania.funkomania_api.persistence.enums.EstadoCarritoEnum.ACTIVO)
                    .build();
            usuario.setCarrito(carritoUsuario);

            VistaCarritoTotalesContenidoDTOId vistaCarrito = VistaCarritoTotalesContenidoDTOId.builder()
                    .idCarrito(10L)
                    .idUsuario(1L)
                    .totalArticulosDiferentes(1)
                    .totalUnidadesFisicas(1)
                    .baseImponible(BigDecimal.TEN)
                    .totalAPagar(BigDecimal.TEN)
                    .items(new ArrayList<>())
                    .build();

            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuario);
            when(serviceUtils.obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito())).thenReturn(vistaCarrito);

            // When
            VistaCarritoTotalesContenidoDTOId resultado = carritoServiceImpl.vaciarCarrito();

            // Then
            assertNotNull(resultado);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
            verify(detalleCarritoRepository, times(1)).deleteDetalleCarritosByCarrito(carritoUsuario);
            verify(carritoRepository, times(1)).updateFechaActualizacionByIdCarrito(carritoUsuario.getIdCarrito());
            verify(serviceUtils, times(1)).obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito());
        }

        @Test
        @DisplayName("Escenario 2: Error - Carrito no encontrado")
        void vaciarCarrito_CarritoNoEncontrado() {
            // Given
            Usuario usuarioSinCarrito = Usuario.builder()
                    .idUsuario(2L)
                    .nombre("Maria")
                    .activo(true)
                    .rol(RoleEnum.CLIENTE)
                    .build();
            usuarioSinCarrito.setCarrito(null);

            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuarioSinCarrito);

            // When & Then
            CarritoNotFoundException exception = assertThrows(CarritoNotFoundException.class,
                    () -> carritoServiceImpl.vaciarCarrito());
            assertEquals("Carrito no encontrado", exception.getMessage());

            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
            verifyNoInteractions(detalleCarritoRepository);
            verifyNoInteractions(carritoRepository);
        }

        @Test
        @DisplayName("Escenario 3: Error - Fallo en persistencia al eliminar detalles")
        void vaciarCarrito_ErrorPersistencia() {
            // Given
            Usuario usuario = Usuario.builder()
                    .idUsuario(1L)
                    .nombre("Juan")
                    .activo(true)
                    .rol(RoleEnum.CLIENTE)
                    .build();
            Carrito carritoUsuario = Carrito.builder()
                    .idCarrito(10L)
                    .usuario(usuario)
                    .fechaCreacion(LocalDateTime.now())
                    .fechaActualizacion(LocalDateTime.now())
                    .estado(tfg.funkomania.funkomania_api.persistence.enums.EstadoCarritoEnum.ACTIVO)
                    .build();
            usuario.setCarrito(carritoUsuario);

            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuario);
            doThrow(new RuntimeException("Error delete")).when(detalleCarritoRepository).deleteDetalleCarritosByCarrito(carritoUsuario);

            // When & Then
            assertThrows(RuntimeException.class, () -> carritoServiceImpl.vaciarCarrito());

            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
            verify(detalleCarritoRepository, times(1)).deleteDetalleCarritosByCarrito(carritoUsuario);
            verify(carritoRepository, never()).updateFechaActualizacionByIdCarrito(any());
        }

        @Test
        @DisplayName("Escenario 4: Error - Fallo de autenticación")
        void vaciarCarrito_ErrorAutenticacion() {
            // Given
            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(null);

            // When & Then
            assertThrows(NullPointerException.class, () -> carritoServiceImpl.vaciarCarrito());

            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
            verifyNoInteractions(detalleCarritoRepository);
            verifyNoInteractions(carritoRepository);
        }
    }
}