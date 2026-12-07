package pe.edu.senati.citas_gerente_web.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.Set;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import pe.edu.senati.citas_gerente_web.comun.Sesion;
import pe.edu.senati.citas_gerente_web.modelo.UsuarioSesion;

@Configuration
@ControllerAdvice(basePackages = {"pe.edu.senati.citas_gerente_web.web", "pe.edu.senati.citas_gerente_web.comun"})
public class WebMvcConfig implements WebMvcConfigurer {

    private static final Set<String> ROLES = Set.of("GERENTE", "ADMIN");

    @ModelAttribute("usuario")
    public UsuarioSesion usuarioActual(HttpSession session) {
        Object u = session.getAttribute(Sesion.USUARIO);
        return u instanceof UsuarioSesion us ? us : null;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) throws Exception {
                HttpSession sesion = req.getSession(false);
                UsuarioSesion usuario = sesion == null ? null : (UsuarioSesion) sesion.getAttribute(Sesion.USUARIO);
                if (usuario == null) {
                    resp.sendRedirect("/login");
                    return false;
                }
                if (!ROLES.contains(usuario.rol())) {
                    resp.sendError(403, "Tu rol (" + usuario.rol() + ") no puede usar este módulo");
                    return false;
                }
                return true;
            }
        }).addPathPatterns("/", "/servicios/**", "/terapistas/**", "/clientes/**", "/consultas/**", "/hibernate/**");
    }
}
