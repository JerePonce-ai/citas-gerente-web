package pe.edu.senati.citas_gerente_web.servlet;

import java.time.LocalDate;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.dao.DataIntegrityViolationException;
import pe.edu.senati.citas_gerente_web.comun.Json;
import pe.edu.senati.citas_gerente_web.dao.ConsultaDao;
import pe.edu.senati.citas_gerente_web.modelo.Consulta;

/**
 * Servlet de consultas:
 * GET  /api/consultas?clienteId=...
 * GET  /api/consultas/{id}
 * POST /api/consultas
 */
@WebServlet("/api/consultas/*")
public class ConsultaServlet extends HttpServlet {

    private final ConsultaDao dao;
    private final Json json;

    public ConsultaServlet(ConsultaDao dao, Json json) {
        this.dao = dao;
        this.json = json;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
        try {
            Long id = json.idDeRuta(req);
            if (id == null) {
                String clienteIdTexto = req.getParameter("clienteId");
                Long filtro = clienteIdTexto == null ? null : Long.valueOf(clienteIdTexto);
                json.enviar(resp, 200, dao.listar(filtro));
                return;
            }
            dao.buscar(id).ifPresentOrElse(
                consulta -> json.enviar(resp, 200, consulta),
                () -> json.error(resp, 404, "No existe la consulta " + id));
        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) {
        try {
            Consulta consulta = json.leer(req, Consulta.class);
            validar(consulta);
            json.enviar(resp, 201, dao.crear(consulta));
        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        } catch (DataIntegrityViolationException e) {
            json.error(resp, 409, "No se pudo guardar: un dato ya existe o un id no existe");
        }
    }

    /** Con Servlets las validaciones se escriben a mano. */
    private void validar(Consulta consulta) {
        if (consulta.getClienteId() == null) {
            throw new IllegalArgumentException("Falta el campo Cliente");
        }
        if (consulta.getUsuarioId() == null) {
            throw new IllegalArgumentException("Falta el campo Gerente (usuario)");
        }
        if (consulta.getFecha() == null) {
            throw new IllegalArgumentException("Falta el campo Fecha");
        }
        if (consulta.getFecha().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Fecha: no puede ser futura");
        }
        if (consulta.getIndicaciones() == null || consulta.getIndicaciones().isBlank()) {
            throw new IllegalArgumentException("Falta el campo Indicaciones");
        }
        if (consulta.getIndicaciones().length() > 500) {
            throw new IllegalArgumentException("Indicaciones: máximo 500 caracteres");
        }
    }
}