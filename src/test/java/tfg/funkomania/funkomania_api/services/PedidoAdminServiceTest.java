package tfg.funkomania.funkomania_api.services;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import tfg.funkomania.funkomania_api.dtos.pedido_dtos.*;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.*;
import tfg.funkomania.funkomania_api.persistence.entities.*;
import tfg.funkomania.funkomania_api.persistence.enums.EstadoPagoEnum;
import tfg.funkomania.funkomania_api.persistence.repositories.*;
import tfg.funkomania.funkomania_api.utils.ServiceUtils;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.domain.Specification;
import tfg.funkomania.funkomania_api.persistence.enums.TipoNotificacionEnum;
import tfg.funkomania.funkomania_api.persistence.enums.EstadoPedidoEnum;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith(MockitoExtension.class)
class PedidoAdminServiceTest {

    @Mock
    private IVistaHistorialPedidosUsuarioRepository vistaHistorialPedidosUsuarioRepository;

    @Mock
    private IUsuarioRepository usuarioRepository;

    @Mock
    private IPedidoRepository pedidoRepository;

    @Mock
    private EntityManager entityManager;

    @Mock
    private NotificacionServiceImpl notificacionServiceImpl;

    @Mock
    private IVistaDetallePedidoRepository vistaDetallePedidoRepository;

    @Mock
    private IVistaPedidoTotalesRepository vistaPedidoTotalesRepository;

    @Mock
    private IDetallePedidoRepository detallePedidoRepository;

    @Mock
    private IVistaPedidosAdminRepository vistaPedidosAdminRepository;

    @Mock
    private IDireccionRepository direccionRepository;

    @Mock
    private IMetodoPagoRepository metodoPagoRepository;

    @Mock
    private IProductoRepository productoRepository;

    @Mock
    private ServiceUtils serviceUtils;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private PedidoServiceImpl pedidoAdminService;

    @Nested
    class GetAllPedidosAdminTests {

        @Test
        @DisplayName("Escenario 1: Obtener todos los pedidos - Sin filtros")
        void getAllPedidosAdmin_SinFiltros() {
            // Given
            VistaPedidosAdmin vista = VistaPedidosAdmin.builder()
                    .idPedido(1L)
                    .codigoPedido("PED-1")
                    .emailUsuario("user@example.com")
                    .nombreUsuario("User")
                    .fechaPedido(LocalDateTime.now())
                    .estadoPedido(EstadoPedidoEnum.PENDIENTE)
                    .estadoPago(EstadoPagoEnum.PENDIENTE)
                    .metodoPago("Tarjeta")
                    .build();

            Mockito.when(vistaPedidosAdminRepository.findAll(any(Specification.class)))
                    .thenReturn(List.of(vista));

            // When
            List<VistaPedidosAdminDTOId> resultado = pedidoAdminService.getAllPedidosAdmin(null, null, null, null, null, null, null);

            // Then
            Assertions.assertNotNull(resultado);
            Assertions.assertFalse(resultado.isEmpty());
            Mockito.verify(vistaPedidosAdminRepository, Mockito.times(1)).findAll(any(Specification.class));
        }

        @Test
        @DisplayName("Escenario 2: Obtener todos los pedidos - Con filtros específicos")
        void getAllPedidosAdmin_ConFiltrosEspecificos() {
            // Given
            VistaPedidosAdmin vista = VistaPedidosAdmin.builder()
                    .idPedido(1L)
                    .codigoPedido("PED-123")
                    .emailUsuario("user@example.com")
                    .nombreUsuario("User")
                    .fechaPedido(LocalDateTime.now())
                    .estadoPedido(EstadoPedidoEnum.PENDIENTE)
                    .estadoPago(EstadoPagoEnum.PENDIENTE)
                    .metodoPago("Tarjeta")
                    .build();

            Mockito.when(vistaPedidosAdminRepository.findAll(any(Specification.class)))
                    .thenReturn(List.of(vista));

            // When
            List<VistaPedidosAdminDTOId> resultado = pedidoAdminService.getAllPedidosAdmin(1L, "PED-123", null, null, null, null, null);

            // Then
            Assertions.assertNotNull(resultado);
            Mockito.verify(vistaPedidosAdminRepository, Mockito.times(1)).findAll(any(Specification.class));
        }

        @Test
        @DisplayName("Escenario 3: Obtener todos los pedidos - Parámetro idPedido nulo")
        void getAllPedidosAdmin_IdPedidoNulo() {
            // Given
            VistaPedidosAdmin vista = VistaPedidosAdmin.builder()
                    .idPedido(1L)
                    .codigoPedido("PED-123")
                    .emailUsuario("user@example.com")
                    .nombreUsuario("User")
                    .fechaPedido(LocalDateTime.now())
                    .estadoPedido(EstadoPedidoEnum.PENDIENTE)
                    .estadoPago(EstadoPagoEnum.PENDIENTE)
                    .metodoPago("Tarjeta")
                    .build();

            Mockito.when(vistaPedidosAdminRepository.findAll(any(Specification.class)))
                    .thenReturn(List.of(vista));

            // When
            List<VistaPedidosAdminDTOId> resultado = pedidoAdminService.getAllPedidosAdmin(null, "PED-123", null, null, null, null, null);

            // Then
            Assertions.assertNotNull(resultado);
            Mockito.verify(vistaPedidosAdminRepository, Mockito.times(1)).findAll(any(Specification.class));
        }

        @Test
        @DisplayName("Escenario 4: Obtener todos los pedidos - Parámetro codigoPedido nulo")
        void getAllPedidosAdmin_CodigoPedidoNulo() {
            // Given
            VistaPedidosAdmin vista = VistaPedidosAdmin.builder()
                    .idPedido(1L)
                    .codigoPedido("PED-123")
                    .emailUsuario("user@example.com")
                    .nombreUsuario("User")
                    .fechaPedido(LocalDateTime.now())
                    .estadoPedido(EstadoPedidoEnum.PENDIENTE)
                    .estadoPago(EstadoPagoEnum.PENDIENTE)
                    .metodoPago("Tarjeta")
                    .build();

            Mockito.when(vistaPedidosAdminRepository.findAll(any(Specification.class)))
                    .thenReturn(List.of(vista));

            // When
            List<VistaPedidosAdminDTOId> resultado = pedidoAdminService.getAllPedidosAdmin(1L, null, null, null, null, null, null);

            // Then
            Assertions.assertNotNull(resultado);
            Mockito.verify(vistaPedidosAdminRepository, Mockito.times(1)).findAll(any(Specification.class));
        }

        @Test
        @DisplayName("Escenario 5: Obtener todos los pedidos - Parámetro usuario nulo")
        void getAllPedidosAdmin_UsuarioNulo() {
            // Given
            VistaPedidosAdmin vista = VistaPedidosAdmin.builder()
                    .idPedido(1L)
                    .codigoPedido("PED-123")
                    .emailUsuario("user@example.com")
                    .nombreUsuario("User")
                    .fechaPedido(LocalDateTime.now())
                    .estadoPedido(EstadoPedidoEnum.PENDIENTE)
                    .estadoPago(EstadoPagoEnum.PENDIENTE)
                    .metodoPago("Tarjeta")
                    .build();

            Mockito.when(vistaPedidosAdminRepository.findAll(any(Specification.class)))
                    .thenReturn(List.of(vista));

            // When
            List<VistaPedidosAdminDTOId> resultado = pedidoAdminService.getAllPedidosAdmin(1L, "PED-123", null, null, null, null, null);

            // Then
            Assertions.assertNotNull(resultado);
            Mockito.verify(vistaPedidosAdminRepository, Mockito.times(1)).findAll(any(Specification.class));
        }

        @Test
        @DisplayName("Escenario 6: Obtener todos los pedidos - Parámetro fechaPedido nulo")
        void getAllPedidosAdmin_FechaPedidoNulo() {
            // Given
            VistaPedidosAdmin vista = VistaPedidosAdmin.builder()
                    .idPedido(1L)
                    .codigoPedido("PED-123")
                    .emailUsuario("user@example.com")
                    .nombreUsuario("User")
                    .fechaPedido(LocalDateTime.now())
                    .estadoPedido(EstadoPedidoEnum.PENDIENTE)
                    .estadoPago(EstadoPagoEnum.PENDIENTE)
                    .metodoPago("Tarjeta")
                    .build();

            Mockito.when(vistaPedidosAdminRepository.findAll(any(Specification.class)))
                    .thenReturn(List.of(vista));

            // When
            List<VistaPedidosAdminDTOId> resultado = pedidoAdminService.getAllPedidosAdmin(1L, "PED-123", null, null, null, null, null);

            // Then
            Assertions.assertNotNull(resultado);
            Mockito.verify(vistaPedidosAdminRepository, Mockito.times(1)).findAll(any(Specification.class));
        }

        @Test
        @DisplayName("Escenario 7: Obtener todos los pedidos - Parámetro estadoPedido nulo")
        void getAllPedidosAdmin_EstadoPedidoNulo() {
            // Given
            VistaPedidosAdmin vista = VistaPedidosAdmin.builder()
                    .idPedido(1L)
                    .codigoPedido("PED-123")
                    .emailUsuario("user@example.com")
                    .nombreUsuario("User")
                    .fechaPedido(LocalDateTime.now())
                    .estadoPedido(EstadoPedidoEnum.PENDIENTE)
                    .estadoPago(EstadoPagoEnum.PENDIENTE)
                    .metodoPago("Tarjeta")
                    .build();

            Mockito.when(vistaPedidosAdminRepository.findAll(any(Specification.class)))
                    .thenReturn(List.of(vista));

            // When
            List<VistaPedidosAdminDTOId> resultado = pedidoAdminService.getAllPedidosAdmin(1L, "PED-123", null, null, null, null, null);

            // Then
            Assertions.assertNotNull(resultado);
            Mockito.verify(vistaPedidosAdminRepository, Mockito.times(1)).findAll(any(Specification.class));
        }

