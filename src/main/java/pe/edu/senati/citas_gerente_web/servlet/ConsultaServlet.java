package pe.edu.senati.citas_gerente_web.servlet;

import java.time.LocalDate;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.dao.DataIntegrityViolationException;

import pe.edu.senati.citas_gerente_web.comun.Json;
import pe.edu.senati.citas_gerente_web.dao.ConsultaDao;
import pe.edu.senati.citas_gerente_web.dao.ConsultaRechazadaException;
import pe.edu.senati.citas_gerente_web.dto.ConsultaNuevaDTO;

@WebServlet("/api/consultas/*")
public class ConsultaServlet extends HttpServlet {

    private final ConsultaDao dao;
    private final Json json;

    public ConsultaServlet(ConsultaDao dao, Json json) {
        this.dao = dao;
        this.json = json;
    }

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp) {
        try {

            if ("/sesiones".equals(req.getPathInfo())) {
                json.enviar(resp, 200, dao.reporte());
                return;
            }

            Long id = json.idDeRuta(req);

            if (id == null) {

                Long filtro = req.getParameter("clienteId") == null
                        ? null
                        : Long.valueOf(req.getParameter("clienteId"));

                json.enviar(resp, 200, dao.listar(filtro));
                return;
            }

            dao.buscar(id).ifPresentOrElse(
                consulta -> json.enviar(resp, 200, consulta),
                () -> json.error(resp, 404,
                        "No existe la consulta " + id)
            );

        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp) {
        try {

            ConsultaNuevaDTO datos =
                    json.leer(req, ConsultaNuevaDTO.class);

            validar(datos);

            json.enviar(resp, 201, dao.crear(datos));

        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());

        } catch (ConsultaRechazadaException e) {
            json.error(resp, e.getEstado(), e.getMessage());

        } catch (DataIntegrityViolationException e) {
            json.error(resp, 409,
                    "No se pudo guardar: un dato ya existe");
        }
    }

    private void validar(ConsultaNuevaDTO datos) {

        if (datos.clienteId() == null) {
            throw new IllegalArgumentException(
                    "Falta el campo Cliente");
        }

        if (datos.usuarioId() == null) {
            throw new IllegalArgumentException(
                    "Falta el campo Gerente (usuario)");
        }

        if (datos.fecha() == null) {
            throw new IllegalArgumentException(
                    "Falta el campo Fecha");
        }

        if (datos.fecha().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Fecha: no puede ser futura");
        }

        if (datos.indicaciones() == null
                || datos.indicaciones().isBlank()) {
            throw new IllegalArgumentException(
                    "Falta el campo Indicaciones");
        }

        if (datos.indicaciones().length() > 500) {
            throw new IllegalArgumentException(
                    "Indicaciones: máximo 500 caracteres");
        }
    }
}