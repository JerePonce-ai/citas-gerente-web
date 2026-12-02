package pe.edu.senati.citas_gerente_web.dao;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_gerente_web.modelo.Terapista;


@Repository
public class TerapistaDao {

    @PersistenceContext
    private EntityManager em;


    public List<Terapista> listar(boolean soloActivos) {
        String jpql = "SELECT t FROM Terapista t"
                + (soloActivos ? " WHERE t.activo = :activo" : "")
                + " ORDER BY t.apellidos, t.nombres";
        var consulta = em.createQuery(jpql, Terapista.class);
        if (soloActivos) {
            consulta.setParameter("activo", true);
        }
        return consulta.getResultList();
    }

    /** find: busca por la clave primaria; devuelve null si no existe. */
    public Optional<Terapista> buscar(Long id) {
        return Optional.ofNullable(em.find(Terapista.class, id));
    }

   
    @Transactional
    public boolean actualizar(Long id, Terapista x) {
        Terapista t = em.find(Terapista.class, id);
        if (t == null) {
            return false;
        }
        t.setTelefono(x.getTelefono());
        t.setActivo(x.getActivo());
        return true;
    }
}
