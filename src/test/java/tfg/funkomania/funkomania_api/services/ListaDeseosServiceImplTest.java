package tfg.funkomania.funkomania_api.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import tfg.funkomania.funkomania_api.dtos.producto_dtos.ProductoDTOId;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.*;
import tfg.funkomania.funkomania_api.persistence.entities.Producto;
import tfg.funkomania.funkomania_api.persistence.entities.Usuario;
import tfg.funkomania.funkomania_api.persistence.repositories.IProductoRepository;
import tfg.funkomania.funkomania_api.persistence.repositories.IUsuarioRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("Unit tests for the ListaDeseosServiceImpl class")
class ListaDeseosServiceImplTest {

    @Mock
    private IUsuarioRepository usuarioRepository;

    @Mock
    private IProductoRepository productoRepository;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private ListaDeseosServiceImpl listaDeseosService;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.setContext(securityContext);
        lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Escenario 1: Obtención lista de deseos con contenido")
    void obtenerListaDeseosDelUsuario_SuccessConContenido() {
        // Given
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);

        Producto producto = Producto.builder()
                .id(1L)
                .nombre("Producto 1")
                .precio(BigDecimal.TEN)
                .stock(10)
                .imagen("img1.jpg")
                .descripcion("Desc 1")
                .iva(BigDecimal.valueOf(21))
                .activo(true)
                .enOferta(false)
                .descuento(BigDecimal.ZERO)
                .fechaFinOferta(LocalDateTime.now())
                .build();

