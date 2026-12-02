package pe.edu.senati.citas_gerente_web.dao;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_gerente_web.modelo.Consulta;

@Repository
public class ConsultaDao {

    @PersistenceContext
    private EntityManager em;

    public List<Consulta> listar(Long clienteId) {

        if (clienteId == null) {
            return em.createQuery(
                "SELECT c FROM Consulta c ORDER BY c.fecha DESC",
                Consulta.class
            ).getResultList();
        }

        return em.createQuery(
            "SELECT c FROM Consulta c WHERE c.clienteId = :clienteId ORDER BY c.fecha DESC",
            Consulta.class
        )
        .setParameter("clienteId", clienteId)
        .getResultList();
    }

    public Optional<Consulta> buscar(Long id) {
        return Optional.ofNullable(
            em.find(Consulta.class, id)
        );
    }

    @Transactional
    public Consulta crear(Consulta x) {
        x.setId(null);
        em.persist(x);
        em.flush();
        return x;
    }
}