        @Test
        @DisplayName("Escenario 8: Obtener todos los pedidos - Parámetro estadoPago nulo")
        void getAllPedidosAdmin_EstadoPagoNulo() {
            // Given
            VistaPedidosAdmin vista = VistaPedidosAdmin.builder()
                    .idPedido(1L)
                    .codigoPedido("PED-123")
                    .emailUsuario("user@example.com")
                    .nombreUsuario("User")
                    .fechaPedido(LocalDateTime.now())
                    .estadoPedido(EstadoPedidoEnum.PENDIENTE)
                    .estadoPago(EstadoPagoEnum.PENDIENTE)
                    .metodoPago("Tarjeta")
                    .build();

            Mockito.when(vistaPedidosAdminRepository.findAll(any(Specification.class)))
                    .thenReturn(List.of(vista));

            // When
            List<VistaPedidosAdminDTOId> resultado = pedidoAdminService.getAllPedidosAdmin(1L, "PED-123", null, null, null, null, null);

            // Then
            Assertions.assertNotNull(resultado);
            Mockito.verify(vistaPedidosAdminRepository, Mockito.times(1)).findAll(any(Specification.class));
        }

        @Test
        @DisplayName("Escenario 9: Obtener todos los pedidos - Parámetro metodoPago nulo")
        void getAllPedidosAdmin_MetodoPagoNulo() {
            // Given
            VistaPedidosAdmin vista = VistaPedidosAdmin.builder()
                    .idPedido(1L)
                    .codigoPedido("PED-123")
                    .emailUsuario("user@example.com")
                    .nombreUsuario("User")
                    .fechaPedido(LocalDateTime.now())
                    .estadoPedido(EstadoPedidoEnum.PENDIENTE)
                    .estadoPago(EstadoPagoEnum.PENDIENTE)
                    .metodoPago("Tarjeta")
                    .build();

            Mockito.when(vistaPedidosAdminRepository.findAll(any(Specification.class)))
                    .thenReturn(List.of(vista));

            // When
            List<VistaPedidosAdminDTOId> resultado = pedidoAdminService.getAllPedidosAdmin(1L, "PED-123", null, null, null, null, null);

            // Then
            Assertions.assertNotNull(resultado);
            Mockito.verify(vistaPedidosAdminRepository, Mockito.times(1)).findAll(any(Specification.class));
        }
    }

    @Nested
    class ObtenerPedidoEnAdminPorIdTests {

        @Test
        @DisplayName("Escenario 1: Obtener pedido exitosamente - Caso exitoso")
        void obtenerPedidoEnAdminPorId_Success() {
            // Given
            Long idPedido = 1L;
            Pedido pedido = Pedido.builder()
                    .idPedido(idPedido)
                    .codigoPedido("PED-1")
                    .build();

            VistaPedidoTotales vistaPedidoTotales = VistaPedidoTotales.builder()
                    .idPedido(idPedido)
                    .idUsuario(100L)
                    .cantidadArticulosDiferentes(1)
                    .totalUnidadesFisicas(1)
                    .baseImponible(BigDecimal.valueOf(100.00))
                    .totalConIVA(BigDecimal.valueOf(120.00))
                    .build();

            List<VistaDetallePedido> vistaDetallePedidos = List.of(
                    VistaDetallePedido.builder()
                            .idPedido(idPedido)
                            .codigoPedido("PED-1")
                            .idProducto(10L)
                            .nombreProducto("Producto 1")
                            .cantidad(1)
                            .precioUnitario(BigDecimal.valueOf(100.00))
                            .ivaPorcentaje(BigDecimal.valueOf(20.00))
                            .subtotalLinea(BigDecimal.valueOf(100.00))
                            .build()
            );

            Mockito.when(pedidoRepository.findById(idPedido)).thenReturn(Optional.of(pedido));
            Mockito.when(vistaPedidoTotalesRepository.findByIdPedido(idPedido)).thenReturn(vistaPedidoTotales);
            Mockito.when(vistaDetallePedidoRepository.findByIdPedido(idPedido)).thenReturn(vistaDetallePedidos);

            // When
            PedidoCompletoDTOId resultado = pedidoAdminService.obtenerPedidoEnAdminPorId(idPedido);

            // Then
            Assertions.assertNotNull(resultado);
            Mockito.verify(pedidoRepository, Mockito.times(1)).findById(idPedido);
            Mockito.verify(vistaPedidoTotalesRepository, Mockito.times(1)).findByIdPedido(idPedido);
            Mockito.verify(vistaDetallePedidoRepository, Mockito.times(1)).findByIdPedido(idPedido);
        }

        @Test
        @DisplayName("Escenario 2: Obtener pedido - ID nulo")
        void obtenerPedidoEnAdminPorId_NullId() {
            // Given
            Long idPedido = null;
            Mockito.when(pedidoRepository.findById(idPedido)).thenReturn(Optional.empty());

            // When & Then
            PedidoNotFoundException exception = Assertions.assertThrows(PedidoNotFoundException.class, () -> {
                pedidoAdminService.obtenerPedidoEnAdminPorId(idPedido);
            });
            Assertions.assertEquals("El pedido no existe", exception.getMessage());

            Mockito.verify(pedidoRepository, Mockito.times(1)).findById(idPedido);
            Mockito.verifyNoInteractions(vistaPedidoTotalesRepository);
            Mockito.verifyNoInteractions(vistaDetallePedidoRepository);
        }

        @Test
        @DisplayName("Escenario 3: Obtener pedido - No encontrado")
        void obtenerPedidoEnAdminPorId_NotFound() {
            // Given
            Long idPedido = 999L;
            Mockito.when(pedidoRepository.findById(idPedido)).thenReturn(Optional.empty());

            // When & Then
            PedidoNotFoundException exception = Assertions.assertThrows(PedidoNotFoundException.class, () -> {
                pedidoAdminService.obtenerPedidoEnAdminPorId(idPedido);
            });
            Assertions.assertEquals("El pedido no existe", exception.getMessage());

            Mockito.verify(pedidoRepository, Mockito.times(1)).findById(idPedido);
            Mockito.verifyNoInteractions(vistaPedidoTotalesRepository);
            Mockito.verifyNoInteractions(vistaDetallePedidoRepository);
        }
    }

    @Nested
    class CrearPedidoParaUsuarioTests {

        @Test
        @DisplayName("Escenario 1: Crear pedido exitosamente - Caso exitoso")
        void crearPedidoParaUsuario_Success() {
            // Given
            Long idUsuario = 1L;
            Long idDireccion = 2L;
            Long idMetodoPago = 3L;
            Long idProducto = 4L;

            Usuario usuario = Usuario.builder()
                    .idUsuario(idUsuario)
                    .nombre("Usuario Test")
                    .build();

            Direccion direccion = Direccion.builder()
                    .id(idDireccion)
                    .usuario(usuario)
                    .calle("Calle Test")
                    .numero("1")
                    .ciudad("Ciudad Test")
                    .municipio("Municipio Test")
                    .provincia("Provincia Test")
                    .codigoPostal("12345")
                    .activo(true)
                    .build();

            MetodoPago metodoPago = MetodoPago.builder()
                    .id(idMetodoPago)
                    .nombre("Tarjeta")
                    .activo(true)
                    .build();

            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto Test")
                    .precio(BigDecimal.valueOf(100.00))
                    .stock(10)
                    .iva(BigDecimal.valueOf(20.00))
                    .activo(true)
                    .enOferta(false)
                    .descuento(BigDecimal.ZERO)
                    .build();

            CrearPedidoAdminRequestDTO datos = new CrearPedidoAdminRequestDTO(
                    idUsuario,
                    idDireccion,
                    idMetodoPago,
                    EstadoPedidoEnum.PENDIENTE,
                    EstadoPagoEnum.PENDIENTE,
                    "Comentarios test",
                    List.of(new AdminProductoDTO(idProducto, 1, BigDecimal.valueOf(100.00), BigDecimal.valueOf(20.00)))
            );

            Mockito.when(usuarioRepository.findById(idUsuario)).thenReturn(Optional.of(usuario));
            Mockito.when(direccionRepository.findById(idDireccion)).thenReturn(Optional.of(direccion));
            Mockito.when(metodoPagoRepository.findById(idMetodoPago)).thenReturn(Optional.of(metodoPago));
            Mockito.when(productoRepository.findById(idProducto)).thenReturn(Optional.of(producto));

            // When
            pedidoAdminService.crearPedidoParaUsuario(datos);

            // Then
            Mockito.verify(usuarioRepository, Mockito.times(1)).findById(idUsuario);
            Mockito.verify(direccionRepository, Mockito.times(1)).findById(idDireccion);
            Mockito.verify(metodoPagoRepository, Mockito.times(1)).findById(idMetodoPago);
            Mockito.verify(pedidoRepository, Mockito.times(1)).save(any(Pedido.class));
            Mockito.verify(productoRepository, Mockito.times(1)).findById(idProducto);
            Mockito.verify(detallePedidoRepository, Mockito.times(1)).save(any(DetallePedido.class));
            Mockito.verify(productoRepository, Mockito.times(1)).save(any(Producto.class));
            Mockito.verify(notificacionServiceImpl, Mockito.times(1)).generarNotificacion(eq(idUsuario), eq(TipoNotificacionEnum.ESTADO_PEDIDO));
        }

