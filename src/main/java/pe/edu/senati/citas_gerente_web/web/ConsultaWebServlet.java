package pe.edu.senati.citas_gerente_web.web;

import java.io.IOException;
import java.time.format.DateTimeParseException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.edu.senati.citas_gerente_web.comun.Html;
import pe.edu.senati.citas_gerente_web.dao.ConsultaDao;
import pe.edu.senati.citas_gerente_web.dto.ConsultaDTO;
import pe.edu.senati.citas_gerente_web.dto.ReporteDTO;

/**
 * Páginas de consultas escritas con out.println (sin Thymeleaf):
 *   GET /web/consultas?clienteId=...   lista con filtro (clase 3: con el DTO)
 *   GET /web/consultas/reporte         reto 3: el reporte con SQL nativo
 */
@WebServlet("/web/consultas/*") // reto 3: también /reporte
public class ConsultaWebServlet extends HttpServlet {

    private final ConsultaDao dao;

    public ConsultaWebServlet(ConsultaDao dao) {
        this.dao = dao;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            if ("/reporte".equals(req.getPathInfo())) {
                reporte(req, resp);
            } else {
                lista(req, resp);
            }
        } catch (NumberFormatException | DateTimeParseException e) {
            Html.enviar(req, resp, "Consultas", Html.error("Revisa el filtro: el número o la fecha no tiene un formato válido"));
        }
    }

    /** Clase 3: el DAO devuelve ConsultaDTO, con nombres en lugar de ids. Solo cambian los getters:
     *  consulta.cliente() en vez de consulta.getClienteId(). */
    private void lista(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long filtro = Html.param(req, "clienteId") == null ? null : Long.valueOf(Html.param(req, "clienteId"));
        StringBuilder html = new StringBuilder();
        html.append("<form method=\"get\"><label>Cliente (id)</label><input type=\"number\" name=\"clienteId\" value=\""
                + Html.esc(filtro) + "\"><button>Filtrar</button> <a href=\"/web/consultas\">Quitar filtro</a></form>");
        html.append("<p><a class=\"boton\" href=\"/web/consultas/reporte\">Ver reporte: sesiones sugeridas por servicio</a></p>");
        html.append("<table><tr><th>Id</th><th>Fecha</th><th>Indicaciones</th><th>Cliente</th><th>Registró</th></tr>");
        for (ConsultaDTO consulta : dao.listar(filtro)) {
            html.append("<tr><td>" + consulta.id() + "</td>"
                    + "<td>" + Html.esc(consulta.fecha()) + "</td>"
                    + "<td>" + Html.esc(consulta.indicaciones()) + "</td>"
                    + "<td>" + Html.esc(consulta.cliente()) + "</td>"
                    + "<td>" + Html.esc(consulta.usuario()) + "</td>"
                    + "</tr>");
        }
        html.append("</table>");
        Html.enviar(req, resp, "Consultas", html.toString());
    }

    /** El mismo SQL nativo que usa ConsultaDao.reporte(), para mostrarlo en la página. */
    private static final String SQL_REPORTE = """
            SELECT s.titulo, COUNT(*), SUM(cs.sesiones)
            FROM consulta_servicios cs
            JOIN servicios s ON s.id = cs.servicio_id
            GROUP BY s.titulo
            ORDER BY 3 DESC
            """;

    /** Reto 3 GET /web/consultas/reporte: el reporte hecho con SQL nativo (createNativeQuery), en una tabla. */
    private void reporte(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        StringBuilder html = new StringBuilder("<table><tr><th>Nombre</th><th>Consultas</th><th>Sesiones</th></tr>");
        for (ReporteDTO fila : dao.reporte()) {
            html.append("<tr><td>" + Html.esc(fila.nombre()) + "</td><td>" + fila.cantidad() + "</td>"
                    + "<td>" + Html.esc(fila.total()) + "</td>" + "</tr>");
        }
        html.append("</table>");
        html.append("<h2>El SQL nativo</h2><pre>" + Html.esc(SQL_REPORTE) + "</pre>");
        html.append(" <a class=\"boton\" href=\"/web/consultas\">Volver</a>");
        Html.enviar(req, resp, "Sesiones sugeridas por servicio", html.toString());
    }
}