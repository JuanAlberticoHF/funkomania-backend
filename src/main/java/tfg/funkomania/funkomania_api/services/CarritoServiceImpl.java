package tfg.funkomania.funkomania_api.services;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import tfg.funkomania.funkomania_api.dtos.carrito_dtos.VistaCarritoTotalesContenidoDTOId;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.*;
import tfg.funkomania.funkomania_api.persistence.entities.*;
import tfg.funkomania.funkomania_api.persistence.repositories.*;
import tfg.funkomania.funkomania_api.utils.ServiceUtils;

/**
 * <p>Servicio para gestionar el carrito de compras de un usuario en la aplicación.</p>
 * <p>Esta clase implementa la interfaz {@link CarritoService}.</p>
 *
 * @author JuanAlbeticoHF
 * @version 1.1.0
 * @since 0.7.0
 */
@Service
@Slf4j
public class CarritoServiceImpl implements CarritoService {

    /** Repositorio de operaciones para la entidad Carrito */
    private final ICarritoRepository carritoRepository;

    /** Repositorio de operaciones para la entidad DetalleCarrito */
    private final IDetalleCarritoRepository detalleCarritoRepository;

    /** Repositorio para obtener al producto */
    private final IProductoRepository productoRepository;

    /** EntityManager para forzar operaciones y vaciar el contexto */
    private final EntityManager entityManager;

    /** Utilidad para obtener el usuario autenticado */
    private final ServiceUtils serviceUtils;

    public CarritoServiceImpl(ICarritoRepository carritoRepository,
                              IDetalleCarritoRepository detalleCarritoRepository,
                              IProductoRepository productoRepository,
                              EntityManager entityManager,
                              ServiceUtils serviceUtils) {
        this.carritoRepository = carritoRepository;
        this.detalleCarritoRepository = detalleCarritoRepository;
        this.productoRepository = productoRepository;
        this.entityManager = entityManager;
        this.serviceUtils = serviceUtils;
    }