        @Test
        @DisplayName("Escenario 2: Crear pedido - Usuario no encontrado")
        void crearPedidoParaUsuario_UsuarioNotFound() {
            // Given
            Long idUsuario = 999L;
            CrearPedidoAdminRequestDTO datos = new CrearPedidoAdminRequestDTO(
                    idUsuario,
                    2L,
                    3L,
                    EstadoPedidoEnum.PENDIENTE,
                    EstadoPagoEnum.PENDIENTE,
                    "Comentarios",
                    List.of()
            );

            Mockito.when(usuarioRepository.findById(idUsuario)).thenReturn(Optional.empty());

            // When & Then
            UsuarioNotFoundException exception = Assertions.assertThrows(UsuarioNotFoundException.class, () -> {
                pedidoAdminService.crearPedidoParaUsuario(datos);
            });
            Assertions.assertEquals("Usuario no encontrado", exception.getMessage());

            Mockito.verify(usuarioRepository, Mockito.times(1)).findById(idUsuario);
            Mockito.verifyNoInteractions(direccionRepository);
            Mockito.verifyNoInteractions(metodoPagoRepository);
        }

        @Test
        @DisplayName("Escenario 3: Crear pedido - Dirección no encontrada")
        void crearPedidoParaUsuario_DireccionNotFound() {
            // Given
            Long idUsuario = 1L;
            Long idDireccion = 999L;

            Usuario usuario = Usuario.builder().idUsuario(idUsuario).nombre("User").build();

            CrearPedidoAdminRequestDTO datos = new CrearPedidoAdminRequestDTO(
                    idUsuario,
                    idDireccion,
                    3L,
                    EstadoPedidoEnum.PENDIENTE,
                    EstadoPagoEnum.PENDIENTE,
                    "Comentarios",
                    List.of()
            );

            Mockito.when(usuarioRepository.findById(idUsuario)).thenReturn(Optional.of(usuario));
            Mockito.when(direccionRepository.findById(idDireccion)).thenReturn(Optional.empty());

            // When & Then
            DireccionNotFoundException exception = Assertions.assertThrows(DireccionNotFoundException.class, () -> {
                pedidoAdminService.crearPedidoParaUsuario(datos);
            });
            Assertions.assertEquals("Dirección no encontrada", exception.getMessage());

            Mockito.verify(usuarioRepository, Mockito.times(1)).findById(idUsuario);
            Mockito.verify(direccionRepository, Mockito.times(1)).findById(idDireccion);
            Mockito.verifyNoInteractions(metodoPagoRepository);
        }

        @Test
        @DisplayName("Escenario 4: Crear pedido - Método de pago no encontrado")
        void crearPedidoParaUsuario_MetodoPagoNotFound() {
            // Given
            Long idUsuario = 1L;
            Long idDireccion = 2L;
            Long idMetodoPago = 999L;

            Usuario usuario = Usuario.builder().idUsuario(idUsuario).nombre("User").build();
            Direccion direccion = Direccion.builder()
                    .id(idDireccion)
                    .usuario(usuario)
                    .calle("Calle")
                    .numero("1")
                    .ciudad("Ciudad")
                    .municipio("Municipio")
                    .provincia("Provincia")
                    .codigoPostal("12345")
                    .activo(true)
                    .build();

            CrearPedidoAdminRequestDTO datos = new CrearPedidoAdminRequestDTO(
                    idUsuario,
                    idDireccion,
                    idMetodoPago,
                    EstadoPedidoEnum.PENDIENTE,
                    EstadoPagoEnum.PENDIENTE,
                    "Comentarios",
                    List.of()
            );

            Mockito.when(usuarioRepository.findById(idUsuario)).thenReturn(Optional.of(usuario));
            Mockito.when(direccionRepository.findById(idDireccion)).thenReturn(Optional.of(direccion));
            Mockito.when(metodoPagoRepository.findById(idMetodoPago)).thenReturn(Optional.empty());

            // When & Then
            MetodoPagoNotFoundException exception = Assertions.assertThrows(MetodoPagoNotFoundException.class, () -> {
                pedidoAdminService.crearPedidoParaUsuario(datos);
            });
            Assertions.assertEquals("Método de pago no encontrado", exception.getMessage());

            Mockito.verify(usuarioRepository, Mockito.times(1)).findById(idUsuario);
            Mockito.verify(direccionRepository, Mockito.times(1)).findById(idDireccion);
            Mockito.verify(metodoPagoRepository, Mockito.times(1)).findById(idMetodoPago);
            Mockito.verifyNoInteractions(pedidoRepository);
        }

        @Test
        @DisplayName("Escenario 5: Crear pedido - Dirección no pertenece al usuario")
        void crearPedidoParaUsuario_DireccionNotOwner() {
            // Given
            Long idUsuario = 1L;
            Long idDireccion = 2L;
            Long idMetodoPago = 3L;

            Usuario usuario = Usuario.builder().idUsuario(idUsuario).nombre("User").build();
            Direccion direccion = Direccion.builder()
                    .id(idDireccion)
                    .usuario(Usuario.builder().idUsuario(2L).nombre("Otro User").build()) // ID 2
                    .calle("Calle")
                    .numero("1")
                    .ciudad("Ciudad")
                    .municipio("Municipio")
                    .provincia("Provincia")
                    .codigoPostal("12345")
                    .activo(true)
                    .build();

            CrearPedidoAdminRequestDTO datos = new CrearPedidoAdminRequestDTO(
                    idUsuario,
                    idDireccion,
                    idMetodoPago,
                    EstadoPedidoEnum.PENDIENTE,
                    EstadoPagoEnum.PENDIENTE,
                    "Comentarios",
                    List.of()
            );

            Mockito.when(usuarioRepository.findById(idUsuario)).thenReturn(Optional.of(usuario));
            Mockito.when(direccionRepository.findById(idDireccion)).thenReturn(Optional.of(direccion));
            Mockito.when(metodoPagoRepository.findById(idMetodoPago)).thenReturn(Optional.of(MetodoPago.builder().id(idMetodoPago).nombre("Tarjeta").activo(true).build()));

            // When & Then
            NotNotificationOwnerException exception = Assertions.assertThrows(NotNotificationOwnerException.class, () -> {
                pedidoAdminService.crearPedidoParaUsuario(datos);
            });
            Assertions.assertEquals("La dirección no pertenece al usuario especificado", exception.getMessage());

            Mockito.verify(usuarioRepository, Mockito.times(1)).findById(idUsuario);
            Mockito.verify(direccionRepository, Mockito.times(1)).findById(idDireccion);
            Mockito.verify(metodoPagoRepository, Mockito.times(1)).findById(idMetodoPago);
            Mockito.verifyNoInteractions(pedidoRepository);
        }

        @Test
        @DisplayName("Escenario 6: Crear pedido - Producto no encontrado")
        void crearPedidoParaUsuario_ProductoNotFound() {
            // Given
            Long idUsuario = 1L;
            Long idDireccion = 2L;
            Long idMetodoPago = 3L;
            Long idProducto = 999L;

            Usuario usuario = Usuario.builder().idUsuario(idUsuario).nombre("User").build();
            Direccion direccion = Direccion.builder()
                    .id(idDireccion)
                    .usuario(usuario)
                    .calle("Calle")
                    .numero("1")
                    .ciudad("Ciudad")
                    .municipio("Municipio")
                    .provincia("Provincia")
                    .codigoPostal("12345")
                    .activo(true)
                    .build();

            MetodoPago metodoPago = MetodoPago.builder().id(idMetodoPago).nombre("Tarjeta").activo(true).build();

            CrearPedidoAdminRequestDTO datos = new CrearPedidoAdminRequestDTO(
                    idUsuario,
                    idDireccion,
                    idMetodoPago,
                    EstadoPedidoEnum.PENDIENTE,
                    EstadoPagoEnum.PENDIENTE,
                    "Comentarios",
                    List.of(new AdminProductoDTO(idProducto, 1, BigDecimal.valueOf(100.00), BigDecimal.valueOf(20.00)))
            );

            Mockito.when(usuarioRepository.findById(idUsuario)).thenReturn(Optional.of(usuario));
            Mockito.when(direccionRepository.findById(idDireccion)).thenReturn(Optional.of(direccion));
            Mockito.when(metodoPagoRepository.findById(idMetodoPago)).thenReturn(Optional.of(metodoPago));

            Mockito.when(pedidoRepository.save(any(Pedido.class))).thenReturn(null);
            Mockito.when(productoRepository.findById(idProducto)).thenReturn(Optional.empty());

            // When & Then
            ProductoNotFoundException exception = Assertions.assertThrows(ProductoNotFoundException.class, () -> {
                pedidoAdminService.crearPedidoParaUsuario(datos);
            });
            Assertions.assertEquals("Producto no encontrado", exception.getMessage());

            Mockito.verify(usuarioRepository, Mockito.times(1)).findById(idUsuario);
            Mockito.verify(direccionRepository, Mockito.times(1)).findById(idDireccion);
            Mockito.verify(metodoPagoRepository, Mockito.times(1)).findById(idMetodoPago);
            Mockito.verify(pedidoRepository, Mockito.times(1)).save(any(Pedido.class));
            Mockito.verify(productoRepository, Mockito.times(1)).findById(idProducto);
            Mockito.verifyNoInteractions(detallePedidoRepository);
        }

