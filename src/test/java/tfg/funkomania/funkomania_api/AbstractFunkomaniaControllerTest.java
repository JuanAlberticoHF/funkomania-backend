package tfg.funkomania.funkomania_api;

import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tfg.funkomania.funkomania_api.config.SecurityConfig;
import tfg.funkomania.funkomania_api.exceptions.security.CustomAccessDeniedHandler;
import tfg.funkomania.funkomania_api.exceptions.security.CustomAuthenticationEntryPoint;
import tfg.funkomania.funkomania_api.services.InMemoryTokenBlackListService;
import tfg.funkomania.funkomania_api.services.UserDetailServiceImpl;
import tfg.funkomania.funkomania_api.utils.JwtUtils;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;

/**
 * Clase base para pruebas unitarias de controladores REST que requieren mocks de seguridad y JWT.
 *
 * @author JuanAlbeticoHF
 * @version 1.0.0
 * @since 1.1.0
 */
@WebMvcTest
@Import(SecurityConfig.class)
public abstract class AbstractFunkomaniaControllerTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    // 1. Exigidos por SecurityConfig y JwtAuthorizationFilter
    @MockitoBean
    protected JwtUtils jwtUtils;

    @MockitoBean
    protected InMemoryTokenBlackListService tokenBlackListService;

    // 2. Exigido por JwtAuthorizationFilter y el bean authenticationProvider() de SecurityConfig
    @MockitoBean
    protected UserDetailServiceImpl userDetailService;

    // 3. Exigidos por el constructor de SecurityConfig para manejar errores 401 y 403
    @MockitoBean
    protected CustomAuthenticationEntryPoint authenticationEntryPoint;

    @MockitoBean
    protected CustomAccessDeniedHandler accessDeniedHandler;

    /**
     * Configura el comportamiento de los mocks de seguridad antes de ejecutar cada test.
     *
     * <p><strong>¿Por qué es necesario este metodo?</strong><br>
     * Al ser {@code authenticationEntryPoint} y {@code accessDeniedHandler} mocks de Mockito, sus métodos
     * {@code commence()} y {@code handle()} no ejecutan ninguna acción por defecto. Si no modifican la
     * respuesta HTTP ({@link HttpServletResponse}), Spring devolvería erróneamente un estado {@code 200 OK}
     * aunque Spring Security haya bloqueado la petición.</p>
     *
     * <p>Mediante {@code doAnswer}, interceptamos la llamada de Spring Security y forzamos a que se escriba
     * el código de estado HTTP correspondiente ({@code 401} o {@code 403}) en la respuesta simulada.</p>
     *
     * @throws Exception Si ocurre algún error al configurar los stubs de seguridad.
     */
    @BeforeEach
    void configureSecurityMocks() throws Exception {
        // Simula el rechazo por falta de autenticación (Usuario anónimo -> 401 Unauthorized)
        doAnswer(invocation -> {
            // El segundo argumento (índice 1) de commence(request, response, authException) es el HttpServletResponse
            HttpServletResponse response = invocation.getArgument(1);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return null;
        }).when(authenticationEntryPoint).commence(any(), any(), any());

        // Simula el rechazo por falta de privilegios/rol (Ej. CLIENTE accediendo a ruta ADMIN -> 403 Forbidden)
        doAnswer(invocation -> {
            // El segundo argumento (índice 1) de handle(request, response, accessDeniedException) es el HttpServletResponse
            HttpServletResponse response = invocation.getArgument(1);
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }).when(accessDeniedHandler).handle(any(), any(), any());
    }
}