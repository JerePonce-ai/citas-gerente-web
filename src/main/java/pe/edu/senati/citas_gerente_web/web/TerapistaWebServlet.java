package pe.edu.senati.citas_gerente_web.web;

import java.io.IOException;
import java.time.format.DateTimeParseException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.edu.senati.citas_gerente_web.comun.Html;
import pe.edu.senati.citas_gerente_web.dao.TerapistaDao;
import pe.edu.senati.citas_gerente_web.modelo.Terapista;

/**
 * Páginas de terapistas escritas con out.println (sin Thymeleaf):
 *   GET /web/terapistas                 lista
 *   GET /web/terapistas/editar?id=5     formulario (al guardar: PUT /api/terapistas/5 con fetch)
 */
@WebServlet("/web/terapistas/*")
public class TerapistaWebServlet extends HttpServlet {

    private final TerapistaDao dao;

    public TerapistaWebServlet(TerapistaDao dao) {
        this.dao = dao;
    }

    /** Estilos solo de esta página: etiqueta Activado/Desactivado y el interruptor (switch). */
    private static final String ESTILOS_EXTRA = """
            <style>
              .estado { padding: 3px 10px; border-radius: 12px; font-size: 13px; font-weight: 600; }
              .estado.si { background: #DCFCE7; color: #166534; }
              .estado.no { background: #FEE2E2; color: #991B1B; }
              .switch { position: relative; display: inline-block; width: 50px; height: 26px; vertical-align: middle; margin-top: 6px; }
              .switch input { opacity: 0; width: 0; height: 0; }
              .slider { position: absolute; inset: 0; background: #DC2626; border-radius: 26px; cursor: pointer; transition: .3s; }
              .slider::before { content: ""; position: absolute; width: 20px; height: 20px; left: 3px; top: 3px;
                                background: white; border-radius: 50%; transition: .3s; }
              .switch input:checked + .slider { background: #16A34A; }
              .switch input:checked + .slider::before { transform: translateX(24px); }
              #estado { font-weight: 600; vertical-align: middle; }
            </style>
            """;

    /** true -> etiqueta verde "Activado"; false -> etiqueta roja "Desactivado". */
    private static String etiqueta(Boolean activo) {
        return Boolean.TRUE.equals(activo)
                ? "<span class=\"estado si\">Activado</span>"
                : "<span class=\"estado no\">Desactivado</span>";
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            if ("/editar".equals(req.getPathInfo())) {
                editar(req, resp);
            } else {
                lista(req, resp);
            }
        } catch (NumberFormatException | DateTimeParseException e) {
            Html.enviar(req, resp, "Terapistas", Html.error("Revisa la URL: el número o la fecha no tiene un formato válido"));
        }
    }

    private void lista(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        boolean filtro = "true".equals(req.getParameter("activos"));
        StringBuilder html = new StringBuilder();
        html.append("<form method=\"get\"><label><input type=\"checkbox\" name=\"activos\" value=\"true\""
                + (filtro ? " checked" : "") + "> Solo activos</label><button>Filtrar</button></form>");
        html.append("<table><tr><th>Id</th><th>Nombres</th><th>Apellidos</th><th>DNI</th>"
                + "<th>Teléfono</th><th>Activo</th><th>Acción</th></tr>");
        for (Terapista terapista : dao.listar(filtro)) {
            html.append("<tr><td>" + terapista.getId() + "</td>"
                    + "<td>" + Html.esc(terapista.getNombres()) + "</td>"
                    + "<td>" + Html.esc(terapista.getApellidos()) + "</td>"
                    + "<td>" + Html.esc(terapista.getDni()) + "</td>"
                    + "<td>" + Html.esc(terapista.getTelefono()) + "</td>"
                    + "<td>" + etiqueta(terapista.getActivo()) + "</td>"
                    + "<td><a href=\"/web/terapistas/editar?id=" + terapista.getId() + "\">Editar</a></td>"
                    + "</tr>");
        }
        html.append("</table>");
        Html.enviar(req, resp, "Terapistas", ESTILOS_EXTRA + html.toString());
    }

    /** Formulario con los datos actuales. Al guardar, el JavaScript envía PUT /api/terapistas/{id} con fetch. */
    private void editar(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = Html.id(req);
        Terapista terapista = id == null ? null : dao.buscar(id).orElse(null);
        if (terapista == null) {
            resp.setStatus(404);
            Html.enviar(req, resp, "No encontrado", Html.error("No existe ese registro"));
            return;
        }
        boolean activo = Boolean.TRUE.equals(terapista.getActivo());
        String html = ESTILOS_EXTRA + "<form onsubmit=\"event.preventDefault(); "
                + "api('PUT', '/api/terapistas/" + id + "', datosDe(this), '/web/terapistas?ok')\">"
                + "<label>Teléfono</label><input type=\"text\" name=\"telefono\" value=\""
                + Html.esc(terapista.getTelefono()) + "\">"
                + "<label>Estado</label>"
                + "<label class=\"switch\"><input type=\"checkbox\" name=\"activo\""
                + (activo ? " checked" : "")
                + " onchange=\"document.getElementById('estado').textContent = this.checked ? 'Activado' : 'Desactivado'\">"
                + "<span class=\"slider\"></span></label>"
                + " <span id=\"estado\">" + (activo ? "Activado" : "Desactivado") + "</span>"
                + "<br><button>Guardar</button> <a href=\"/web/terapistas\">Cancelar</a></form>";
        Html.enviar(req, resp, "Editar: " + terapista.getNombres() + " " + terapista.getApellidos(), html);
    }
}