        @Test
        @DisplayName("Escenario 7: Crear pedido - Stock insuficiente")
        void crearPedidoParaUsuario_InsufficientStock() {
            // Given
            Long idUsuario = 1L;
            Long idDireccion = 2L;
            Long idMetodoPago = 3L;
            Long idProducto = 4L;

            Usuario usuario = Usuario.builder().idUsuario(idUsuario).nombre("User").build();
            Direccion direccion = Direccion.builder()
                    .id(idDireccion)
                    .usuario(usuario)
                    .calle("Calle")
                    .numero("1")
                    .ciudad("Ciudad")
                    .municipio("Municipio")
                    .provincia("Provincia")
                    .codigoPostal("12345")
                    .activo(true)
                    .build();

            MetodoPago metodoPago = MetodoPago.builder().id(idMetodoPago).nombre("Tarjeta").activo(true).build();

            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto Test")
                    .precio(BigDecimal.valueOf(100.00))
                    .stock(5)
                    .iva(BigDecimal.valueOf(20.00))
                    .activo(true)
                    .enOferta(false)
                    .descuento(BigDecimal.ZERO)
                    .build();

            CrearPedidoAdminRequestDTO datos = new CrearPedidoAdminRequestDTO(
                    idUsuario,
                    idDireccion,
                    idMetodoPago,
                    EstadoPedidoEnum.PENDIENTE,
                    EstadoPagoEnum.PENDIENTE,
                    "Comentarios",
                    List.of(new AdminProductoDTO(idProducto, 10, BigDecimal.valueOf(100.00), BigDecimal.valueOf(20.00)))
            );

            Mockito.when(usuarioRepository.findById(idUsuario)).thenReturn(Optional.of(usuario));
            Mockito.when(direccionRepository.findById(idDireccion)).thenReturn(Optional.of(direccion));
            Mockito.when(metodoPagoRepository.findById(idMetodoPago)).thenReturn(Optional.of(metodoPago));
            Mockito.when(productoRepository.findById(idProducto)).thenReturn(Optional.of(producto));
            Mockito.when(pedidoRepository.save(any(Pedido.class))).thenReturn(null);

            // When & Then
            InsufficientStockException exception = Assertions.assertThrows(InsufficientStockException.class, () -> {
                pedidoAdminService.crearPedidoParaUsuario(datos);
            });
            Assertions.assertEquals("No hay suficiente stock para el producto: " + producto.getNombre(), exception.getMessage());

            Mockito.verify(usuarioRepository, Mockito.times(1)).findById(idUsuario);
            Mockito.verify(direccionRepository, Mockito.times(1)).findById(idDireccion);
            Mockito.verify(metodoPagoRepository, Mockito.times(1)).findById(idMetodoPago);
            Mockito.verify(pedidoRepository, Mockito.times(1)).save(any(Pedido.class));
            Mockito.verify(productoRepository, Mockito.times(1)).findById(idProducto);
            Mockito.verifyNoInteractions(detallePedidoRepository);
        }

        @Test
        @DisplayName("Escenario 8: Crear pedido - Fallo en persistencia pedido")
        void crearPedidoParaUsuario_PedidoPersistenceFailure() {
            // Given
            Long idUsuario = 1L;
            Long idDireccion = 2L;
            Long idMetodoPago = 3L;

            Usuario usuario = Usuario.builder().idUsuario(idUsuario).nombre("User").build();
            Direccion direccion = Direccion.builder()
                    .id(idDireccion)
                    .usuario(usuario)
                    .calle("Calle")
                    .numero("1")
                    .ciudad("Ciudad")
                    .municipio("Municipio")
                    .provincia("Provincia")
                    .codigoPostal("12345")
                    .activo(true)
                    .build();

            MetodoPago metodoPago = MetodoPago.builder().id(idMetodoPago).nombre("Tarjeta").activo(true).build();

            CrearPedidoAdminRequestDTO datos = new CrearPedidoAdminRequestDTO(
                    idUsuario,
                    idDireccion,
                    idMetodoPago,
                    EstadoPedidoEnum.PENDIENTE,
                    EstadoPagoEnum.PENDIENTE,
                    "Comentarios",
                    List.of()
            );

            Mockito.when(usuarioRepository.findById(idUsuario)).thenReturn(Optional.of(usuario));
            Mockito.when(direccionRepository.findById(idDireccion)).thenReturn(Optional.of(direccion));
            Mockito.when(metodoPagoRepository.findById(idMetodoPago)).thenReturn(Optional.of(metodoPago));
            Mockito.when(pedidoRepository.save(any(Pedido.class))).thenThrow(new RuntimeException("Error de persistencia"));

            // When & Then
            Assertions.assertThrows(RuntimeException.class, () -> {
                pedidoAdminService.crearPedidoParaUsuario(datos);
            });

            Mockito.verify(usuarioRepository, Mockito.times(1)).findById(idUsuario);
            Mockito.verify(direccionRepository, Mockito.times(1)).findById(idDireccion);
            Mockito.verify(metodoPagoRepository, Mockito.times(1)).findById(idMetodoPago);
            Mockito.verify(pedidoRepository, Mockito.times(1)).save(any(Pedido.class));
            Mockito.verifyNoInteractions(detallePedidoRepository);
        }
    }

    @Nested
    class AgregarUnNuevoProductoAlPedidoTests {

        @Test
        @DisplayName("Escenario 1: Agregar producto exitosamente - Nuevo detalle")
        void agregarUnNuevoProductoAlPedido_NuevoDetalle() {
            // Given
            Long idPedido = 1L;
            Long idProducto = 10L;
            Pedido pedido = Pedido.builder()
                    .idPedido(idPedido)
                    .codigoPedido("PED-1")
                    .usuario(Usuario.builder().idUsuario(100L).build())
                    .build();
            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto Test")
                    .precio(BigDecimal.valueOf(100.00))
                    .stock(100)
                    .iva(BigDecimal.valueOf(20.00))
                    .activo(true)
                    .enOferta(false)
                    .descuento(BigDecimal.ZERO)
                    .build();

            AdminAgregarLineaPedidoRequestDTO datos = new AdminAgregarLineaPedidoRequestDTO(
                    idProducto,
                    5,
                    BigDecimal.valueOf(100.00),
                    BigDecimal.valueOf(20.00)
            );

            Mockito.when(pedidoRepository.findById(idPedido)).thenReturn(Optional.of(pedido));
            Mockito.when(productoRepository.findById(idProducto)).thenReturn(Optional.of(producto));
            Mockito.when(detallePedidoRepository.findById(any(DetallePedidoId.class))).thenReturn(Optional.empty());

            VistaPedidoTotales vistaPedidoTotales = VistaPedidoTotales.builder()
                    .idPedido(idPedido)
                    .idUsuario(100L)
                    .cantidadArticulosDiferentes(1)
                    .totalUnidadesFisicas(1)
                    .baseImponible(BigDecimal.valueOf(100.00))
                    .totalConIVA(BigDecimal.valueOf(120.00))
                    .build();

            VistaDetallePedido vistaDetallePedido = VistaDetallePedido.builder()
                    .idPedido(idPedido)
                    .codigoPedido("PED-1")
                    .idProducto(idProducto)
                    .nombreProducto("Producto Test")
                    .cantidad(5)
                    .precioUnitario(BigDecimal.valueOf(100.00))
                    .ivaPorcentaje(BigDecimal.valueOf(20.00))
                    .subtotalLinea(BigDecimal.valueOf(100.00))
                    .build();

            List<VistaDetallePedidoDTOId> lineas = List.of(new VistaDetallePedidoDTOId(vistaDetallePedido));

            Mockito.when(vistaPedidoTotalesRepository.findByIdPedido(idPedido)).thenReturn(vistaPedidoTotales);
            Mockito.when(vistaDetallePedidoRepository.findByIdPedido(idPedido)).thenReturn(List.of(vistaDetallePedido));

            // When
            PedidoCompletoDTOId resultado = pedidoAdminService.agregarUnNuevoProductoAlPedido(idPedido, datos);

            // Then
            Assertions.assertNotNull(resultado);
            Mockito.verify(pedidoRepository, Mockito.times(2)).findById(idPedido);
            Mockito.verify(productoRepository, Mockito.times(1)).findById(idProducto);
            Mockito.verify(detallePedidoRepository, Mockito.times(1)).findById(any(DetallePedidoId.class));
            Mockito.verify(detallePedidoRepository, Mockito.times(1)).save(any(DetallePedido.class));
            Mockito.verify(productoRepository, Mockito.times(1)).save(any(Producto.class));
            Mockito.verify(pedidoRepository, Mockito.times(1)).save(any(Pedido.class));
        }

