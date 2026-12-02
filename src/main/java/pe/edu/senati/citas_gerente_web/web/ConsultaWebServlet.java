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

@WebServlet("/web/consultas")
public class ConsultaWebServlet extends HttpServlet {

    private final ConsultaDao dao;

    public ConsultaWebServlet(ConsultaDao dao) {
        this.dao = dao;
    }

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp) throws IOException {
        try {
            lista(req, resp);
        } catch (NumberFormatException | DateTimeParseException e) {
            Html.enviar(req, resp, "Consultas",
                Html.error("Revisa el filtro: el número o la fecha no tiene un formato válido"));
        }
    }

    private void lista(HttpServletRequest req,
                       HttpServletResponse resp) throws IOException {

        Long filtro = Html.param(req, "clienteId") == null
                ? null
                : Long.valueOf(Html.param(req, "clienteId"));

        StringBuilder html = new StringBuilder();

        html.append("<form method=\"get\">"
                + "<label>Cliente (id)</label>"
                + "<input type=\"number\" name=\"clienteId\" value=\""
                + Html.esc(filtro) + "\">"
                + "<button>Filtrar</button> "
                + "<a href=\"/web/consultas\">Quitar filtro</a>"
                + "</form>");

        html.append("<table><tr>"
                + "<th>Id</th>"
                + "<th>Cliente</th>"
                + "<th>Gerente (usuario)</th>"
                + "<th>Fecha</th>"
                + "<th>Indicaciones</th>"
                + "</tr>");

        for (ConsultaDTO consulta : dao.listar(filtro)) {
            html.append("<tr><td>" + consulta.id() + "</td>"
                    + "<td>" + Html.esc(consulta.cliente()) + "</td>"
                    + "<td>" + Html.esc(consulta.usuario()) + "</td>"
                    + "<td>" + Html.esc(consulta.fecha()) + "</td>"
                    + "<td>" + Html.esc(consulta.indicaciones()) + "</td>"
                    + "</tr>");
        }

        html.append("</table>");

        Html.enviar(req, resp, "Consultas", html.toString());
    }
}