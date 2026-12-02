package pe.edu.senati.citas_gerente_web.servlet;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import pe.edu.senati.citas_gerente_web.comun.Json;
import pe.edu.senati.citas_gerente_web.dao.ClienteDao;
import pe.edu.senati.citas_gerente_web.dto.AntecedenteDTO;

@WebServlet("/api/antecedentes/*")
public class AntecedenteServlet extends HttpServlet {

    private final ClienteDao dao;
    private final Json json;

    public AntecedenteServlet(ClienteDao dao, Json json) {
        this.dao = dao;
        this.json = json;
    }

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp) {

        String ruta = req.getPathInfo();

        try {

            // Demostracion del problema N+1
            if ("/n1".equals(ruta)) {

                int total = dao.contarAntecedentesN1();

                json.enviar(resp, 200, Map.of(
                        "metodo", "N+1",
                        "totalAntecedentes", total
                ));

                return;
            }

            // Solucion mediante JOIN FETCH
            if ("/optimizado".equals(ruta)) {

                int total = dao.contarAntecedentesOptimizado();

                json.enviar(resp, 200, Map.of(
                        "metodo", "JOIN FETCH",
                        "totalAntecedentes", total
                ));

                return;
            }

            // Buscar antecedentes de un cliente
            Long id = json.idDeRuta(req);

            if (id == null) {
                json.error(resp, 400, "Indica el ID del cliente");
                return;
            }

            dao.buscarConAntecedentes(id).ifPresentOrElse(

                cliente -> json.enviar(resp, 200, Map.of(
                    "clienteId", cliente.getId(),
                    "nombres", cliente.getNombres(),
                    "apellidos", cliente.getApellidos(),
                    "antecedentes", cliente.getAntecedentes()
                        .stream()
                        .map(AntecedenteDTO::de)
                        .toList()
                )),

                () -> json.error(resp, 404,
                        "No existe el cliente " + id)
            );

        } catch (IllegalArgumentException e) {

            json.error(resp, 400, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp) {

        try {

            Long id = json.idDeRuta(req);

            if (id == null) {
                json.error(resp, 400, "Indica el ID del cliente");
                return;
            }

            AntecedenteDTO datos =
                    json.leer(req, AntecedenteDTO.class);

            String descripcion = datos.descripcion();

            LocalDate fecha = datos.fecha() == null
                    ? LocalDate.now()
                    : datos.fecha();

            if (descripcion == null || descripcion.isBlank()) {
                json.error(resp, 400, "Falta la descripcion");
                return;
            }

            if (descripcion.length() > 2000) {
                json.error(resp, 400,
                        "Descripcion: maximo 2000 caracteres");
                return;
            }

            if (fecha.isAfter(LocalDate.now())) {
                json.error(resp, 400,
                        "La fecha no puede ser futura");
                return;
            }

            dao.agregarAntecedente(id, fecha, descripcion)
                    .ifPresentOrElse(

                antecedente -> json.enviar(
                        resp, 201,
                        AntecedenteDTO.de(antecedente)
                ),

                () -> json.error(resp, 404,
                        "No existe el cliente " + id)
            );

        } catch (IllegalArgumentException | DateTimeParseException e) {

            json.error(resp, 400, e.getMessage());
        }
    }
}