        @Test
        @DisplayName("Escenario 2: Agregar producto exitosamente - Detalle existente")
        void agregarUnNuevoProductoAlPedido_DetalleExistente() {
            // Given
            Long idPedido = 1L;
            Long idProducto = 10L;
            Pedido pedido = Pedido.builder()
                    .idPedido(idPedido)
                    .codigoPedido("PED-1")
                    .usuario(Usuario.builder().idUsuario(100L).build())
                    .build();
            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto Test")
                    .precio(BigDecimal.valueOf(100.00))
                    .stock(100)
                    .iva(BigDecimal.valueOf(20.00))
                    .activo(true)
                    .enOferta(false)
                    .descuento(BigDecimal.ZERO)
                    .build();

            AdminAgregarLineaPedidoRequestDTO datos = new AdminAgregarLineaPedidoRequestDTO(
                    idProducto,
                    5,
                    BigDecimal.valueOf(100.00),
                    BigDecimal.valueOf(20.00)
            );

            Mockito.when(pedidoRepository.findById(idPedido)).thenReturn(Optional.of(pedido));
            Mockito.when(productoRepository.findById(idProducto)).thenReturn(Optional.of(producto));

            DetallePedido detalle = DetallePedido.builder()
                    .id(new DetallePedidoId(idPedido, idProducto))
                    .pedido(pedido)
                    .producto(producto)
                    .precioUnitario(BigDecimal.valueOf(100.00))
                    .cantidad(5)
                    .iva(BigDecimal.valueOf(20.00))
                    .build();

            Mockito.when(detallePedidoRepository.findById(any(DetallePedidoId.class))).thenReturn(Optional.of(detalle));

            VistaPedidoTotales vistaPedidoTotales = VistaPedidoTotales.builder()
                    .idPedido(idPedido)
                    .idUsuario(100L)
                    .cantidadArticulosDiferentes(1)
                    .totalUnidadesFisicas(1)
                    .baseImponible(BigDecimal.valueOf(100.00))
                    .totalConIVA(BigDecimal.valueOf(120.00))
                    .build();

            VistaDetallePedido vistaDetallePedido = VistaDetallePedido.builder()
                    .idPedido(idPedido)
                    .codigoPedido("PED-1")
                    .idProducto(idProducto)
                    .nombreProducto("Producto Test")
                    .cantidad(10)
                    .precioUnitario(BigDecimal.valueOf(100.00))
                    .ivaPorcentaje(BigDecimal.valueOf(20.00))
                    .subtotalLinea(BigDecimal.valueOf(1000.00))
                    .build();

            List<VistaDetallePedidoDTOId> lineas = List.of(new VistaDetallePedidoDTOId(vistaDetallePedido));

            Mockito.when(vistaPedidoTotalesRepository.findByIdPedido(idPedido)).thenReturn(vistaPedidoTotales);
            Mockito.when(vistaDetallePedidoRepository.findByIdPedido(idPedido)).thenReturn(List.of(vistaDetallePedido));

            // When
            PedidoCompletoDTOId resultado = pedidoAdminService.agregarUnNuevoProductoAlPedido(idPedido, datos);

            // Then
            Assertions.assertNotNull(resultado);
            Mockito.verify(pedidoRepository, Mockito.times(2)).findById(idPedido);
            Mockito.verify(productoRepository, Mockito.times(1)).findById(idProducto);
            Mockito.verify(detallePedidoRepository, Mockito.times(1)).findById(any(DetallePedidoId.class));
            Mockito.verify(detallePedidoRepository, Mockito.times(1)).save(any(DetallePedido.class));
            Mockito.verify(productoRepository, Mockito.times(1)).save(any(Producto.class));
            Mockito.verify(pedidoRepository, Mockito.times(1)).save(any(Pedido.class));
        }

        @Test
        @DisplayName("Escenario 3: Agregar producto - Pedido no encontrado")
        void agregarUnNuevoProductoAlPedido_PedidoNotFound() {
            // Given
            Long idPedido = 999L;
            AdminAgregarLineaPedidoRequestDTO datos = new AdminAgregarLineaPedidoRequestDTO(
                    10L,
                    5,
                    BigDecimal.valueOf(100.00),
                    BigDecimal.valueOf(20.00)
            );

            Mockito.when(pedidoRepository.findById(idPedido)).thenReturn(Optional.empty());

            // When & Then
            PedidoNotFoundException exception = Assertions.assertThrows(PedidoNotFoundException.class, () -> {
                pedidoAdminService.agregarUnNuevoProductoAlPedido(idPedido, datos);
            });
            Assertions.assertEquals("Pedido no encontrado", exception.getMessage());

            Mockito.verify(pedidoRepository, Mockito.times(1)).findById(idPedido);
            Mockito.verifyNoInteractions(productoRepository);
            Mockito.verifyNoInteractions(detallePedidoRepository);
        }

        @Test
        @DisplayName("Escenario 4: Agregar producto - Producto no encontrado")
        void agregarUnNuevoProductoAlPedido_ProductoNotFound() {
            // Given
            Long idPedido = 1L;
            Long idProducto = 999L;
            Pedido pedido = Pedido.builder()
                    .idPedido(idPedido)
                    .codigoPedido("PED-1")
                    .usuario(Usuario.builder().idUsuario(100L).build())
                    .build();

            AdminAgregarLineaPedidoRequestDTO datos = new AdminAgregarLineaPedidoRequestDTO(
                    idProducto,
                    5,
                    BigDecimal.valueOf(100.00),
                    BigDecimal.valueOf(20.00)
            );

            Mockito.when(pedidoRepository.findById(idPedido)).thenReturn(Optional.of(pedido));
            Mockito.when(productoRepository.findById(idProducto)).thenReturn(Optional.empty());

            // When & Then
            ProductoNotFoundException exception = Assertions.assertThrows(ProductoNotFoundException.class, () -> {
                pedidoAdminService.agregarUnNuevoProductoAlPedido(idPedido, datos);
            });
            Assertions.assertEquals("Producto no encontrado", exception.getMessage());

            Mockito.verify(pedidoRepository, Mockito.times(1)).findById(idPedido);
            Mockito.verify(productoRepository, Mockito.times(1)).findById(idProducto);
            Mockito.verifyNoInteractions(detallePedidoRepository);
        }

        @Test
        @DisplayName("Escenario 5: Agregar producto - Stock insuficiente")
        void agregarUnNuevoProductoAlPedido_InsufficientStock() {
            // Given
            Long idPedido = 1L;
            Long idProducto = 10L;
            Pedido pedido = Pedido.builder()
                    .idPedido(idPedido)
                    .codigoPedido("PED-1")
                    .usuario(Usuario.builder().idUsuario(100L).build())
                    .build();
            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto Test")
                    .precio(BigDecimal.valueOf(100.00))
                    .stock(5)
                    .iva(BigDecimal.valueOf(20.00))
                    .activo(true)
                    .enOferta(false)
                    .descuento(BigDecimal.ZERO)
                    .build();

            AdminAgregarLineaPedidoRequestDTO datos = new AdminAgregarLineaPedidoRequestDTO(
                    idProducto,
                    10,
                    BigDecimal.valueOf(100.00),
                    BigDecimal.valueOf(20.00)
            );

            Mockito.when(pedidoRepository.findById(idPedido)).thenReturn(Optional.of(pedido));
            Mockito.when(productoRepository.findById(idProducto)).thenReturn(Optional.of(producto));

            // When & Then
            InsufficientStockException exception = Assertions.assertThrows(InsufficientStockException.class, () -> {
                pedidoAdminService.agregarUnNuevoProductoAlPedido(idPedido, datos);
            });
            Assertions.assertEquals("No hay suficiente stock para el producto: " + producto.getNombre(), exception.getMessage());

            Mockito.verify(pedidoRepository, Mockito.times(1)).findById(idPedido);
            Mockito.verify(productoRepository, Mockito.times(1)).findById(idProducto);
            Mockito.verify(detallePedidoRepository, Mockito.times(1)).findById(any(DetallePedidoId.class));
            Mockito.verify(detallePedidoRepository, Mockito.never()).save(any(DetallePedido.class));
        }

        @Test
        @DisplayName("Escenario 6: Agregar producto - Fallo en persistencia de detalle")
        void agregarUnNuevoProductoAlPedido_PersistenceFailure() {
            // Given
            Long idPedido = 1L;
            Long idProducto = 10L;
            Pedido pedido = Pedido.builder()
                    .idPedido(idPedido)
                    .codigoPedido("PED-1")
                    .usuario(Usuario.builder().idUsuario(100L).build())
                    .build();
            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto Test")
                    .precio(BigDecimal.valueOf(100.00))
                    .stock(100)
                    .iva(BigDecimal.valueOf(20.00))
                    .activo(true)
                    .enOferta(false)
                    .descuento(BigDecimal.ZERO)
                    .build();

            AdminAgregarLineaPedidoRequestDTO datos = new AdminAgregarLineaPedidoRequestDTO(
                    idProducto,
                    5,
                    BigDecimal.valueOf(100.00),
                    BigDecimal.valueOf(20.00)
            );

            Mockito.when(pedidoRepository.findById(idPedido)).thenReturn(Optional.of(pedido));
            Mockito.when(productoRepository.findById(idProducto)).thenReturn(Optional.of(producto));
            Mockito.when(detallePedidoRepository.save(any(DetallePedido.class))).thenThrow(new RuntimeException("Error de persistencia"));

            // When & Then
            Assertions.assertThrows(RuntimeException.class, () -> {
                pedidoAdminService.agregarUnNuevoProductoAlPedido(idPedido, datos);
            });

            Mockito.verify(pedidoRepository, Mockito.times(1)).findById(idPedido);
            Mockito.verify(productoRepository, Mockito.times(1)).findById(idProducto);
            Mockito.verify(detallePedidoRepository, Mockito.times(1)).save(any(DetallePedido.class));
            Mockito.verify(pedidoRepository, Mockito.never()).save(any(Pedido.class));
            Mockito.verify(productoRepository, Mockito.never()).save(any(Producto.class));
        }
    }

    @Nested
    @DisplayName("ActualizarDatosPedido")
    class ActualizarDatosPedidoTests {

