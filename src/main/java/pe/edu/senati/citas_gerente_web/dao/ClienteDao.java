package pe.edu.senati.citas_gerente_web.dao;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_gerente_web.modelo.Cliente;

@Repository
public class ClienteDao {

    @PersistenceContext
    private EntityManager em;

    @Transactional(readOnly = true)
    public List<Cliente> listar(String dni) {

        if (dni == null || dni.isBlank()) {

            return em.createQuery(
                "SELECT c FROM Cliente c ORDER BY c.apellidos, c.nombres",
                Cliente.class
            ).getResultList();
        }

        return em.createQuery(
            "SELECT c FROM Cliente c WHERE c.dni LIKE :dni ORDER BY c.apellidos, c.nombres",
            Cliente.class
        )
        .setParameter("dni", dni + "%")
        .getResultList();
    }

    @Transactional(readOnly = true)
    public Optional<Cliente> buscar(Long id) {

        return Optional.ofNullable(
            em.find(Cliente.class, id)
        );
    }

    @Transactional
    public Cliente crear(Cliente x) {

        em.persist(x);
        em.flush();

        return x;
    }
}