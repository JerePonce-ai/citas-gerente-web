package pe.edu.senati.citas_gerente_web.dao;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_gerente_web.modelo.Servicio;

/** El mismo DAO de la clase 1, con los mismos métodos. Por dentro: EntityManager y JPQL en lugar de SQL. */
@Repository
public class ServicioDao {

    @PersistenceContext
    private EntityManager em;

    public List<Servicio> listar() {
        return em.createQuery("SELECT s FROM Servicio s WHERE s.activo = true ORDER BY s.titulo", Servicio.class)
                .getResultList();
    }

    public Optional<Servicio> buscar(Long id) {
        return Optional.ofNullable(em.find(Servicio.class, id));
    }

    @Transactional
    public Servicio crear(Servicio x) {
        x.setId(null);
        x.setActivo(true);
        em.persist(x);
        em.flush();
        return x;
    }

    @Transactional
    public boolean actualizar(Long id, Servicio x) {
        Servicio actual = em.find(Servicio.class, id);
        if (actual == null) {
            return false;
        }
        actual.setTitulo(x.getTitulo());
        actual.setDescripcion(x.getDescripcion());
        actual.setCosto(x.getCosto());
        actual.setDuracion(x.getDuracion());
        actual.setFoto(x.getFoto());
        em.flush();
        return true;
    }

    @Transactional
    public boolean borrar(Long id) {
        Servicio actual = em.find(Servicio.class, id);
        if (actual == null) {
            return false;
        }
        actual.setActivo(false);
        return true;
    }
}