        @Test
        @DisplayName("Escenario 1: Actualizar datos exitosamente - Cambio de estado")
        void actualizarDatosPedido_SuccessCambioEstado() {
            // Given
            Long idPedido = 1L;
            Usuario usuario = Usuario.builder()
                    .idUsuario(100L)
                    .nombre("Usuario Test")
                    .build();

            Pedido pedido = Pedido.builder()
                    .idPedido(idPedido)
                    .usuario(usuario)
                    .estadoPedido(EstadoPedidoEnum.PENDIENTE)
                    .build();

            AdminUpdatePedidoRequestDTO datos = new AdminUpdatePedidoRequestDTO(
                    EstadoPedidoEnum.PROCESANDO,
                    EstadoPagoEnum.PENDIENTE,
                    1L,
                    "Comentarios actualizados"
            );

            VistaPedidoTotales vistaPedidoTotales = VistaPedidoTotales.builder()
                    .idPedido(idPedido)
                    .idUsuario(100L)
                    .cantidadArticulosDiferentes(1)
                    .totalUnidadesFisicas(1)
                    .baseImponible(BigDecimal.valueOf(100.00))
                    .totalConIVA(BigDecimal.valueOf(120.00))
                    .build();

            List<VistaDetallePedido> vistaDetallePedidos = List.of(
                    VistaDetallePedido.builder()
                            .idPedido(idPedido)
                            .codigoPedido("PED-1")
                            .idProducto(10L)
                            .nombreProducto("Producto 1")
                            .cantidad(1)
                            .precioUnitario(BigDecimal.valueOf(100.00))
                            .ivaPorcentaje(BigDecimal.valueOf(20.00))
                            .subtotalLinea(BigDecimal.valueOf(100.00))
                            .build()
            );

            Mockito.when(pedidoRepository.findById(idPedido)).thenReturn(Optional.of(pedido));
            Mockito.when(vistaPedidoTotalesRepository.findByIdPedido(idPedido)).thenReturn(vistaPedidoTotales);
            Mockito.when(vistaDetallePedidoRepository.findByIdPedido(idPedido)).thenReturn(vistaDetallePedidos);

            // When
            PedidoCompletoDTOId resultado = pedidoAdminService.actualizarDatosPedido(idPedido, datos);

            // Then
            Assertions.assertNotNull(resultado);
            Mockito.verify(pedidoRepository, Mockito.times(2)).findById(idPedido);
            Mockito.verify(pedidoRepository, Mockito.times(1)).save(any(Pedido.class));
            Mockito.verify(notificacionServiceImpl, Mockito.times(1)).generarNotificacion(eq(100L), eq(TipoNotificacionEnum.ESTADO_PEDIDO));
            Mockito.verify(entityManager, Mockito.times(1)).flush();
            Mockito.verify(entityManager, Mockito.times(1)).clear();
        }

        @Test
        @DisplayName("Escenario 2: Actualizar datos exitosamente - Sin cambio de estado")
        void actualizarDatosPedido_SuccessSinCambioEstado() {
            // Given
            Long idPedido = 1L;
            Usuario usuario = Usuario.builder()
                    .idUsuario(100L)
                    .nombre("Usuario Test")
                    .build();

            Pedido pedido = Pedido.builder()
                    .idPedido(idPedido)
                    .usuario(usuario)
                    .estadoPedido(EstadoPedidoEnum.PENDIENTE)
                    .build();

            AdminUpdatePedidoRequestDTO datos = new AdminUpdatePedidoRequestDTO(
                    EstadoPedidoEnum.PENDIENTE,
                    EstadoPagoEnum.PENDIENTE,
                    1L,
                    "Comentarios sin cambio"
            );

            VistaPedidoTotales vistaPedidoTotales = VistaPedidoTotales.builder()
                    .idPedido(idPedido)
                    .idUsuario(100L)
                    .cantidadArticulosDiferentes(1)
                    .totalUnidadesFisicas(1)
                    .baseImponible(BigDecimal.valueOf(100.00))
                    .totalConIVA(BigDecimal.valueOf(120.00))
                    .build();

            List<VistaDetallePedido> vistaDetallePedidos = List.of(
                    VistaDetallePedido.builder()
                            .idPedido(idPedido)
                            .codigoPedido("PED-1")
                            .idProducto(10L)
                            .nombreProducto("Producto 1")
                            .cantidad(1)
                            .precioUnitario(BigDecimal.valueOf(100.00))
                            .ivaPorcentaje(BigDecimal.valueOf(20.00))
                            .subtotalLinea(BigDecimal.valueOf(100.00))
                            .build()
            );

            Mockito.when(pedidoRepository.findById(idPedido)).thenReturn(Optional.of(pedido));
            Mockito.when(vistaPedidoTotalesRepository.findByIdPedido(idPedido)).thenReturn(vistaPedidoTotales);
            Mockito.when(vistaDetallePedidoRepository.findByIdPedido(idPedido)).thenReturn(vistaDetallePedidos);

            // When
            PedidoCompletoDTOId resultado = pedidoAdminService.actualizarDatosPedido(idPedido, datos);

            // Then
            Assertions.assertNotNull(resultado);
            Mockito.verify(pedidoRepository, Mockito.times(2)).findById(idPedido);
            Mockito.verify(pedidoRepository, Mockito.times(1)).save(any(Pedido.class));
            Mockito.verifyNoInteractions(notificacionServiceImpl);
            Mockito.verify(entityManager, Mockito.times(1)).flush();
            Mockito.verify(entityManager, Mockito.times(1)).clear();
        }

        @Test
        @DisplayName("Escenario 3: Actualizar datos - Pedido no encontrado")
        void actualizarDatosPedido_NotFound() {
            // Given
            Long idPedido = 999L;
            AdminUpdatePedidoRequestDTO datos = new AdminUpdatePedidoRequestDTO(
                    EstadoPedidoEnum.PENDIENTE,
                    EstadoPagoEnum.PENDIENTE,
                    1L,
                    "Comentarios"
            );

            Mockito.when(pedidoRepository.findById(idPedido)).thenReturn(Optional.empty());

            // When & Then
            PedidoNotFoundException exception = Assertions.assertThrows(PedidoNotFoundException.class, () -> {
                pedidoAdminService.actualizarDatosPedido(idPedido, datos);
            });
            Assertions.assertEquals("Pedido no encontrado", exception.getMessage());

            Mockito.verify(pedidoRepository, Mockito.times(1)).findById(idPedido);
            Mockito.verifyNoInteractions(notificacionServiceImpl);
            Mockito.verifyNoInteractions(entityManager);
        }

        @Test
        @DisplayName("Escenario 4: Actualizar datos - Datos nulos")
        void actualizarDatosPedido_NullRequest() {
            // Given
            Long idPedido = 1L;
            Mockito.when(pedidoRepository.findById(idPedido)).thenReturn(Optional.of(Pedido.builder().idPedido(idPedido).build()));

            // When & Then
            Assertions.assertThrows(NullPointerException.class, () -> {
                pedidoAdminService.actualizarDatosPedido(idPedido, null);
            });

            Mockito.verify(pedidoRepository, Mockito.times(1)).findById(idPedido);
            Mockito.verifyNoInteractions(notificacionServiceImpl);
            Mockito.verifyNoInteractions(entityManager);
        }

        @Test
        @DisplayName("Escenario 5: Actualizar datos - Fallo en persistencia")
        void actualizarDatosPedido_PersistenceFailure() {
            // Given
            Long idPedido = 1L;
            Usuario usuario = Usuario.builder().idUsuario(100L).nombre("User").build();
            Pedido pedido = Pedido.builder()
                    .idPedido(idPedido)
                    .usuario(usuario)
                    .estadoPedido(EstadoPedidoEnum.PENDIENTE)
                    .build();

            AdminUpdatePedidoRequestDTO datos = new AdminUpdatePedidoRequestDTO(
                    EstadoPedidoEnum.PROCESANDO,
                    EstadoPagoEnum.PENDIENTE,
                    1L,
                    "Comentarios"
            );

            Mockito.when(pedidoRepository.findById(idPedido)).thenReturn(Optional.of(pedido));
            Mockito.when(pedidoRepository.save(any(Pedido.class))).thenThrow(new RuntimeException("Error de persistencia"));

            // When & Then
            Assertions.assertThrows(RuntimeException.class, () -> {
                pedidoAdminService.actualizarDatosPedido(idPedido, datos);
            });

            Mockito.verify(pedidoRepository, Mockito.times(1)).findById(idPedido);
            Mockito.verify(pedidoRepository, Mockito.times(1)).save(any(Pedido.class));
            Mockito.verifyNoInteractions(notificacionServiceImpl);
            Mockito.verifyNoInteractions(entityManager);
        }
    }


    @Nested
    @DisplayName("ActualizarDatosDetallePedido")
    class ActualizarDatosDetallePedidoTests {

        @Test
        @DisplayName("Escenario 1: Actualizar detalle exitosamente - Aumento de cantidad")
        void actualizarDatosDetallePedido_AumentoCantidad() {
            // Given
            Long idPedido = 1L;
            Long idProducto = 10L;

            Pedido pedido = Pedido.builder()
                    .idPedido(idPedido)
                    .codigoPedido("PED-1")
                    .build();

            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto Test")
                    .precio(BigDecimal.valueOf(100.00))
                    .stock(100)
                    .iva(BigDecimal.valueOf(20.00))
                    .activo(true)
                    .enOferta(false)
                    .descuento(BigDecimal.ZERO)
                    .build();

            DetallePedido detalle = DetallePedido.builder()
                    .id(new DetallePedidoId(idPedido, idProducto))
                    .pedido(pedido)
                    .producto(producto)
                    .precioUnitario(BigDecimal.valueOf(100.00))
                    .cantidad(5)
                    .iva(BigDecimal.valueOf(20.00))
                    .build();

            AdminUpdateProductoPedidoRequestDTO datos = new AdminUpdateProductoPedidoRequestDTO(3, BigDecimal.valueOf(100.00), BigDecimal.valueOf(20.00));

            Mockito.when(detallePedidoRepository.findById(any(DetallePedidoId.class))).thenReturn(Optional.of(detalle));
            Mockito.when(pedidoRepository.findById(idPedido)).thenReturn(Optional.of(pedido));
            Mockito.when(vistaPedidoTotalesRepository.findByIdPedido(idPedido)).thenReturn(VistaPedidoTotales.builder().idPedido(idPedido).idUsuario(100L).cantidadArticulosDiferentes(1).totalUnidadesFisicas(1).baseImponible(BigDecimal.valueOf(100.00)).totalConIVA(BigDecimal.valueOf(120.00)).build());
            Mockito.when(vistaDetallePedidoRepository.findByIdPedido(idPedido)).thenReturn(List.of(VistaDetallePedido.builder().idPedido(idPedido).codigoPedido("PED-1").idProducto(idProducto).nombreProducto("Producto Test").cantidad(5).precioUnitario(BigDecimal.valueOf(100.00)).ivaPorcentaje(BigDecimal.valueOf(20.00)).subtotalLinea(BigDecimal.valueOf(100.00)).build()));

            // When
            PedidoCompletoDTOId resultado = pedidoAdminService.actualizarDatosDetallePedido(idPedido, idProducto, datos);

            // Then
            Assertions.assertNotNull(resultado);
            Mockito.verify(detallePedidoRepository, Mockito.times(1)).findById(any(DetallePedidoId.class));
            Mockito.verify(detallePedidoRepository, Mockito.times(1)).save(any(DetallePedido.class));
            Mockito.verify(pedidoRepository, Mockito.times(2)).findById(idPedido);
            Mockito.verify(pedidoRepository, Mockito.times(1)).save(any(Pedido.class));
            Mockito.verify(entityManager, Mockito.times(1)).flush();
            Mockito.verify(entityManager, Mockito.times(1)).clear();
        }