        Usuario usuario = Usuario.builder()
                .idUsuario(1L)
                .email(email)
                .rol(tfg.funkomania.funkomania_api.persistence.enums.RoleEnum.CLIENTE)
                .activo(true)
                .fechaRegistro(LocalDateTime.now())
                .ultimoLogin(LocalDateTime.now())
                .productosDeseados(new HashSet<>(Collections.singletonList(producto)))
                .build();

        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.findUsuarioByIdConListaDeseos(usuario.getIdUsuario())).thenReturn(Optional.of(usuario));

        // When
        List<ProductoDTOId> result = listaDeseosService.obtenerListaDeseosDelUsuario();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(producto.getId(), result.getFirst().getId());
        verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
        verify(usuarioRepository, times(1)).findUsuarioByIdConListaDeseos(usuario.getIdUsuario());
    }

    @Test
    @DisplayName("Escenario 2: Obtención lista de deseos sin contenido")
    void obtenerListaDeseosDelUsuario_SuccessSinContenido() {
        // Given
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);

        Usuario usuario = Usuario.builder()
                .idUsuario(1L)
                .email(email)
                .rol(tfg.funkomania.funkomania_api.persistence.enums.RoleEnum.CLIENTE)
                .activo(true)
                .fechaRegistro(LocalDateTime.now())
                .ultimoLogin(LocalDateTime.now())
                .productosDeseados(new HashSet<>())
                .build();

        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.findUsuarioByIdConListaDeseos(usuario.getIdUsuario())).thenReturn(Optional.of(usuario));

        // When
        List<ProductoDTOId> result = listaDeseosService.obtenerListaDeseosDelUsuario();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
        verify(usuarioRepository, times(1)).findUsuarioByIdConListaDeseos(usuario.getIdUsuario());
    }

    @Test
    @DisplayName("Escenario 3: Error NullPointerException (lista nula)")
    void obtenerListaDeseosDelUsuario_ErrorNullPointerException() {
        // Given
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);

        Usuario usuario = Usuario.builder()
                .idUsuario(1L)
                .email(email)
                .rol(tfg.funkomania.funkomania_api.persistence.enums.RoleEnum.CLIENTE)
                .activo(true)
                .fechaRegistro(LocalDateTime.now())
                .ultimoLogin(LocalDateTime.now())
                .productosDeseados(null)
                .build();

        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.findUsuarioByIdConListaDeseos(usuario.getIdUsuario())).thenReturn(Optional.of(usuario));

        // When & Then
        assertThrows(NullPointerException.class, () -> listaDeseosService.obtenerListaDeseosDelUsuario());
        verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
        verify(usuarioRepository, times(1)).findUsuarioByIdConListaDeseos(usuario.getIdUsuario());
    }

    @Test
    @DisplayName("Escenario 4: Excepción al obtener al usuario autenticado")
    void obtenerListaDeseosDelUsuario_ErrorRuntimeException() {
        // Given
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);

        when(usuarioRepository.findUsuarioByEmail(email)).thenThrow(new RuntimeException("DB Error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> listaDeseosService.obtenerListaDeseosDelUsuario());
        verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
    }

    @Test
    @DisplayName("Escenario 1: Agrega un producto deseado exitosamente")
    void agregarProductoListaDeseosDelUsuario_Success() {
        // Given
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);

        Producto producto = Producto.builder()
                .id(1L)
                .nombre("Producto 1")
                .precio(BigDecimal.TEN)
                .stock(10)
                .imagen("img1.jpg")
                .descripcion("Desc 1")
                .iva(BigDecimal.valueOf(21))
                .activo(true)
                .enOferta(false)
                .descuento(BigDecimal.ZERO)
                .fechaFinOferta(LocalDateTime.now())
                .build();

        Usuario usuario = Usuario.builder()
                .idUsuario(1L)
                .email(email)
                .rol(tfg.funkomania.funkomania_api.persistence.enums.RoleEnum.CLIENTE)
                .activo(true)
                .fechaRegistro(LocalDateTime.now())
                .ultimoLogin(LocalDateTime.now())
                .productosDeseados(new HashSet<>())
                .build();

        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.findUsuarioByIdConListaDeseos(usuario.getIdUsuario())).thenReturn(Optional.of(usuario));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        // When
        listaDeseosService.agregarProductoListaDeseosDelUsuario(1L);

        // Then
        assertTrue(usuario.getProductosDeseados().contains(producto));
        verify(usuarioRepository, times(1)).save(usuario);
        verify(productoRepository, times(1)).findById(1L);
        verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
        verify(usuarioRepository, times(1)).findUsuarioByIdConListaDeseos(usuario.getIdUsuario());
    }

    @Test
    @DisplayName("Escenario 2: Producto deseado ya existente")
    void agregarProductoListaDeseosDelUsuario_ErrorProductoYaEnListaDeseados() {
        // Given
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);

        Producto producto = Producto.builder()
                .id(1L)
                .nombre("Producto 1")
                .precio(BigDecimal.TEN)
                .stock(10)
                .imagen("img1.jpg")
                .descripcion("Desc 1")
                .iva(BigDecimal.valueOf(21))
                .activo(true)
                .enOferta(false)
                .descuento(BigDecimal.ZERO)
                .fechaFinOferta(LocalDateTime.now())
                .build();

        Usuario usuario = Usuario.builder()
                .idUsuario(1L)
                .email(email)
                .rol(tfg.funkomania.funkomania_api.persistence.enums.RoleEnum.CLIENTE)
                .activo(true)
                .fechaRegistro(LocalDateTime.now())
                .ultimoLogin(LocalDateTime.now())
                .productosDeseados(new HashSet<>(Collections.singletonList(producto)))
                .build();

        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.findUsuarioByIdConListaDeseos(usuario.getIdUsuario())).thenReturn(Optional.of(usuario));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        // When & Then
        assertThrows(ProductoYaEnListaDeseadosException.class, () -> listaDeseosService.agregarProductoListaDeseosDelUsuario(1L));
        verify(usuarioRepository, never()).save(any());
        verify(productoRepository, times(1)).findById(1L);
        verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
        verify(usuarioRepository, times(1)).findUsuarioByIdConListaDeseos(usuario.getIdUsuario());
    }

    @Test
    @DisplayName("Escenario 3: Error al obtener al usuario autenticado")
    void agregarProductoListaDeseosDelUsuario_ErrorRuntimeExceptionAutenticacion() {
        // Given
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);

        when(usuarioRepository.findUsuarioByEmail(email)).thenThrow(new RuntimeException("DB Error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> listaDeseosService.agregarProductoListaDeseosDelUsuario(1L));
        verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
    }

    @Test
    @DisplayName("Escenario 4: Error ProductoNotFoundException")
    void agregarProductoListaDeseosDelUsuario_ErrorProductoNotFound() {
        // Given
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);

        Usuario usuario = Usuario.builder()
                .idUsuario(1L)
                .email(email)
                .rol(tfg.funkomania.funkomania_api.persistence.enums.RoleEnum.CLIENTE)
                .activo(true)
                .fechaRegistro(LocalDateTime.now())
                .ultimoLogin(LocalDateTime.now())
                .productosDeseados(new HashSet<>())
                .build();

        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.findUsuarioByIdConListaDeseos(usuario.getIdUsuario())).thenReturn(Optional.of(usuario));
        when(productoRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ProductoNotFoundException.class, () -> listaDeseosService.agregarProductoListaDeseosDelUsuario(1L));
        verify(usuarioRepository, never()).save(any());
        verify(productoRepository, times(1)).findById(1L);
        verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
        verify(usuarioRepository, times(1)).findUsuarioByIdConListaDeseos(usuario.getIdUsuario());
    }

    @Test
    @DisplayName("Escenario 5: Error RuntimeException al guardar usuario")
    void agregarProductoListaDeseosDelUsuario_ErrorRuntimeExceptionGuardar() {
        // Given
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);

        Producto producto = Producto.builder()
                .id(1L)
                .nombre("Producto 1")
                .precio(BigDecimal.TEN)
                .stock(10)
                .imagen("img1.jpg")
                .descripcion("Desc 1")
                .iva(BigDecimal.valueOf(21))
                .activo(true)
                .enOferta(false)
                .descuento(BigDecimal.ZERO)
                .fechaFinOferta(LocalDateTime.now())
                .build();

        Usuario usuario = Usuario.builder()
                .idUsuario(1L)
                .email(email)
                .rol(tfg.funkomania.funkomania_api.persistence.enums.RoleEnum.CLIENTE)
                .activo(true)
                .fechaRegistro(LocalDateTime.now())
                .ultimoLogin(LocalDateTime.now())
                .productosDeseados(new HashSet<>())
                .build();

        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.findUsuarioByIdConListaDeseos(usuario.getIdUsuario())).thenReturn(Optional.of(usuario));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(usuarioRepository.save(any(Usuario.class))).thenThrow(new RuntimeException("DB Error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> listaDeseosService.agregarProductoListaDeseosDelUsuario(1L));
        verify(usuarioRepository, times(1)).save(any(Usuario.class));
        verify(productoRepository, times(1)).findById(1L);
        verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
        verify(usuarioRepository, times(1)).findUsuarioByIdConListaDeseos(usuario.getIdUsuario());
    }

    @Test
    @DisplayName("Escenario 1: Elimina producto exitosamente")
    void eliminarProductoListaDeseosDelUsuario_Success() {
        // Given
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);

        Producto producto = Producto.builder()
                .id(1L)
                .nombre("Producto 1")
                .precio(BigDecimal.TEN)
                .stock(10)
                .imagen("img1.jpg")
                .descripcion("Desc 1")
                .iva(BigDecimal.valueOf(21))
                .activo(true)
                .enOferta(false)
                .descuento(BigDecimal.ZERO)
                .fechaFinOferta(LocalDateTime.now())
                .build();

        Usuario usuario = Usuario.builder()
                .idUsuario(1L)
                .email(email)
                .rol(tfg.funkomania.funkomania_api.persistence.enums.RoleEnum.CLIENTE)
                .activo(true)
                .fechaRegistro(LocalDateTime.now())
                .ultimoLogin(LocalDateTime.now())
                .productosDeseados(new HashSet<>(Collections.singletonList(producto)))
                .build();

        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.findUsuarioByIdConListaDeseos(usuario.getIdUsuario())).thenReturn(Optional.of(usuario));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        // When
        listaDeseosService.eliminarProductoListaDeseosDelUsuario(1L);

        // Then
        assertFalse(usuario.getProductosDeseados().contains(producto));
        verify(usuarioRepository, times(1)).save(usuario);
        verify(productoRepository, times(1)).findById(1L);
        verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
        verify(usuarioRepository, times(1)).findUsuarioByIdConListaDeseos(usuario.getIdUsuario());
    }

    @Test
    @DisplayName("Escenario 2a: ProductoNotFoundException en base de datos")
    void eliminarProductoListaDeseosDelUsuario_ErrorProductoNotFoundEnBaseDeDatos() {
        // Given
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);

        Usuario usuario = Usuario.builder()
                .idUsuario(1L)
                .email(email)
                .rol(tfg.funkomania.funkomania_api.persistence.enums.RoleEnum.CLIENTE)
                .activo(true)
                .fechaRegistro(LocalDateTime.now())
                .ultimoLogin(LocalDateTime.now())
                .productosDeseados(new HashSet<>())
                .build();

        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.findUsuarioByIdConListaDeseos(usuario.getIdUsuario())).thenReturn(Optional.of(usuario));
        when(productoRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ProductoNotFoundException.class, () -> listaDeseosService.eliminarProductoListaDeseosDelUsuario(1L));
        verify(usuarioRepository, never()).save(any());
        verify(productoRepository, times(1)).findById(1L);
        verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
        verify(usuarioRepository, times(1)).findUsuarioByIdConListaDeseos(usuario.getIdUsuario());
    }

    @Test
    @DisplayName("Escenario 2b: ProductoNotFoundException en listado de deseos")
    void eliminarProductoListaDeseosDelUsuario_ErrorProductoNotFoundEnListaDeseos() {
        // Given
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);

        Producto productoInDb = Producto.builder()
                .id(1L)
                .nombre("Producto 1")
                .precio(BigDecimal.TEN)
                .stock(10)
                .imagen("img1.jpg")
                .descripcion("Desc 1")
                .iva(BigDecimal.valueOf(21))
                .activo(true)
                .enOferta(false)
                .descuento(BigDecimal.ZERO)
                .fechaFinOferta(LocalDateTime.now())
                .build();

        Producto productoNotInList = Producto.builder()
                .id(2L)
                .nombre("Producto 2")
                .precio(BigDecimal.TEN)
                .stock(10)
                .imagen("img2.jpg")
                .descripcion("Desc 2")
                .iva(BigDecimal.valueOf(21))
                .activo(true)
                .enOferta(false)
                .descuento(BigDecimal.ZERO)
                .fechaFinOferta(LocalDateTime.now())
                .build();

        Usuario usuario = Usuario.builder()
                .idUsuario(1L)
                .email(email)
                .rol(tfg.funkomania.funkomania_api.persistence.enums.RoleEnum.CLIENTE)
                .activo(true)
                .fechaRegistro(LocalDateTime.now())
                .ultimoLogin(LocalDateTime.now())
                .productosDeseados(new HashSet<>(Collections.singletonList(productoInDb)))
                .build();

        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.findUsuarioByIdConListaDeseos(usuario.getIdUsuario())).thenReturn(Optional.of(usuario));
        when(productoRepository.findById(2L)).thenReturn(Optional.of(productoNotInList));

        // When & Then
        assertThrows(ProductoNotFoundException.class, () -> listaDeseosService.eliminarProductoListaDeseosDelUsuario(2L));
        verify(usuarioRepository, never()).save(any());
        verify(productoRepository, times(1)).findById(2L);
        verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
        verify(usuarioRepository, times(1)).findUsuarioByIdConListaDeseos(usuario.getIdUsuario());
    }

    @Test
    @DisplayName("Escenario 3: Error al obtener al usuario autenticado con sus productos")
    void eliminarProductoListaDeseosDelUsuario_ErrorRuntimeExceptionAutenticacion() {
        // Given
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);

        when(usuarioRepository.findUsuarioByEmail(email)).thenThrow(new RuntimeException("DB Error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> listaDeseosService.eliminarProductoListaDeseosDelUsuario(1L));
        verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
    }

    @Test
    @DisplayName("Escenario 4: Error RuntimeException al guardar usuario")
    void eliminarProductoListaDeseosDelUsuario_ErrorRuntimeExceptionGuardar() {
        // Given
        String email = "usuario@ejemplo.com";
        when(authentication.getName()).thenReturn(email);

        Producto producto = Producto.builder()
                .id(1L)
                .nombre("Producto 1")
                .precio(BigDecimal.TEN)
                .stock(10)
                .imagen("img1.jpg")
                .descripcion("Desc 1")
                .iva(BigDecimal.valueOf(21))
                .activo(true)
                .enOferta(false)
                .descuento(BigDecimal.ZERO)
                .fechaFinOferta(LocalDateTime.now())
                .build();

        Usuario usuario = Usuario.builder()
                .idUsuario(1L)
                .email(email)
                .rol(tfg.funkomania.funkomania_api.persistence.enums.RoleEnum.CLIENTE)
                .activo(true)
                .fechaRegistro(LocalDateTime.now())
                .ultimoLogin(LocalDateTime.now())
                .productosDeseados(new HashSet<>(Collections.singletonList(producto)))
                .build();

        when(usuarioRepository.findUsuarioByEmail(email)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.findUsuarioByIdConListaDeseos(usuario.getIdUsuario())).thenReturn(Optional.of(usuario));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(usuarioRepository.save(any(Usuario.class))).thenThrow(new RuntimeException("DB Error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> listaDeseosService.eliminarProductoListaDeseosDelUsuario(1L));
        verify(usuarioRepository, times(1)).save(any(Usuario.class));
        verify(productoRepository, times(1)).findById(1L);
        verify(usuarioRepository, times(1)).findUsuarioByEmail(email);
        verify(usuarioRepository, times(1)).findUsuarioByIdConListaDeseos(usuario.getIdUsuario());
    }
}
