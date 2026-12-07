package pe.edu.senati.citas_gerente_web.service;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_gerente_web.dao.ServicioDao;
import pe.edu.senati.citas_gerente_web.dao.TerapistaDao;
import pe.edu.senati.citas_gerente_web.modelo.Servicio;
import pe.edu.senati.citas_gerente_web.modelo.Terapista;

/**
 * Reglas de terapistas. El controlador no habla con el DAO: pasa por aquí.
 * Reto 4 (integrante 2): mensajes claros cuando algo no se puede hacer,
 * y los cálculos que la página necesita (servicios disponibles y total).
 */
@Service
public class TerapistaService {

    private final TerapistaDao dao;
    private final ServicioDao servicioDao;   // reto 4: para validar que el servicio exista

    public TerapistaService(TerapistaDao dao, ServicioDao servicioDao) {
        this.dao = dao;
        this.servicioDao = servicioDao;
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

    /** Reto 4: servicios activos que el terapista todavía NO atiende (las opciones del select). */
    public List<Servicio> disponibles(Long id) {
        List<Servicio> actuales = dao.servicios(id);
        return servicioDao.listar().stream()
                .filter(s -> Boolean.TRUE.equals(s.getActivo()))
                .filter(s -> actuales.stream().noneMatch(a -> a.getId().equals(s.getId())))
                .toList();
    }

    /** Reto 4: suma de los costos, para el total del tfoot. */
    public BigDecimal total(List<Servicio> servicios) {
        return servicios.stream()
                .map(Servicio::getCosto)
                .filter(c -> c != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Agregar: valida antes, así el mensaje dice exactamente qué pasó. Hibernate hace el INSERT. */
    public void agregarServicio(Long id, Long servicioId) {
        Terapista t = buscar(id);   // 404 si no existe
        Servicio s = servicioDao.buscar(servicioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el servicio " + servicioId));
        if (dao.servicios(id).stream().anyMatch(x -> x.getId().equals(servicioId))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    t.getNombres() + " ya atiende " + s.getTitulo());
        }
        if (!dao.agregarServicio(id, servicioId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se pudo agregar el servicio");
        }
    }

    /** Quitar: si no lo tenía, se avisa en lugar de fingir que se quitó. Hibernate hace el DELETE. */
    public void quitarServicio(Long id, Long servicioId) {
        buscar(id);   // 404 si no existe
        if (!dao.quitarServicio(id, servicioId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "El terapista " + id + " no atiende el servicio " + servicioId);
        }
    }
}