package pe.edu.senati.citas_gerente_web.service;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_gerente_web.dao.ServicioDao;
import pe.edu.senati.citas_gerente_web.modelo.Servicio;

@Service
public class ServicioService {

    private final ServicioDao dao;

    public ServicioService(ServicioDao dao) {
        this.dao = dao;
    }

    public List<Servicio> listar() {
        return dao.listar();
    }

    public Servicio buscar(Long id) {
        return dao.buscar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el servicio " + id));
    }

    /** Editar un servicio: valida los datos y Hibernate hace el UPDATE. */
    public void actualizar(Long id, String titulo, String descripcion, BigDecimal costo, Integer duracion) {
        Servicio actual = buscar(id);   // 404 si no existe
        String t = titulo == null ? "" : titulo.trim();
        if (t.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El título es obligatorio");
        }
        if (t.length() > 80) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El título puede tener hasta 80 letras");
        }
        if (costo == null || costo.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El costo debe ser mayor que 0");
        }
        if (duracion == null || duracion <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La duración debe ser mayor que 0 minutos");
        }
        // el título es único en la tabla: se avisa antes de que falle la base de datos
        boolean repetido = dao.listar().stream()
                .anyMatch(s -> !s.getId().equals(id) && s.getTitulo().equalsIgnoreCase(t));
        if (repetido) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe otro servicio llamado " + t);
        }
        Servicio x = new Servicio();
        x.setTitulo(t);
        x.setDescripcion(descripcion == null || descripcion.isBlank() ? null : descripcion.trim());
        x.setCosto(costo);
        x.setDuracion(duracion);
        x.setFoto(actual.getFoto());   // la foto no está en el formulario: se conserva
        dao.actualizar(id, x);
    }
}