        @Test
        @DisplayName("Escenario 2: Actualizar detalle exitosamente - Reducción de cantidad")
        void actualizarDatosDetallePedido_ReduccionCantidad() {
            // Given
            Long idPedido = 1L;
            Long idProducto = 10L;

            Pedido pedido = Pedido.builder()
                    .idPedido(idPedido)
                    .codigoPedido("PED-1")
                    .build();

            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto Test")
                    .precio(BigDecimal.valueOf(100.00))
                    .stock(100)
                    .iva(BigDecimal.valueOf(20.00))
                    .activo(true)
                    .enOferta(false)
                    .descuento(BigDecimal.ZERO)
                    .build();

            DetallePedido detalle = DetallePedido.builder()
                    .id(new DetallePedidoId(idPedido, idProducto))
                    .pedido(pedido)
                    .producto(producto)
                    .precioUnitario(BigDecimal.valueOf(100.00))
                    .cantidad(5)
                    .iva(BigDecimal.valueOf(20.00))
                    .build();

            AdminUpdateProductoPedidoRequestDTO datos = new AdminUpdateProductoPedidoRequestDTO(10, BigDecimal.valueOf(100.00), BigDecimal.valueOf(20.00));

            Mockito.when(detallePedidoRepository.findById(any(DetallePedidoId.class))).thenReturn(Optional.of(detalle));
            Mockito.when(pedidoRepository.findById(idPedido)).thenReturn(Optional.of(pedido));
            Mockito.when(vistaPedidoTotalesRepository.findByIdPedido(idPedido)).thenReturn(VistaPedidoTotales.builder().idPedido(idPedido).idUsuario(100L).cantidadArticulosDiferentes(1).totalUnidadesFisicas(1).baseImponible(BigDecimal.valueOf(100.00)).totalConIVA(BigDecimal.valueOf(120.00)).build());
            Mockito.when(vistaDetallePedidoRepository.findByIdPedido(idPedido)).thenReturn(List.of(VistaDetallePedido.builder().idPedido(idPedido).codigoPedido("PED-1").idProducto(idProducto).nombreProducto("Producto Test").cantidad(10).precioUnitario(BigDecimal.valueOf(100.00)).ivaPorcentaje(BigDecimal.valueOf(20.00)).subtotalLinea(BigDecimal.valueOf(1000.00)).build()));

            // When
            PedidoCompletoDTOId resultado = pedidoAdminService.actualizarDatosDetallePedido(idPedido, idProducto, datos);

            // Then
            Assertions.assertNotNull(resultado);
            Mockito.verify(detallePedidoRepository, Mockito.times(1)).findById(any(DetallePedidoId.class));
            Mockito.verify(productoRepository, Mockito.times(1)).save(any(Producto.class));
            Mockito.verify(detallePedidoRepository, Mockito.times(1)).save(any(DetallePedido.class));
            Mockito.verify(pedidoRepository, Mockito.times(2)).findById(idPedido);
            Mockito.verify(pedidoRepository, Mockito.times(1)).save(any(Pedido.class));
            Mockito.verify(entityManager, Mockito.times(1)).flush();
            Mockito.verify(entityManager, Mockito.times(1)).clear();
        }

        @Test
        @DisplayName("Escenario 3: Actualizar detalle - Detalle no encontrado")
        void actualizarDatosDetallePedido_NotFound() {
            // Given
            Long idPedido = 1L;
            Long idProducto = 999L;

            AdminUpdateProductoPedidoRequestDTO datos = new AdminUpdateProductoPedidoRequestDTO(5, BigDecimal.valueOf(100.00), BigDecimal.valueOf(20.00));

            Mockito.when(detallePedidoRepository.findById(any(DetallePedidoId.class))).thenReturn(Optional.empty());

            // When & Then
            DetallePedidoNotFoundException exception = Assertions.assertThrows(DetallePedidoNotFoundException.class, () -> {
                pedidoAdminService.actualizarDatosDetallePedido(idPedido, idProducto, datos);
            });
            Assertions.assertEquals("Línea de pedido no encontrada", exception.getMessage());
            Mockito.verify(detallePedidoRepository, Mockito.times(1)).findById(any(DetallePedidoId.class));
            Mockito.verifyNoInteractions(productoRepository);
            Mockito.verifyNoInteractions(pedidoRepository);
            Mockito.verifyNoInteractions(entityManager);
        }

        @Test
        @DisplayName("Escenario 4: Actualizar detalle - Stock insuficiente")
        void actualizarDatosDetallePedido_StockInsuficiente() {
            // Given
            Long idPedido = 1L;
            Long idProducto = 10L;

            Pedido pedido = Pedido.builder()
                    .idPedido(idPedido)
                    .codigoPedido("PED-1")
                    .build();

            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto Test")
                    .precio(BigDecimal.valueOf(100.00))
                    .stock(5)
                    .iva(BigDecimal.valueOf(20.00))
                    .activo(true)
                    .enOferta(false)
                    .descuento(BigDecimal.ZERO)
                    .build();

            DetallePedido detalle = DetallePedido.builder()
                    .id(new DetallePedidoId(idPedido, idProducto))
                    .pedido(pedido)
                    .producto(producto)
                    .precioUnitario(BigDecimal.valueOf(100.00))
                    .cantidad(10)
                    .iva(BigDecimal.valueOf(20.00))
                    .build();

            AdminUpdateProductoPedidoRequestDTO datos = new AdminUpdateProductoPedidoRequestDTO(20, BigDecimal.valueOf(100.00), BigDecimal.valueOf(20.00));

            Mockito.when(detallePedidoRepository.findById(any(DetallePedidoId.class))).thenReturn(Optional.of(detalle));
            Mockito.when(pedidoRepository.findById(idPedido)).thenReturn(Optional.of(pedido));

            // When & Then
            InsufficientStockException exception = Assertions.assertThrows(InsufficientStockException.class, () -> {
                pedidoAdminService.actualizarDatosDetallePedido(idPedido, idProducto, datos);
            });
            Assertions.assertEquals("No hay suficiente stock para el producto: 5", exception.getMessage());
            Mockito.verify(detallePedidoRepository, Mockito.times(1)).findById(any(DetallePedidoId.class));
            Mockito.verifyNoInteractions(productoRepository);
            Mockito.verifyNoInteractions(pedidoRepository);
            Mockito.verifyNoInteractions(entityManager);
        }

        @Test
        @DisplayName("Escenario 5: Actualizar detalle - Fallo en persistencia de detalle")
        void actualizarDatosDetallePedido_PersistenceFailure() {
            // Given
            Long idPedido = 1L;
            Long idProducto = 10L;

            Pedido pedido = Pedido.builder()
                    .idPedido(idPedido)
                    .codigoPedido("PED-1")
                    .build();

            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto Test")
                    .precio(BigDecimal.valueOf(100.00))
                    .stock(100)
                    .iva(BigDecimal.valueOf(20.00))
                    .activo(true)
                    .enOferta(false)
                    .descuento(BigDecimal.ZERO)
                    .build();

            DetallePedido detalle = DetallePedido.builder()
                    .id(new DetallePedidoId(idPedido, idProducto))
                    .pedido(pedido)
                    .producto(producto)
                    .precioUnitario(BigDecimal.valueOf(100.00))
                    .cantidad(5)
                    .iva(BigDecimal.valueOf(20.00))
                    .build();

            AdminUpdateProductoPedidoRequestDTO datos = new AdminUpdateProductoPedidoRequestDTO(5, BigDecimal.valueOf(100.00), BigDecimal.valueOf(20.00));

            Mockito.when(detallePedidoRepository.findById(any(DetallePedidoId.class))).thenReturn(Optional.of(detalle));
            Mockito.when(pedidoRepository.findById(idPedido)).thenReturn(Optional.of(pedido));
            Mockito.when(detallePedidoRepository.save(any(DetallePedido.class))).thenThrow(new RuntimeException("Error de persistencia"));

            // When & Then
            Assertions.assertThrows(RuntimeException.class, () -> {
                pedidoAdminService.actualizarDatosDetallePedido(idPedido, idProducto, datos);
            });
            Mockito.verify(detallePedidoRepository, Mockito.times(1)).findById(any(DetallePedidoId.class));
            Mockito.verify(detallePedidoRepository, Mockito.times(1)).save(any(DetallePedido.class));
            Mockito.verifyNoInteractions(pedidoRepository);
            Mockito.verifyNoInteractions(entityManager);
        }
    }


