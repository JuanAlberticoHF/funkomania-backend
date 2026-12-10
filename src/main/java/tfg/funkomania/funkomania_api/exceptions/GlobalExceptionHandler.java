package tfg.funkomania.funkomania_api.exceptions;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.*;
import lombok.extern.slf4j.Slf4j;

/**
 * <p>Manejador global de excepciones controladas de la API de Funkomania.</p>
 *
 * <p>Esta clase captura y maneja las excepciones que ocurren en toda la aplicación, proporcionando respuestas HTTP
 * utilizando el formato ProblemDetail.</p>
 *
 * @author JuanAlbeticoHF
 * @version 1.0.1
 * @since 0.1.0
 */
@RestControllerAdvice
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler {

    /**
     * Maneja la excepción {@code UsuarioAlreadyExistsException} que se lanza cuando se intenta registrar un usuario con un email que ya existe.
     * @param ex Excepción de tipo {@code UsuarioAlreadyExistsException}.
     * @return Un objeto ProblemDetails con el mensaje de error y un código de estado HTTP 409 (Conflict).
     */
    @ExceptionHandler(UsuarioAlreadyExistsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ProblemDetail handleException(UsuarioAlreadyExistsException ex) {
        log.error("Excepción controlada: UsuarioAlreadyExistsException - {}", ex.getMessage());
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problemDetail.setTitle("El usuario ya existe");
        return problemDetail;
    }

    /**
     * Maneja la excepción {@code ProductoNotFoundException} que se lanza cuando no se encuentra un producto en la base de datos.
     * @param ex Excepción de tipo {@code ProductoNotFoundException}.
     * @return Un objeto ProblemDetails con el mensaje de error y un código de estado HTTP 404 (Not Found).
     */
    @ExceptionHandler(ProductoNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ProblemDetail handleException(ProductoNotFoundException ex) {
        log.error("Excepción controlada: ProductoNotFoundException - {}", ex.getMessage());
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setTitle("Producto no encontrado");
        return problemDetail;
    }

    /**
     * Maneja la excepción {@code NullEmailAutenticationException} que se lanza cuando el email de autenticación es nulo.
     * @param ex Excepción de tipo {@code NullEmailAutenticationException}.
     * @return Un objeto ProblemDetails con el mensaje de error y un código de estado HTTP 500 (Internal Server Error).
     */
    @ExceptionHandler(NullEmailAutenticationException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ProblemDetail handleException(NullEmailAutenticationException ex) {
        log.error("Excepción controlada: NullEmailAutenticationException - {}", ex.getMessage());
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
        problemDetail.setTitle("Error en la autenticación: email nulo");
        return problemDetail;
    }

    /**
     * Maneja la excepción {@code UsuarioNotFoundException} que se lanza cuando no se encuentra un usuario en la base de datos.
     * @param ex Excepción de tipo {@code UsuarioNotFoundException}.
     * @return Un objeto ProblemDetails con el mensaje de error y un código de estado HTTP 404 (Not Found).
     */
    @ExceptionHandler(UsuarioNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ProblemDetail handleException(UsuarioNotFoundException ex) {
        log.error("Excepción controlada: UsuarioNotFoundException - {}", ex.getMessage());
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setTitle("Usuario no encontrado");
        return problemDetail;
    }

    /**
     * Maneja la excepción {@code DireccionNotFoundException} que se lanza cuando no se encuentra una direccion en la base de datos.
     * @param ex Excepción de tipo {@code DireccionNotFoundException}.
     * @return Un objeto ProblemDetails con el mensaje de error y un código de estado HTTP 404 (Not Found).
     */
    @ExceptionHandler(DireccionNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ProblemDetail handleException(DireccionNotFoundException ex) {
        log.error("Excepción controlada: DireccionNotFoundException - {}", ex.getMessage());
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setTitle("Direccion no encontrada");
        return problemDetail;
    }

    /**
     * Maneja la excepción {@code ProductoYaEnListaDeseadosException} que se lanza cuando se intenta agregar un
     * producto a la lista de deseados de un usuario y ese producto ya está en la lista.
     * @param ex Excepción de tipo {@code ProductoYaEnListaDeseadosException}.
     * @return Un objeto ProblemDetails con el mensaje de error y un código de estado HTTP 409 (Conflict).
     */
    @ExceptionHandler(ProductoYaEnListaDeseadosException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ProblemDetail handleException(ProductoYaEnListaDeseadosException ex) {
        log.error("Excepción controlada: ProductoYaEnListaDeseadosException - {}", ex.getMessage());
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problemDetail.setTitle("Producto ya en lista de deseados");
        return problemDetail;
    }

    /**
     * Maneja la excepción {@code NotificacionNotFoundException} que se lanza cuando no se encuentra una notificación en la base de datos.
     * @param ex Excepción de tipo {@code NotificacionNotFoundException}.
     * @return Un objeto ProblemDetails con el mensaje de error y un código de estado HTTP 404 (Not Found)
     */
    @ExceptionHandler(NotificacionNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ProblemDetail handleException(NotificacionNotFoundException ex) {
        log.error("Excepción controlada: NotificacionNotFoundException - {}", ex.getMessage());
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setTitle("Notificación no encontrada");
        return problemDetail;
    }

    /**
     * Maneja la excepción {@code NotNotificationOwnerException} que se lanza cuando un usuario intenta acceder o modificar una notificación que no le pertenece.
     * @param ex Excepción de tipo {@code NotNotificationOwnerException}.
     * @return Un objeto ProblemDetails con el mensaje de error y un código de estado HTTP 409 (CONFLICT).
     */
    @ExceptionHandler(NotNotificationOwnerException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ProblemDetail handleException(NotNotificationOwnerException ex) {
        log.error("Excepción controlada: NotNotificationOwnerException - {}", ex.getMessage());
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problemDetail.setTitle("No eres el propietario de esta notificación");
        return problemDetail;
    }

    /**
     * Maneja la excepción {@code NotificacionYaLeidaException} que se lanza cuando la notificación ya ha sido leída.
     * @param ex Excepción de tipo {@code NotificacionYaLeidaException}.
     * @return Un objeto ProblemDetails con el mensaje de error y un código de estado HTTP 409 (CONFLICT).
     */
    @ExceptionHandler(NotificacionYaLeidaException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ProblemDetail handleException(NotificacionYaLeidaException ex) {
        log.error("Excepción controlada: NotificacionYaLeidaException - {}", ex.getMessage());
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problemDetail.setTitle("La notificación ya ha sido leída");
        return problemDetail;
    }

    /**
     * Maneja la excepción {@code CategoriaNotFoundException} que se lanza cuando no se encuentra una categoria en la base de datos.
     * @param ex Excepción de tipo {@code CategoriaNotFoundException}.
     * @return Un objeto ProblemDetails con el mensaje de error y un código de estado HTTP 404 (Not Found)
     */
    @ExceptionHandler(CategoriaNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ProblemDetail handleException(CategoriaNotFoundException ex) {
        log.error("Excepción controlada: CategoriaNotFoundException - {}", ex.getMessage());
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setTitle("Categoría no encontrada");
        return problemDetail;
    }

    /**
     * Maneja la excepción {@code CategoriaConProductosException} que se lanza cuando se intenta eliminar una categoría que tiene productos asociados.
     * @param ex Excepción de tipo {@code CategoriaConProductosException}.
     * @return Un objeto ProblemDetails con el mensaje de error y un código de estado HTTP 409 (CONFLICT).
     */
    @ExceptionHandler(CategoriaConProductosException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ProblemDetail handleException(CategoriaConProductosException ex) {
        log.error("Excepción controlada: CategoriaConProductosException - {}", ex.getMessage());
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problemDetail.setTitle("No se puede eliminar la categoría porque tiene productos asociados");
        return problemDetail;
    }

    /**
     * Maneja la excepción {@code ProductoNoEliminadoException} que se lanza cuando se intenta eliminar un producto que no se puede eliminar por alguna razón.
     * @param ex Excepción de tipo {@code ProductoNoEliminadoException}.
     * @return Un objeto ProblemDetails con el mensaje de error y un código de estado HTTP 409 (CONFLICT).
     */
    @ExceptionHandler(ProductoNoEliminadoException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ProblemDetail handleException(ProductoNoEliminadoException ex) {
        log.error("Excepción controlada: ProductoNoEliminadoException - {}", ex.getMessage());
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problemDetail.setTitle("No se pudo eliminar el producto");
        return problemDetail;
    }

    /**
     * Maneja la excepción {@code CarritoNotFoundException} que se lanza cuando no se encuentra el carrito del usuario creado en la base de datos.
     * @param ex Excepción de tipo {@code CarritoNotFoundException}.
     * @return Un objeto ProblemDetails con el mensaje de error y un código de estado HTTP 404 (NOT_FOUND).
     */
    @ExceptionHandler(CarritoNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ProblemDetail handleException(CarritoNotFoundException ex) {
        log.error("Excepción controlada: CarritoNotFoundException - {}", ex.getMessage());
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setTitle("Carrito del usuario no existe.");
        return problemDetail;
    }

    /**
     * Maneja la excepción {@code ProductoNotFoundInCarritoException} que se lanza cuando no se encuentra un producto en el carrito del usuario.
     * @param ex Excepción de tipo {@code ProductoNotFoundInCarritoException}.
     * @return Un objeto ProblemDetails con el mensaje de error y un código de estado HTTP 404 (NOT_FOUND).
     */
    @ExceptionHandler(ProductoNotFoundInCarritoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ProblemDetail handleException(ProductoNotFoundInCarritoException ex) {
        log.error("Excepción controlada: ProductoNotFoundInCarritoException - {}", ex.getMessage());
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setTitle("Producto no encontrado en el carrito del usuario.");
        return problemDetail;
    }

    /**
     * Maneja la excepción {@code PedidoNotFoundException} que se lanza cuando no se encuentra un pedido concreto del usuario.
     * @param ex Excepción de tipo {@code PedidoNotFoundException}.
     * @return Un objeto ProblemDetails con el mensaje de error y un código de estado HTTP 404 (NOT_FOUND).
     */
    @ExceptionHandler(PedidoNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ProblemDetail handleException(PedidoNotFoundException ex) {
        log.error("Excepción controlada: PedidoNotFoundException - {}", ex.getMessage());
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setTitle("Pedido no encontrado para el usuario.");
        return problemDetail;
    }

    /**
     * Maneja la excepción {@code CarritoVacioException} que se lanza cuando el usuario intenta realizar un pedido con el carrito vacío.
     * @param ex Excepción de tipo {@code CarritoVacioException}.
     * @return Un objeto ProblemDetails con el mensaje de error y un código de estado HTTP 409 (CONFLICT).
     */
    @ExceptionHandler(CarritoVacioException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ProblemDetail handleException(CarritoVacioException ex) {
        log.error("Excepción controlada: CarritoVacioException - {}", ex.getMessage());
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problemDetail.setTitle("No se puede realizar el pedido porque el carrito está vacío.");
        return problemDetail;
    }

    /**
     * Maneja la excepción {@code MetodoPagoNotFoundException} que se lanza cuando no se encuentra un metodo de pago concreto del usuario.
     * @param ex Excepción de tipo {@code MetodoPagoNotFoundException}.
     * @return Un objeto ProblemDetails con el mensaje de error y un código de estado HTTP 404 (NOT_FOUND).
     */
    @ExceptionHandler(MetodoPagoNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ProblemDetail handleException(MetodoPagoNotFoundException ex) {
        log.error("Excepción controlada: MetodoPagoNotFoundException - {}", ex.getMessage());
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setTitle("Metodo de pago no encontrado para el usuario.");
        return problemDetail;
    }

    /**
     * Maneja la excepción {@code DetallePedidoNotFoundException} que se lanza cuando no se encuentra un detalle de pedido concreto del usuario.
     * @param ex Excepción de tipo {@code DetallePedidoNotFoundException}.
     * @return Un objeto ProblemDetails con el mensaje de error y un código de estado HTTP 404 (NOT_FOUND).
     */
    @ExceptionHandler(DetallePedidoNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ProblemDetail handleException(DetallePedidoNotFoundException ex) {
        log.error("Excepción controlada: DetallePedidoNotFoundException - {}", ex.getMessage());
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setTitle("Detalle de pedido no encontrado para el usuario.");
        return problemDetail;
    }

    /**
     * Maneja la excepción {@code InsufficientStockException} que se lanza cuando el admin intenta realizar un pedido con un producto que no tiene suficiente stock.
     * @param ex Excepción de tipo {@code InsufficientStockException}.
     * @return Un objeto ProblemDetails con el mensaje de error y un código de estado HTTP 409 (CONFLICT).
     */
    @ExceptionHandler(InsufficientStockException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ProblemDetail handleException(InsufficientStockException ex) {
        log.error("Excepción controlada: InsufficientStockException - {}", ex.getMessage());
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problemDetail.setTitle("No se puede realizar el pedido porque no hay suficiente stock del producto.");
        return problemDetail;
    }

    /**
     * Maneja la excepción {@code CancelacionPedidoException} que se lanza cuando el usuario intenta cancelar un pedido que no se puede cancelar.
     * @param ex Excepción de tipo {@code CancelacionPedidoException}.
     * @return Un objeto ProblemDetails con el mensaje de error y un código de estado HTTP 409 (Conflict).
     */
    @ExceptionHandler(CancelacionPedidoException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ProblemDetail handleException(CancelacionPedidoException ex) {
        log.error("Excepción controlada: CancelacionPedidoException - {}", ex.getMessage());
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problemDetail.setTitle("No se puede cancelar el pedido");
        return problemDetail;
    }

    /**
     * Maneja la excepción {@code AutenticacionFallidaException} que se lanza cuando el usuario intenta autenticarse con credenciales incorrectas.
     * @param ex Excepción de tipo {@code AutenticacionFallidaException}.
     * @return Un objeto ProblemDetails con el mensaje de error y un código de estado HTTP 403 (FORBIDDEN).
     */
    @ExceptionHandler(AutenticacionFallidaException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ProblemDetail handleException(AutenticacionFallidaException ex) {
        log.error("Excepción controlada: AutenticacionFallidaException - {}", ex.getMessage());
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, ex.getMessage());
        problemDetail.setTitle("No se pudo autenticar el usuario");
        return problemDetail;
    }
}
