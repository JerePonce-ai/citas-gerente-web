package pe.edu.senati.citas_gerente_web.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_gerente_web.dao.TerapistaDao;
import pe.edu.senati.citas_gerente_web.modelo.Servicio;
import pe.edu.senati.citas_gerente_web.modelo.Terapista;

@Service
public class TerapistaService {

    private final TerapistaDao dao;

    public TerapistaService(TerapistaDao dao) {
        this.dao = dao;
    }

    public List<Terapista> listar(boolean activos) {
        return dao.listar(activos);
    }

    public Terapista buscar(Long id) {
        return dao.buscar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el terapista " + id));
    }

    public List<Servicio> servicios(Long id) {
        return dao.servicios(id);
    }

    public void agregarServicio(Long id, Long servicioId) {
        if (!dao.agregarServicio(id, servicioId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se pudo agregar el servicio");
        }
    }

    public void quitarServicio(Long id, Long servicioId) {
        if (!dao.quitarServicio(id, servicioId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No se pudo quitar el servicio");
        }
    }
}
