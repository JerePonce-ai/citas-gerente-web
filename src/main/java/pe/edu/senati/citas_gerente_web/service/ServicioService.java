package pe.edu.senati.citas_gerente_web.service;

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
}
