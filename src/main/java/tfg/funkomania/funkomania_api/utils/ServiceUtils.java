package tfg.funkomania.funkomania_api.utils;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.NullEmailAutenticationException;
import tfg.funkomania.funkomania_api.exceptions.custom_exceptions.UsuarioNotFoundException;
import tfg.funkomania.funkomania_api.persistence.entities.Usuario;
import tfg.funkomania.funkomania_api.persistence.entities.VistaProductosCatalogo;
import tfg.funkomania.funkomania_api.persistence.repositories.IUsuarioRepository;
import tfg.funkomania.funkomania_api.persistence.specifications.VistaProductosCatalogoSpecification;

/**
 * Clase de utilidad que proporciona métodos y funcionalidades auxiliares para los servicios de la aplicación.
 *
 * @author JuanAlberticoHF
 * @version 1.2.0
 * @since 1.1.0
 */

@Component
public class ServiceUtils {

    /** Repositorio para acceder a la información de los usuarios. */
    private final IUsuarioRepository usuarioRepository;

    public ServiceUtils(IUsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Metodo auxiliar para obtener el usuario autenticado.
     * @return El usuario autenticado.
     * @throws NullEmailAutenticationException Si el email obtenido del contexto de seguridad es nulo.
     * @throws UsuarioNotFoundException Si no se encuentra un usuario con el email obtenido
     */
    public Usuario obtenerUsuarioAutenticado(){
        // Obtenemos el email del usuario autenticado desde el contexto de seguridad de Spring Security
        final String email = SecurityContextHolder.getContext().getAuthentication().getName();

        // Validamos que el email no sea nulo antes de continuar
        if (email == null) throw new NullEmailAutenticationException(
                "El email obtenido es nulo por problemas de autenticación, no se puede obtener las direcciones");

        // Devolvemos al usuario autenticado
        return usuarioRepository.findUsuarioByEmail(email)
                .orElseThrow(() -> new UsuarioNotFoundException(
                        "No se encontró un usuario con el email del usuario autenticado: " + email));
    }

    /**
     * Metodo auxiliar de ProductoService para construir una especificación combinando los filtros proporcionados para buscar productos en la vista del catálogo.
     * @param search El término de búsqueda para filtrar los productos por nombre o descripción.
     * @param idCategoria El ID de la categoría para filtrar los productos por categoría.
     * @param precioMin El precio mínimo para filtrar los productos por rango de precio.
     * @param precioMax El precio máximo para filtrar los productos por rango de precio.
     * @param oferta Un booleano para filtrar los productos que están en oferta.
     * @return Una especificación que combina los filtros proporcionados para buscar productos en la vista del catálogo.
     */
    public static Specification<VistaProductosCatalogo> getVistaProductosCatalogoSpecifications(
            String search, Long idCategoria, Double precioMin, Double precioMax, Boolean oferta) {

        // Inicializar la especificación como null para construirla dinámicamente
        Specification<VistaProductosCatalogo> spec = null;

        // Agregar filtros a la especificación según los parámetros de búsqueda
        // - Si se proporciona un término de búsqueda, filtrar por nombre.
        if (search != null && !search.isEmpty()) {
            spec = VistaProductosCatalogoSpecification.busquedaContiene(search);
        }
        // - Si se proporciona un ID de categoría, filtrar por categoría.
        if (idCategoria != null) {
            spec = (spec == null) ? VistaProductosCatalogoSpecification.idCategoriaIgual(idCategoria)
                    : spec.and(VistaProductosCatalogoSpecification.idCategoriaIgual(idCategoria));
        }
        // - Si se proporciona un precio mínimo, filtrar por productos con precio final con IVA mayor o igual al mínimo.
        if (precioMin != null) {
            spec = (spec == null) ? VistaProductosCatalogoSpecification.precioMayorOIgualQue(precioMin)
                    : spec.and(VistaProductosCatalogoSpecification.precioMayorOIgualQue(precioMin));
        }
        // - Si se proporciona un precio máximo, filtrar por productos con precio final con IVA menor o igual al máximo.
        if (precioMax != null) {
            spec = (spec == null) ? VistaProductosCatalogoSpecification.precioMenorOIgualQue(precioMax)
                    : spec.and(VistaProductosCatalogoSpecification.precioMenorOIgualQue(precioMax));
        }
        // - Si se proporciona un valor para oferta, filtrar por productos que estén en oferta o no según el valor booleano.
        if (oferta != null) {
            spec = (spec == null) ? VistaProductosCatalogoSpecification.estaEnOferta(oferta)
                    : spec.and(VistaProductosCatalogoSpecification.estaEnOferta(oferta));
        }

        return spec;
    }
}
