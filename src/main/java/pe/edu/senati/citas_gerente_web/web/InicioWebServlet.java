package pe.edu.senati.citas_gerente_web.web;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import pe.edu.senati.citas_gerente_web.comun.Html;
import pe.edu.senati.citas_gerente_web.comun.Sesion;
import pe.edu.senati.citas_gerente_web.modelo.UsuarioSesion;

@WebServlet("/web/inicio")
public class InicioWebServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp) throws IOException {

        HttpSession sesion = req.getSession(false);

        UsuarioSesion usuario = sesion == null
                ? null
                : (UsuarioSesion) sesion.getAttribute(Sesion.USUARIO);

        String hola = usuario == null
                ? "<p>Todavía no iniciaste sesión. <a href=\"/web/login\">Iniciar sesión</a></p>"
                : "<p>Hola, <b>" + Html.esc(usuario.email())
                + "</b> (rol " + Html.esc(usuario.rol()) + ").</p>";

        Object inicio = getServletContext().getAttribute("inicio");

        AtomicInteger activas = (AtomicInteger)
                getServletContext().getAttribute("sesionesActivas");

        String html = hola
                + "<ul>"
                + "<li><a href=\"/web/servicios\">Servicios</a> (integrante 1)</li>"
                + "<li><a href=\"/web/terapistas\">Terapistas</a> (integrante 2)</li>"
                + "<li><a href=\"/web/clientes\">Clientes</a> (integrante 3)</li>"
                + "<li><a href=\"/web/consultas\">Consultas</a> (integrante 4)</li>"
                + "</ul>"
                + "<table>"
                + "<tr><th>La aplicación arrancó</th><td>"
                + Html.esc(inicio) + "</td></tr>"
                + "<tr><th>Sesiones activas</th><td>"
                + activas + "</td></tr>"
                + "</table>";

        Html.enviar(req, resp, "Módulo Gerente", html);
    }
}