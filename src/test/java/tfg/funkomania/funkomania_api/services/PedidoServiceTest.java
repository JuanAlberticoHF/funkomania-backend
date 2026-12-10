package tfg.funkomania.funkomania_api.services;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import tfg.funkomania.funkomania_api.dtos.pedido_dtos.*;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.*;
import tfg.funkomania.funkomania_api.persistence.entities.*;
import tfg.funkomania.funkomania_api.persistence.enums.*;
import tfg.funkomania.funkomania_api.persistence.repositories.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.mockito.junit.jupiter.MockitoExtension;
import tfg.funkomania.funkomania_api.utils.ServiceUtils;

/**
 * <p>Clase de prueba unitaria para el servicio {@link PedidoServiceImpl}.</p>
 *
 * @author JuanAlbeticoHF
 * @version 1.0.0
 * @since 1.1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Unit tests for the PedidoServiceImpl class")
class PedidoServiceTest {

    @Mock
    private IVistaHistorialPedidosUsuarioRepository vistaHistorialPedidosUsuarioRepository;

    @Mock
    private IPedidoRepository pedidoRepository;

    @Mock
    private NotificacionServiceImpl notificacionServiceImpl;

    @Mock
    private IVistaDetallePedidoRepository vistaDetallePedidoRepository;

    @Mock
    private IVistaPedidoTotalesRepository vistaPedidoTotalesRepository;

    @InjectMocks
    private PedidoServiceImpl pedidoServiceImpl;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @Mock
    private ServiceUtils serviceUtils;

    @Mock
    private EntityManager entityManager;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.setContext(securityContext);
        lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // --- Tests para obtenerPedidosUsuario ---

    @Nested
    @DisplayName("ObtenerPedidosUsuarioTests")
    class ObtenerPedidosUsuarioTests {

        final Usuario usuarioTest = Usuario.builder()
                .idUsuario(1L)
                .email("user@example.com")
                .nombre("Test User")
                .password("hashedPassword")
                .apellido1(null)
                .apellido2(null)
                .telefono(null)
                .fechaRegistro(LocalDateTime.now())
                .ultimoLogin(null)
                .rol(RoleEnum.CLIENTE)
                .activo(true)
                .build();

        @Test
        @DisplayName("Escenario 1a: Caso de éxito - Usuario con pedidos")
        void deberiaDevolverListaDePedidos_ConsolaExitosa() {
            // Given
            BigDecimal totalPedido1 = java.math.BigDecimal.valueOf(99.99);
            var pedido1 = new VistaHistorialPedidosUsuario(
                    1L,                 // idPedido
                    "PED-123456",       // codigoPedido
                    1L,                 // idUsuario
                    LocalDateTime.now().minusDays(1), // fechaPedido
                    EstadoPedidoEnum.PENDIENTE, // estadoPedido
                    EstadoPagoEnum.PENDIENTE, // estadoPago
                    "Tarjeta de Crédito", // metodoPago
                    "Calle Ejemplo 123",  // direccionEnvio
                    totalPedido1        // totalPedido
            );

            BigDecimal totalPedido2 = java.math.BigDecimal.valueOf(49.50);
            var pedido2 = new VistaHistorialPedidosUsuario(
                    2L,                 // idPedido
                    "PED-789012",       // codigoPedido
                    1L,                 // idUsuario
                    LocalDateTime.now().minusDays(3), // fechaPedido
                    EstadoPedidoEnum.PROCESANDO, // estadoPedido
                    EstadoPagoEnum.PAGADO, // estadoPago
                    "PayPal", // metodoPago
                    "Calle Ejemplo 456",  // direccionEnvio
                    totalPedido2        // totalPedido
            );

            when(vistaHistorialPedidosUsuarioRepository.findByIdUsuario(1L))
                    .thenReturn(List.of(pedido1, pedido2));

            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuarioTest);

            // When
            List<VistaHistorialPedidosUsuarioDTOId> historial = pedidoServiceImpl.obtenerPedidosUsuario();

            // Then
            assertNotNull(historial);
            assertFalse(historial.isEmpty());
            assertEquals(2, historial.size());
            assertTrue(historial.stream().anyMatch(dto -> dto.getIdPedido().equals(1L)));
            assertTrue(historial.stream().anyMatch(dto -> dto.getIdPedido().equals(2L)));
            verify(vistaHistorialPedidosUsuarioRepository, times(1)).findByIdUsuario(1L);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
        }

        @Test
        @DisplayName("Escenario 1b: Caso de éxito - Usuario sin pedidos")
        void deberiaDevolverListaVacia_SinPedidos() {
            // Given
            when(vistaHistorialPedidosUsuarioRepository.findByIdUsuario(1L))
                    .thenReturn(List.of());

            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuarioTest);

            // When
            List<VistaHistorialPedidosUsuarioDTOId> historial = pedidoServiceImpl.obtenerPedidosUsuario();

            // Then
            assertNotNull(historial);
            assertTrue(historial.isEmpty());
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
            verify(vistaHistorialPedidosUsuarioRepository, times(1)).findByIdUsuario(1L);
        }

        @Test
        @DisplayName("Escenario 2: Caso fallido - Error de autenticación")
        void deberiaLanzarNullEmailAuthentication_CuandoFallaAutenticacion() {
            // Given
            when(serviceUtils.obtenerUsuarioAutenticado()).thenThrow(new NullEmailAutenticationException(
                    "El email obtenido es nulo por problemas de autenticación, no se puede obtener las direcciones"));

            // When & Then
            NullEmailAutenticationException exception = assertThrows(NullEmailAutenticationException.class, () -> pedidoServiceImpl.obtenerPedidosUsuario());

            assertEquals("El email obtenido es nulo por problemas de autenticación, no se puede obtener las direcciones", exception.getMessage());
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
            verifyNoInteractions(vistaHistorialPedidosUsuarioRepository);
        }
    }

    // --- Tests para obtenerPedidoUsuarioPorId ---

    @Nested
    @DisplayName("ObtenerPedidoUsuarioPorIdTests")
    class ObtenerPedidoUsuarioPorIdTests {

        /** Clases y datos de prueba */
        private final Direccion direccionTest = new Direccion();
        private final MetodoPago metodoPagoTest = new MetodoPago();
        
        private final Long idPedido = 100L;
        private final Long idUsuario = 1L;
        private final String email = "user@example.com";
        private final BigDecimal baseImponible = java.math.BigDecimal.valueOf(150.00);
        private final BigDecimal totalConIVA = java.math.BigDecimal.valueOf(165.00);
        private final Integer cantidadArticulosDiferentes = 2;
        private final Integer totalUnidadesFisicas = 3;

        @Test
        @DisplayName("Escenario 1: Caso de éxito - Pedido encontrado y con autenticación válida")
        void deberiaDevolverPedido_Completo() {
            // Given
            Usuario usuario = Usuario.builder()
                    .idUsuario(idUsuario)
                    .email(email)
                    .nombre("Test User")
                    .password("hashedPassword")
                    .apellido1(null)
                    .apellido2(null)
                    .telefono(null)
                    .fechaRegistro(LocalDateTime.now())
                    .ultimoLogin(null)
                    .rol(RoleEnum.CLIENTE)
                    .activo(true)
                    .build();

            VistaPedidoTotales vistaPedido = VistaPedidoTotales.builder()
                    .idPedido(idPedido)
                    .idUsuario(idUsuario)
                    .cantidadArticulosDiferentes(cantidadArticulosDiferentes)
                    .totalUnidadesFisicas(totalUnidadesFisicas)
                    .baseImponible(baseImponible)
                    .totalConIVA(totalConIVA)
                    .build();

            VistaDetallePedido vistaDetalle1 = VistaDetallePedido.builder()
                    .idPedido(idPedido)
                    .codigoPedido("PED-" + System.currentTimeMillis())
                    .idProducto(1L)
                    .nombreProducto("Producto 1")
                    .cantidad(2)
                    .precioUnitario(java.math.BigDecimal.valueOf(25.00))
                    .subtotalLinea(java.math.BigDecimal.valueOf(50.00))
                    .ivaPorcentaje(java.math.BigDecimal.valueOf(21.00))
                    .build();

            VistaDetallePedido vistaDetalle2 = VistaDetallePedido.builder()
                    .idPedido(idPedido)
                    .codigoPedido("PED-" + (System.currentTimeMillis() + 1))
                    .idProducto(2L)
                    .nombreProducto("Producto 2")
                    .cantidad(1)
                    .precioUnitario(java.math.BigDecimal.valueOf(100.00))
                    .subtotalLinea(java.math.BigDecimal.valueOf(100.00))
                    .ivaPorcentaje(java.math.BigDecimal.valueOf(21.00))
                    .build();

            // En la implementación real, pedidoRepository.findById(idPedido) se ejecuta ANTES de obtenerUsuarioAutenticado()
            lenient().when(pedidoRepository.findById(idPedido))
                    .thenReturn(Optional.of(
                            Pedido.builder()
                                    .idPedido(idPedido)
                                    .codigoPedido("PED-" + System.currentTimeMillis())
                                    .usuario(usuario)
                                    .detallesPedido(new java.util.HashSet<>())
                                    .fechaPedido(LocalDateTime.now())
                                    .estadoPedido(EstadoPedidoEnum.PENDIENTE)
                                    .estadoPago(EstadoPagoEnum.PENDIENTE)
                                    .direccion(direccionTest)
                                    .metodoPago(metodoPagoTest)
                                    .comentarios("")
                                    .ultimaModificacion(LocalDateTime.now())
                                    .build()
                    ));

            lenient().when(vistaPedidoTotalesRepository.findByIdPedidoAndIdUsuario(idPedido, idUsuario))
                    .thenReturn(vistaPedido);

            lenient().when(vistaDetallePedidoRepository.findByIdPedido(idPedido))
                    .thenReturn(List.of(vistaDetalle1, vistaDetalle2));

            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuario);

            // When
            PedidoCompletoDTOId resultado = pedidoServiceImpl.obtenerPedidoUsuarioPorId(idPedido);

            // Then
            assertNotNull(resultado);
            assertEquals(idPedido, resultado.getIdPedido());
            assertEquals(idUsuario, resultado.getIdUsuario());
            assertEquals(cantidadArticulosDiferentes, resultado.getCantidadArticulosDiferentes());
            assertEquals(totalUnidadesFisicas, resultado.getTotalUnidadesFisicas());
            assertEquals(baseImponible, resultado.getBaseImponible());
            assertEquals(totalConIVA, resultado.getTotalConIVA());
            assertNotNull(resultado.getLineas());
            assertEquals(2, resultado.getLineas().size());
            verify(pedidoRepository, times(1)).findById(idPedido);
            verify(vistaPedidoTotalesRepository, times(1)).findByIdPedidoAndIdUsuario(idPedido, idUsuario);
            verify(vistaDetallePedidoRepository, times(1)).findByIdPedido(idPedido);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
        }

        @Test
        @DisplayName("Escenario 2: El pedido no existe")
        void deberiaLanzarPedidoNotFoundException_PedidoNoExiste() {
            // Given
            when(pedidoRepository.findById(idPedido)).thenReturn(Optional.empty());

            // When & Then
            PedidoNotFoundException exception = assertThrows(
                    PedidoNotFoundException.class,
                    () -> pedidoServiceImpl.obtenerPedidoUsuarioPorId(idPedido)
            );
            assertEquals("El pedido no existe", exception.getMessage());
            verify(pedidoRepository, times(1)).findById(idPedido);
            verifyNoInteractions(serviceUtils);
            verifyNoInteractions(vistaPedidoTotalesRepository);
            verifyNoInteractions(vistaDetallePedidoRepository);
        }

        @Test
        @DisplayName("Escenario 3: ID del pedido nulo")
        void deberiaLanzarPedidoNotFoundException_IdNulo() {
            // Given
            when(pedidoRepository.findById(null)).thenReturn(Optional.empty());

            // When & Then
            PedidoNotFoundException exception = assertThrows(PedidoNotFoundException.class,
                    () -> pedidoServiceImpl.obtenerPedidoUsuarioPorId(null)
            );

            assertEquals("El pedido no existe", exception.getMessage());
            verify(pedidoRepository, times(1)).findById(null);
            verifyNoInteractions(serviceUtils);
            verifyNoInteractions(vistaPedidoTotalesRepository);
            verifyNoInteractions(vistaDetallePedidoRepository);
        }

        @Test
        @DisplayName("Escenario 4: Error de autenticación")
        void deberiaLanzarNullEmailAuthenticationException_AutenticacionNombreNulo() {
            // Given
            when(pedidoRepository.findById(idPedido)).thenReturn(Optional.of(
                    Pedido.builder()
                            .idPedido(idPedido)
                            .build()
            ));

            // Simular error de autenticación cuando se llama a obtenerUsuarioAutenticado()
            when(serviceUtils.obtenerUsuarioAutenticado()).thenThrow(new NullEmailAutenticationException(
                    "El email obtenido es nulo por problemas de autenticación, no se puede obtener las direcciones"));

            // When & Then
            NullEmailAutenticationException exception = assertThrows(
                    NullEmailAutenticationException.class,
                    () -> pedidoServiceImpl.obtenerPedidoUsuarioPorId(idPedido)
            );
            assertEquals("El email obtenido es nulo por problemas de autenticación, no se puede obtener las direcciones", exception.getMessage());
            verify(pedidoRepository, times(1)).findById(idPedido);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
            verifyNoInteractions(vistaPedidoTotalesRepository);
            verifyNoInteractions(vistaDetallePedidoRepository);
        }
    }

    // --- Tests para cancelarPedido ---

    @Nested
    @DisplayName("CancelarPedidoTests")
    class CancelarPedidoTests {

        @Test
        @DisplayName("Escenario 1: Caso de éxito")
        void deberiaCancelarPedido_ConsolaExitosa() {
            // Given
            Long idPedido = 100L;
            Long idUsuario = 1L;
            Usuario usuario = Usuario.builder()
                    .idUsuario(idUsuario)
                    .email("user@example.com")
                    .nombre("Test User")
                    .password("hashedPassword")
                    .rol(RoleEnum.CLIENTE)
                    .activo(true)
                    .fechaRegistro(LocalDateTime.now())
                    .build();

            Pedido pedido = Pedido.builder()
                    .idPedido(idPedido)
                    .usuario(usuario)
                    .codigoPedido("PED-100")
                    .fechaPedido(LocalDateTime.now())
                    .estadoPedido(EstadoPedidoEnum.PENDIENTE)
                    .estadoPago(EstadoPagoEnum.PENDIENTE)
                    .direccion(new Direccion())
                    .metodoPago(new MetodoPago())
                    .comentarios("")
                    .ultimaModificacion(LocalDateTime.now())
                    .build();

            when(pedidoRepository.findById(idPedido)).thenReturn(Optional.of(pedido));
            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuario);

            // When
            pedidoServiceImpl.cancelarPedido(idPedido);

            // Then
            verify(pedidoRepository, times(1)).findById(idPedido);
            verify(pedidoRepository, times(1)).cancelarPedido(idPedido);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
        }

        @Test
        @DisplayName("Escenario 2: El pedido no existe")
        void deberiaLanzarPedidoNotFoundException_PedidoNoExiste() {
            // Given
            Long idPedido = 100L;
            when(pedidoRepository.findById(idPedido)).thenReturn(Optional.empty());

            // When & Then
            PedidoNotFoundException exception = assertThrows(PedidoNotFoundException.class, 
                    () -> pedidoServiceImpl.cancelarPedido(idPedido));
            assertEquals("El pedido no existe", exception.getMessage());
            verify(pedidoRepository, times(1)).findById(idPedido);
            verify(pedidoRepository, never()).cancelarPedido(idPedido);
            verifyNoInteractions(serviceUtils);
        }

        @Test
        @DisplayName("Escenario 3: El pedido no pertenece al usuario")
        void deberiaLanzarCancelacionPedidoException_NoPerteneceAlUsuario() {
            // Given
            Long idPedido = 100L;
            Long idUsuario = 1L;
            Usuario usuario = Usuario.builder()
                    .idUsuario(idUsuario)
                    .email("user@example.com")
                    .nombre("Test User")
                    .password("hashedPassword")
                    .rol(RoleEnum.CLIENTE)
                    .activo(true)
                    .fechaRegistro(LocalDateTime.now())
                    .build();

            // Pedido belongs to user 2L
            Usuario usuarioPedido = Usuario.builder()
                    .idUsuario(2L)
                    .build();

            Pedido pedido = Pedido.builder()
                    .idPedido(idPedido)
                    .usuario(usuarioPedido)
                    .codigoPedido("PED-100")
                    .fechaPedido(LocalDateTime.now())
                    .estadoPedido(EstadoPedidoEnum.PENDIENTE)
                    .estadoPago(EstadoPagoEnum.PENDIENTE)
                    .direccion(new Direccion())
                    .metodoPago(new MetodoPago())
                    .comentarios("")
                    .ultimaModificacion(LocalDateTime.now())
                    .build();

            when(pedidoRepository.findById(idPedido)).thenReturn(Optional.of(pedido));
            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuario);

            // When & Then
            CancelacionPedidoException exception = assertThrows(CancelacionPedidoException.class, 
                    () -> pedidoServiceImpl.cancelarPedido(idPedido));
            assertEquals("El pedido no pertenece al usuario autenticado", exception.getMessage());
            verify(pedidoRepository, times(1)).findById(idPedido);
            verify(pedidoRepository, never()).cancelarPedido(idPedido);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
        }

        @Test
        @DisplayName("Escenario 4: Error de autenticación")
        void deberiaLanzarNullPointerException_ErrorAutenticacion() {
            // Given
            Long idPedido = 100L;
            Usuario usuario = Usuario.builder()
                    .idUsuario(1L)
                    .build();

            Pedido pedido = Pedido.builder()
                    .idPedido(idPedido)
                    .usuario(usuario)
                    .codigoPedido("PED-100")
                    .fechaPedido(LocalDateTime.now())
                    .estadoPedido(EstadoPedidoEnum.PENDIENTE)
                    .estadoPago(EstadoPagoEnum.PENDIENTE)
                    .direccion(new Direccion())
                    .metodoPago(new MetodoPago())
                    .comentarios("")
                    .ultimaModificacion(LocalDateTime.now())
                    .build();

            when(pedidoRepository.findById(idPedido)).thenReturn(Optional.of(pedido));
            when(serviceUtils.obtenerUsuarioAutenticado()).thenThrow(new NullPointerException());

            // When & Then
            assertThrows(NullPointerException.class, () -> pedidoServiceImpl.cancelarPedido(idPedido));
            verify(pedidoRepository, times(1)).findById(idPedido);
            verify(pedidoRepository, never()).cancelarPedido(idPedido);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
        }

        @Test
        @DisplayName("Escenario 5: Error de persistencia al cancelar")
        void deberiaLanzarRuntimeException_ErrorPersistencia() {
            // Given
            Long idPedido = 100L;
            Usuario usuario = Usuario.builder()
                    .idUsuario(1L)
                    .build();

            Pedido pedido = Pedido.builder()
                    .idPedido(idPedido)
                    .usuario(usuario)
                    .codigoPedido("PED-100")
                    .fechaPedido(LocalDateTime.now())
                    .estadoPedido(EstadoPedidoEnum.PENDIENTE)
                    .estadoPago(EstadoPagoEnum.PENDIENTE)
                    .direccion(new Direccion())
                    .metodoPago(new MetodoPago())
                    .comentarios("")
                    .ultimaModificacion(LocalDateTime.now())
                    .build();

            when(pedidoRepository.findById(idPedido)).thenReturn(Optional.of(pedido));
            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuario);
            doThrow(new RuntimeException()).when(pedidoRepository).cancelarPedido(idPedido);

            // When & Then
            assertThrows(RuntimeException.class, () -> pedidoServiceImpl.cancelarPedido(idPedido));
            verify(pedidoRepository, times(1)).findById(idPedido);
            verify(pedidoRepository, times(1)).cancelarPedido(idPedido);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
        }

        @Test
        @DisplayName("Escenario 6: ID del pedido nulo")
        void deberiaLanzarPedidoNotFoundException_IdNulo() {
            // Given
            when(pedidoRepository.findById(null)).thenReturn(Optional.empty());

            // When & Then
            PedidoNotFoundException exception = assertThrows(PedidoNotFoundException.class, 
                    () -> pedidoServiceImpl.cancelarPedido(null));
            assertEquals("El pedido no existe", exception.getMessage());
            verify(pedidoRepository, times(1)).findById(null);
            verifyNoInteractions(serviceUtils);
        }
    }

    // --- Tests para crearPedidoDesdeCarrito ---

    @Nested
    @DisplayName("CrearPedidoDesdeCarritoTests")
    class CrearPedidoDesdeCarritoTests {
        private final Long idUsuario = 1L;
        private final Long idDireccion = 10L;
        private final Long idMetodoPago = 20L;
        private final String comentarios = "Comentarios de prueba";

        private final Usuario usuarioTest = Usuario.builder()
                .idUsuario(idUsuario)
                .email("user@example.com")
                .nombre("Test User")
                .password("hashedPassword")
                .rol(RoleEnum.CLIENTE)
                .activo(true)
                .fechaRegistro(LocalDateTime.now())
                .build();

        private final Carrito carritoTest = Carrito.builder()
                .usuario(usuarioTest)
                .fechaCreacion(LocalDateTime.now())
                .fechaActualizacion(LocalDateTime.now())
                .estado(EstadoCarritoEnum.ACTIVO)
                .build();

        private final DetalleCarrito detalleCarritoTest = DetalleCarrito.builder()
                .carrito(carritoTest)
                .producto(Producto.builder().id(1L).build())
                .cantidad(1)
                .build();

        @Test
        @DisplayName("Escenario 1: Caso de éxito")
        void deberiaCrearPedido_ConsolaExitosa() {
            // Given
            CrearPedidoRequestDTO datosCrearPedido = new CrearPedidoRequestDTO(idDireccion, idMetodoPago, comentarios);
            
            carritoTest.setDetalleCarrito(new java.util.HashSet<>(List.of(detalleCarritoTest)));
            usuarioTest.setCarrito(carritoTest);

            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuarioTest);
            when(pedidoRepository.obtenerElUltimoPedidoDelUsuario(idUsuario)).thenReturn(Pedido.builder()
                    .idPedido(500L)
                    .codigoPedido("COD-123")
                    .usuario(usuarioTest)
                    .fechaPedido(LocalDateTime.now())
                    .estadoPedido(EstadoPedidoEnum.PENDIENTE)
                    .estadoPago(EstadoPagoEnum.PENDIENTE)
                    .direccion(new Direccion())
                    .metodoPago(new MetodoPago())
                    .ultimaModificacion(LocalDateTime.now())
                    .build());

            // When
            CrearPedidoResponseDTO resultado = pedidoServiceImpl.crearPedidoDesdeCarrito(datosCrearPedido);

            // Then
            assertNotNull(resultado);
            assertEquals(500L, resultado.idPedido());
            assertEquals("COD-123", resultado.codigoPedido());
            assertEquals("Pedido creado exitosamente.", resultado.mensaje());
            verify(pedidoRepository, times(1)).crearPedidoDesdeCarrito(idUsuario, idDireccion, idMetodoPago, comentarios);
            verify(pedidoRepository, times(1)).obtenerElUltimoPedidoDelUsuario(idUsuario);
            verify(notificacionServiceImpl, times(1)).generarNotificacion(idUsuario, TipoNotificacionEnum.COMPRA);
        }

        @Test
        @DisplayName("Escenario 2: Carrito vacío")
        void deberiaLanzarCarritoVacioException_CarritoVacio() {
            // Given
            CrearPedidoRequestDTO datosCrearPedido = new CrearPedidoRequestDTO(idDireccion, idMetodoPago, comentarios);
            
            carritoTest.setDetalleCarrito(new java.util.HashSet<>());
            usuarioTest.setCarrito(carritoTest);

            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuarioTest);

            // When & Then
            CarritoVacioException exception = assertThrows(CarritoVacioException.class, 
                    () -> pedidoServiceImpl.crearPedidoDesdeCarrito(datosCrearPedido));
            assertEquals("El carrito de compras está vacío. No se puede crear un pedido.", exception.getMessage());
            verifyNoInteractions(pedidoRepository);
            verifyNoInteractions(notificacionServiceImpl);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
        }

        @Test
        @DisplayName("Escenario 3: Parámetros nulos (datosCrearPedido nulo)")
        void deberiaLanzarNullPointerException_DatosNulos() {
            // Given
            carritoTest.setDetalleCarrito(new java.util.HashSet<>(List.of(detalleCarritoTest)));
            usuarioTest.setCarrito(carritoTest);

            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuarioTest);

            // When & Then
            assertThrows(NullPointerException.class, () -> pedidoServiceImpl.crearPedidoDesdeCarrito(null));
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
            verifyNoInteractions(pedidoRepository);
            verifyNoInteractions(notificacionServiceImpl);
        }

        @Test
        @DisplayName("Escenario 4: Pedido no creado (repositorio retorna null)")
        void deberiaLanzarPedidoNotFoundException_PedidoNoCreado() {
            // Given
            CrearPedidoRequestDTO datosCrearPedido = new CrearPedidoRequestDTO(idDireccion, idMetodoPago, comentarios);
            
            carritoTest.setDetalleCarrito(new java.util.HashSet<>(List.of(detalleCarritoTest)));
            usuarioTest.setCarrito(carritoTest);

            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuarioTest);
            when(pedidoRepository.obtenerElUltimoPedidoDelUsuario(idUsuario)).thenReturn(null);

            // When & Then
            PedidoNotFoundException exception = assertThrows(PedidoNotFoundException.class, 
                    () -> pedidoServiceImpl.crearPedidoDesdeCarrito(datosCrearPedido));
            assertEquals("No se pudo crear el pedido. Por favor, inténtalo de nuevo.", exception.getMessage());
            verify(pedidoRepository, times(1)).crearPedidoDesdeCarrito(idUsuario, idDireccion, idMetodoPago, comentarios);
            verify(pedidoRepository, times(1)).obtenerElUltimoPedidoDelUsuario(idUsuario);
            verifyNoInteractions(notificacionServiceImpl);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
        }

        @Test
        @DisplayName("Escenario 5: Error de persistencia al crear pedido")
        void deberiaLanzarRuntimeException_ErrorPersistencia() {
            // Given
            CrearPedidoRequestDTO datosCrearPedido = new CrearPedidoRequestDTO(idDireccion, idMetodoPago, comentarios);
            
            carritoTest.setDetalleCarrito(new java.util.HashSet<>(List.of(detalleCarritoTest)));
            usuarioTest.setCarrito(carritoTest);

            when(serviceUtils.obtenerUsuarioAutenticado()).thenReturn(usuarioTest);
            doThrow(new RuntimeException()).when(pedidoRepository).crearPedidoDesdeCarrito(idUsuario, idDireccion, idMetodoPago, comentarios);

            // When & Then
            assertThrows(RuntimeException.class, () -> pedidoServiceImpl.crearPedidoDesdeCarrito(datosCrearPedido));
            verify(pedidoRepository, times(1)).crearPedidoDesdeCarrito(idUsuario, idDireccion, idMetodoPago, comentarios);
            verifyNoInteractions(notificacionServiceImpl);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
        }

        @Test
        @DisplayName("Escenario 6: Error de autenticación")
        void deberiaLanzarNullEmailAutenticationException_ErrorAutenticacion() {
            // Given
            CrearPedidoRequestDTO datosCrearPedido = new CrearPedidoRequestDTO(idDireccion, idMetodoPago, comentarios);
            
            when(serviceUtils.obtenerUsuarioAutenticado()).thenThrow(new NullEmailAutenticationException(
                    "El email obtenido es nulo por problemas de autenticación, no se puede obtener las direcciones"));

            // When & Then
            NullEmailAutenticationException exception = assertThrows(NullEmailAutenticationException.class, 
                    () -> pedidoServiceImpl.crearPedidoDesdeCarrito(datosCrearPedido));
            assertEquals("El email obtenido es nulo por problemas de autenticación, no se puede obtener las direcciones", exception.getMessage());
            verifyNoInteractions(pedidoRepository);
            verifyNoInteractions(notificacionServiceImpl);
            verify(serviceUtils, times(1)).obtenerUsuarioAutenticado();
        }
    }
}