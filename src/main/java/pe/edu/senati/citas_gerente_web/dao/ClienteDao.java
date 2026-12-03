
package pe.edu.senati.citas_gerente_web.dao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_gerente_web.modelo.Cliente;
import pe.edu.senati.citas_gerente_web.modelo.Antecedente;
import pe.edu.senati.citas_gerente_web.dto.AntecedenteDTO;
import pe.edu.senati.citas_gerente_web.dto.ResumenDTO;

@Repository
public class ClienteDao {

    @PersistenceContext
    private EntityManager em;

    // CLASE 2: Listar clientes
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

    // CLASE 2: Buscar por ID
    @Transactional(readOnly = true)
    public Optional<Cliente> buscar(Long id) {

        return Optional.ofNullable(
            em.find(Cliente.class, id)
        );
    }

    // CLASE 2: Registrar cliente
    @Transactional
    public Cliente crear(Cliente x) {

        em.persist(x);
        em.flush();

        return x;
    }

    // CLASE 3: Buscar cliente con sus antecedentes
    @Transactional(readOnly = true)
    public Optional<Cliente> buscarConAntecedentes(Long id) {

        return em.createQuery("""
                SELECT DISTINCT c
                FROM Cliente c
                LEFT JOIN FETCH c.antecedentes
                WHERE c.id = :id
                """, Cliente.class)
                .setParameter("id", id)
                .getResultList()
                .stream()
                .findFirst();
    }

    // CLASE 3: Agregar antecedente mediante CASCADE
    @Transactional
    public Optional<Antecedente> agregarAntecedente(
            Long clienteId,
            LocalDate fecha,
            String descripcion) {

        Cliente cliente = em.find(Cliente.class, clienteId);

        if (cliente == null) {
            return Optional.empty();
        }

        Antecedente antecedente = new Antecedente();

        antecedente.setFecha(fecha);
        antecedente.setDescripcion(descripcion);

        cliente.agregarAntecedente(antecedente);

        // CascadeType.ALL guarda el antecedente
        // sin llamar a em.persist(antecedente)
        em.flush();

        return Optional.of(antecedente);
    }

    // CLASE 3: Demostracion del problema N+1
    @Transactional(readOnly = true)
    public int contarAntecedentesN1() {

        List<Cliente> clientes = em.createQuery(
            "SELECT c FROM Cliente c",
            Cliente.class
        ).getResultList();

        int total = 0;

        for (Cliente cliente : clientes) {
            total += cliente.getAntecedentes().size();
        }

        return total;
    }

    // CLASE 3: Solucion del problema N+1
    @Transactional(readOnly = true)
    public int contarAntecedentesOptimizado() {

        List<Cliente> clientes = em.createQuery("""
                SELECT DISTINCT c
                FROM Cliente c
                LEFT JOIN FETCH c.antecedentes
                """, Cliente.class)
                .getResultList();

        int total = 0;

        for (Cliente cliente : clientes) {
            total += cliente.getAntecedentes().size();
        }

        return total;
    }

    // RETO 3: Listar antecedentes mediante JOIN FETCH
    @Transactional(readOnly = true)
    public List<AntecedenteDTO> antecedentes(Long id) {

        return buscarConAntecedentes(id)
                .map(cliente -> cliente.getAntecedentes()
                        .stream()
                        .map(AntecedenteDTO::de)
                        .toList())
                .orElseGet(List::of);
    }

    // RETO 3: Registrar antecedente desde el formulario web
    @Transactional
    public Optional<AntecedenteDTO> agregarAntecedente(
            Long clienteId,
            AntecedenteDTO datos) {

        LocalDate fecha = datos.fecha() == null
                ? LocalDate.now()
                : datos.fecha();

        return agregarAntecedente(
                clienteId,
                fecha,
                datos.descripcion()
        ).map(AntecedenteDTO::de);
    }

    // RETO 3: Resumen por cliente sin N+1
    // Una sola consulta con LEFT JOIN y COUNT
    @Transactional(readOnly = true)
    public List<ResumenDTO> resumen() {

        return em.createQuery("""
                SELECT new pe.edu.senati.citas_gerente_web.dto.ResumenDTO(
                    c.id,
                    CONCAT(CONCAT(c.nombres, ' '), c.apellidos),
                    COUNT(a.id)
                )
                FROM Cliente c
                LEFT JOIN c.antecedentes a
                GROUP BY c.id, c.nombres, c.apellidos
                ORDER BY c.apellidos, c.nombres
                """, ResumenDTO.class)
                .getResultList();
    }
}
