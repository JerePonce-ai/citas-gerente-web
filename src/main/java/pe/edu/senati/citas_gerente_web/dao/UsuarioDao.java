package pe.edu.senati.citas_gerente_web.dao;

import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_gerente_web.modelo.UsuarioLogin;

@Repository
public class UsuarioDao {

    @PersistenceContext
    private EntityManager em;

    @Transactional(readOnly = true)
    public Optional<UsuarioLogin> buscarPorEmail(String email) {

        return em.createQuery("""
                SELECT new pe.edu.senati.citas_gerente_web.modelo.UsuarioLogin(
                    u.id, u.email, u.password, u.activo, r.nombre
                )
                FROM Usuario u
                JOIN u.rol r
                WHERE u.email = :email
                """, UsuarioLogin.class)
                .setParameter("email", email)
                .getResultList()
                .stream()
                .findFirst();
    }
}