    @Nested
    class EliminarDetallePedidoTests {

        @Test
        @DisplayName("Escenario 1: Eliminar detalle exitosamente - Caso éxito")
        void eliminarDetallePedido_Success() {
            // Given
            Long idPedido = 1L;
            Long idProducto = 10L;
            Pedido pedido = Pedido.builder()
                    .idPedido(idPedido)
                    .codigoPedido("PED-1")
                    .usuario(Usuario.builder().idUsuario(100L).build())
                    .build();
            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto Test")
                    .precio(BigDecimal.valueOf(100.00))
                    .stock(100)
                    .iva(BigDecimal.valueOf(20.00))
                    .activo(true)
                    .enOferta(false)
                    .descuento(BigDecimal.ZERO)
                    .build();

            DetallePedido detalle = DetallePedido.builder()
                    .id(new DetallePedidoId(idPedido, idProducto))
                    .pedido(pedido)
                    .producto(producto)
                    .precioUnitario(BigDecimal.valueOf(100.00))
                    .cantidad(5)
                    .iva(BigDecimal.valueOf(20.00))
                    .build();

            Mockito.when(detallePedidoRepository.findById(any(DetallePedidoId.class))).thenReturn(Optional.of(detalle));
            Mockito.when(pedidoRepository.findById(idPedido)).thenReturn(Optional.of(pedido));

            // When
            pedidoAdminService.eliminarDetallePedido(idPedido, idProducto);

            // Then
            Mockito.verify(detallePedidoRepository, Mockito.times(1)).findById(any(DetallePedidoId.class));
            Mockito.verify(detallePedidoRepository, Mockito.times(1)).delete(any(DetallePedido.class));
            Mockito.verify(productoRepository, Mockito.times(1)).save(any(Producto.class));
            Mockito.verify(pedidoRepository, Mockito.times(1)).findById(idPedido);
            Mockito.verify(pedidoRepository, Mockito.times(1)).save(any(Pedido.class));
            Mockito.verify(entityManager, Mockito.times(1)).flush();
            Mockito.verify(entityManager, Mockito.times(1)).clear();
        }

        @Test
        @DisplayName("Escenario 2: Eliminar detalle - Detalle no encontrado")
        void eliminarDetallePedido_NotFound() {
            // Given
            Long idPedido = 1L;
            Long idProducto = 999L;

            Mockito.when(detallePedidoRepository.findById(any(DetallePedidoId.class))).thenReturn(Optional.empty());

            // When & Then
            DetallePedidoNotFoundException exception = Assertions.assertThrows(DetallePedidoNotFoundException.class, () -> {
                pedidoAdminService.eliminarDetallePedido(idPedido, idProducto);
            });
            Assertions.assertEquals("Línea de pedido no encontrada", exception.getMessage());

            Mockito.verify(detallePedidoRepository, Mockito.times(1)).findById(any(DetallePedidoId.class));
            Mockito.verifyNoInteractions(productoRepository);
            Mockito.verifyNoInteractions(pedidoRepository);
            Mockito.verifyNoInteractions(entityManager);
        }

        @Test
        @DisplayName("Escenario 3: Eliminar detalle - Pedido no encontrado")
        void eliminarDetallePedido_PedidoNotFound() {
            // Given
            Long idPedido = 1L;
            Long idProducto = 10L;

            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto Test")
                    .precio(BigDecimal.valueOf(100.00))
                    .stock(100)
                    .iva(BigDecimal.valueOf(20.00))
                    .activo(true)
                    .enOferta(false)
                    .descuento(BigDecimal.ZERO)
                    .build();

            Pedido pedido = Pedido.builder()
                    .idPedido(idPedido)
                    .codigoPedido("PED-1")
                    .usuario(Usuario.builder().idUsuario(100L).build())
                    .build();

            DetallePedidoId detalleId = new DetallePedidoId(idPedido, idProducto);
            DetallePedido detalle = DetallePedido.builder()
                    .id(detalleId)
                    .pedido(pedido)
                    .producto(producto)
                    .precioUnitario(BigDecimal.valueOf(100.00))
                    .cantidad(5)
                    .iva(BigDecimal.valueOf(20.00))
                    .build();

            Mockito.when(detallePedidoRepository.findById(any(DetallePedidoId.class))).thenReturn(Optional.of(detalle));
            Mockito.when(pedidoRepository.findById(idPedido)).thenReturn(Optional.empty());

            // When & Then
            PedidoNotFoundException exception = Assertions.assertThrows(PedidoNotFoundException.class, () -> {
                pedidoAdminService.eliminarDetallePedido(idPedido, idProducto);
            });
            Assertions.assertEquals("Pedido no encontrado", exception.getMessage());

            Mockito.verify(detallePedidoRepository, Mockito.times(1)).findById(any(DetallePedidoId.class));
            Mockito.verify(detallePedidoRepository, Mockito.times(1)).delete(any(DetallePedido.class));
            Mockito.verify(productoRepository, Mockito.times(1)).save(any(Producto.class));
            Mockito.verify(pedidoRepository, Mockito.times(1)).findById(idPedido);
            Mockito.verifyNoInteractions(entityManager);
        }

        @Test
        @DisplayName("Escenario 4: Eliminar detalle - Fallo en persistencia de producto")
        void eliminarDetallePedido_ProductoPersistenceFailure() {
            // Given
            Long idPedido = 1L;
            Long idProducto = 10L;

            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto Test")
                    .precio(BigDecimal.valueOf(100.00))
                    .stock(100)
                    .iva(BigDecimal.valueOf(20.00))
                    .activo(true)
                    .enOferta(false)
                    .descuento(BigDecimal.ZERO)
                    .build();

            Pedido pedido = Pedido.builder()
                    .idPedido(idPedido)
                    .codigoPedido("PED-1")
                    .usuario(Usuario.builder().idUsuario(100L).build())
                    .build();

            DetallePedidoId detalleId = new DetallePedidoId(idPedido, idProducto);
            DetallePedido detalle = DetallePedido.builder()
                    .id(detalleId)
                    .pedido(pedido)
                    .producto(producto)
                    .precioUnitario(BigDecimal.valueOf(100.00))
                    .cantidad(5)
                    .iva(BigDecimal.valueOf(20.00))
                    .build();

            Mockito.when(detallePedidoRepository.findById(any(DetallePedidoId.class))).thenReturn(Optional.of(detalle));
            Mockito.when(productoRepository.save(any(Producto.class))).thenThrow(new RuntimeException("Error de persistencia"));

            // When & Then
            Assertions.assertThrows(RuntimeException.class, () -> {
                pedidoAdminService.eliminarDetallePedido(idPedido, idProducto);
            });

            Mockito.verify(detallePedidoRepository, Mockito.times(1)).findById(any(DetallePedidoId.class));
            Mockito.verify(detallePedidoRepository, Mockito.times(1)).delete(any(DetallePedido.class));
            Mockito.verify(productoRepository, Mockito.times(1)).save(any(Producto.class));
            Mockito.verifyNoInteractions(pedidoRepository);
            Mockito.verifyNoInteractions(entityManager);
        }

        @Test
        @DisplayName("Escenario 5: Eliminar detalle - Fallo en persistencia de pedido")
        void eliminarDetallePedido_PedidoPersistenceFailure() {
            // Given
            Long idPedido = 1L;
            Long idProducto = 10L;

            Producto producto = Producto.builder()
                    .id(idProducto)
                    .nombre("Producto Test")
                    .precio(BigDecimal.valueOf(100.00))
                    .stock(100)
                    .iva(BigDecimal.valueOf(20.00))
                    .activo(true)
                    .enOferta(false)
                    .descuento(BigDecimal.ZERO)
                    .build();

            Pedido pedido = Pedido.builder()
                    .idPedido(idPedido)
                    .codigoPedido("PED-1")
                    .usuario(Usuario.builder().idUsuario(100L).build())
                    .build();

            DetallePedidoId detalleId = new DetallePedidoId(idPedido, idProducto);
            DetallePedido detalle = DetallePedido.builder()
                    .id(detalleId)
                    .pedido(pedido)
                    .producto(producto)
                    .precioUnitario(BigDecimal.valueOf(100.00))
                    .cantidad(5)
                    .iva(BigDecimal.valueOf(20.00))
                    .build();

            Mockito.when(detallePedidoRepository.findById(any(DetallePedidoId.class))).thenReturn(Optional.of(detalle));
            Mockito.when(pedidoRepository.findById(idPedido)).thenReturn(Optional.of(pedido));
            Mockito.when(productoRepository.save(any(Producto.class))).thenReturn(producto);
            Mockito.when(pedidoRepository.save(any(Pedido.class))).thenThrow(new RuntimeException("Error de persistencia"));

            // When & Then
            Assertions.assertThrows(RuntimeException.class, () -> {
                pedidoAdminService.eliminarDetallePedido(idPedido, idProducto);
            });

            Mockito.verify(detallePedidoRepository, Mockito.times(1)).findById(any(DetallePedidoId.class));
            Mockito.verify(detallePedidoRepository, Mockito.times(1)).delete(any(DetallePedido.class));
            Mockito.verify(productoRepository, Mockito.times(1)).save(any(Producto.class));
            Mockito.verify(pedidoRepository, Mockito.times(1)).findById(idPedido);
            Mockito.verify(pedidoRepository, Mockito.times(1)).save(any(Pedido.class));
            Mockito.verifyNoInteractions(entityManager);
        }
    }
}