    @Transactional
    @Override
    public VistaCarritoTotalesContenidoDTOId obtenerCarritoCompletoUsuario() {
        log.info("Obteniendo carrito completo del usuario.");
        // Obtenemos usuario autenticado desde el contexto de seguridad de Spring Security
        Usuario usuario = serviceUtils.obtenerUsuarioAutenticado();

        // Comprobamos que el usuario tenga un carrito creado
        Carrito carritoUsuario = usuario.getCarrito();

        if (carritoUsuario == null) {
            usuario = serviceUtils.crearCarritoParaUsuario(usuario);
            carritoUsuario = usuario.getCarrito();
        }
        // Devolvemos el carrito completo del usuario
        return serviceUtils.obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito());
    }

    @Transactional
    @Override
    public VistaCarritoTotalesContenidoDTOId agregarProductoAlCarrito(Long idProducto, Integer cantidad) {
        log.info("Agregando producto con ID: {} al carrito.", idProducto);
        // Comprobamos primero que el producto exista
        Producto producto = productoRepository.findById(idProducto).orElseThrow(() -> new ProductoNotFoundException(
                "Producto deseado no encontrado"));

        // Si la cantidad es nula se añade uno por defecto
        if (cantidad == null) cantidad = 1;

        // Obtenemos usuario autenticado desde el contexto de seguridad de Spring Security
        Usuario usuario = serviceUtils.obtenerUsuarioAutenticado();

        // Comprobamos que el usuario tenga un carrito creado
        Carrito carritoUsuario = usuario.getCarrito();

        if (carritoUsuario == null) {
            usuario = serviceUtils.crearCarritoParaUsuario(usuario);
            carritoUsuario = usuario.getCarrito();
        }

        // Comprobamos si el producto ya existe en el carrito del usuario y lo obtenemos, si no existe, lo creamos
        DetalleCarrito detalleCarrito = detalleCarritoRepository.findById(
                new DetalleCarritoId(carritoUsuario.getIdCarrito(), idProducto)).orElse(null);

        // Si el detalle del carrito no existe, lo creamos
        if (detalleCarrito == null) {
            // Creamos nuevo detalle del carrito
            detalleCarritoRepository.agregarProductoAlCarrito(usuario.getIdUsuario(), producto.getId(), cantidad);
        } else {
            // Si el detalle del carrito ya existe, actualizamos la cantidad sumando la nueva cantidad a la existente
            Integer nuevaCantidad = detalleCarrito.getCantidad() + cantidad;

            // Establecemos la nueva cantidad al producto.
            detalleCarrito.setCantidad(nuevaCantidad);

            // Guardamos el detalle del carrito actualizado
            detalleCarritoRepository.save(detalleCarrito);
        }

        // Actualizamos la última fecha de modificación
        carritoRepository.updateFechaActualizacionByIdCarrito(carritoUsuario.getIdCarrito());

        // Forzamos la ejecución de las operaciones pendientes en la base de datos para asegurar que los datos estén actualizados antes de obtener el carrito completo
        entityManager.flush();
        // Limpiamos el contexto de persistencia para evitar que se devuelvan datos obsoletos en la consulta del carrito completo.
        entityManager.clear();

        // Devolvemos el carrito completo del usuario con el producto actualizado
        return serviceUtils.obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito());
    }

    @Transactional
    @Override
    public VistaCarritoTotalesContenidoDTOId actualizarCantidadProducto(Long idProducto, Integer cantidad) {
        log.info("Actualizando cantidad del producto con ID: {} en el carrito.", idProducto);
        // Comprobamos primero que el producto exista
        Producto producto = productoRepository.findById(idProducto).orElseThrow(() -> new ProductoNotFoundException(
                "Producto deseado no encontrado"));

        // Obtenemos usuario autenticado desde el contexto de seguridad de Spring Security
        Usuario usuario = serviceUtils.obtenerUsuarioAutenticado();

        // Comprobamos que el usuario tenga un carrito creado
        Carrito carritoUsuario = usuario.getCarrito();

        if (carritoUsuario == null) throw new CarritoNotFoundException("Carrito no encontrado");

        // Comprobamos si el producto ya existe en el carrito del usuario y lo obtenemos
        DetalleCarrito detalleCarrito = detalleCarritoRepository.findById(
                new DetalleCarritoId(carritoUsuario.getIdCarrito(), idProducto)
                ).orElseThrow(() -> new ProductoNotFoundInCarritoException(
                        "El producto con id " + idProducto + " no se encuentra en el carrito del usuario"));

        // Si la cantidad a actualizar es mayor o igual que el stock que existe, no se actualiza el carrito.
        if (producto.getStock() >= cantidad) {
            // Establecemos la nueva cantidad al producto.
            detalleCarrito.setCantidad(cantidad);

            // Guardamos el detalle del carrito actualizado
            detalleCarritoRepository.save(detalleCarrito);

            // Actualizamos la última fecha de modificación
            carritoRepository.updateFechaActualizacionByIdCarrito(carritoUsuario.getIdCarrito());

            // Forzamos la ejecución de las operaciones pendientes en la base de datos para asegurar que los datos estén actualizados antes de obtener el carrito completo
            entityManager.flush();
            // Limpiamos el contexto de persistencia para evitar que se devuelvan datos obsoletos en la consulta del carrito completo.
            entityManager.clear();
        }

        // Devolvemos el carrito completo del usuario con el producto actualizado o sin actualizar
        return serviceUtils.obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito());
    }

    @Transactional
    @Override
    public VistaCarritoTotalesContenidoDTOId eliminarProductoDelCarrito(Long idProducto) {
        log.info("Eliminando producto con ID: {} del carrito.", idProducto);
        // Comprobamos primero que el producto exista
        productoRepository.findById(idProducto)
                .orElseThrow(() -> new ProductoNotFoundException("Producto deseado no encontrado"));

        // Obtenemos usuario autenticado desde el contexto de seguridad de Spring Security
        Usuario usuario = serviceUtils.obtenerUsuarioAutenticado();

        // Comprobamos que el usuario tenga un carrito creado
        Carrito carritoUsuario = usuario.getCarrito();

        if (carritoUsuario == null) throw new CarritoNotFoundException("Carrito no encontrado");

        // Comprobamos si el producto ya existe en el carrito del usuario y lo obtenemos
        // Construimos el identificador del detalle del carrito.
        DetalleCarritoId detalleCarritoId = new DetalleCarritoId(carritoUsuario.getIdCarrito(), idProducto);

        // Si el detalle del carrito no existe, lanzamos excepción
        DetalleCarrito detalleCarrito = detalleCarritoRepository.findById(detalleCarritoId)
                .orElseThrow(() -> new ProductoNotFoundInCarritoException(
                "El producto con id " + idProducto + " no se encuentra en el carrito del usuario"));

        // Eliminamos el detalle del carrito
        detalleCarritoRepository.delete(detalleCarrito);

        // Actualizamos la última fecha de modificación
        carritoRepository.updateFechaActualizacionByIdCarrito(carritoUsuario.getIdCarrito());

        // Forzamos la ejecución de las operaciones pendientes en la base de datos para asegurar que los datos estén actualizados antes de obtener el carrito completo
        entityManager.flush();
        // Limpiamos el contexto de persistencia para evitar que se devuelvan datos obsoletos en la consulta del carrito completo.
        entityManager.clear();

        // Devolvemos la información actualizada del carrito del usuario sin el producto eliminado
        return serviceUtils.obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito());
    }

    @Transactional
    @Override
    public VistaCarritoTotalesContenidoDTOId vaciarCarrito() {
        log.info("Vaciando carrito de compras del usuario.");
        // Obtenemos usuario autenticado desde el contexto de seguridad de Spring Security
        Usuario usuario = serviceUtils.obtenerUsuarioAutenticado();

        // Comprobamos que el usuario tenga un carrito creado
        Carrito carritoUsuario = usuario.getCarrito();

        if (carritoUsuario == null) throw new CarritoNotFoundException("Carrito no encontrado");

        // Eliminamos todos los elementos del carrito
        detalleCarritoRepository.deleteDetalleCarritosByCarrito(carritoUsuario);

        // Actualizamos la última fecha de modificación
        carritoRepository.updateFechaActualizacionByIdCarrito(carritoUsuario.getIdCarrito());

        // Forzamos la ejecución de las operaciones pendientes en la base de datos para asegurar que los datos estén actualizados antes de obtener el carrito completo
        entityManager.flush();
        // Limpiamos el contexto de persistencia para evitar que se devuelvan datos obsoletos en la consulta del carrito completo.
        entityManager.clear();

        // Devolvemos la información actualizada del carrito del usuario sin productos
        return serviceUtils.obtenerCarritoCompletoDelUsuario(usuario.getIdUsuario(), carritoUsuario.getIdCarrito());
    }
}
