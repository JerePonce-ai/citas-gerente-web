package pe.edu.senati.citas_gerente_web.dao;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.senati.citas_gerente_web.dto.ConsultaDTO;
import pe.edu.senati.citas_gerente_web.dto.ConsultaNuevaDTO;
import pe.edu.senati.citas_gerente_web.dto.ReporteDTO;
import pe.edu.senati.citas_gerente_web.modelo.Cliente;
import pe.edu.senati.citas_gerente_web.modelo.Consulta;
import pe.edu.senati.citas_gerente_web.modelo.Usuario;

@Repository
public class ConsultaDao {

    @PersistenceContext
    private EntityManager em;

    // HQL con JOIN FETCH: evita el problema N+1.
    @Transactional(readOnly = true)
    public List<ConsultaDTO> listar(Long clienteId) {

        return em.createQuery("""
                select c from Consulta c
                join fetch c.cliente
                join fetch c.usuario
                where :clienteId is null
                or c.cliente.id = :clienteId
                order by c.fecha desc
                """, Consulta.class)
                .setParameter("clienteId", clienteId)
                .getResultStream()
                .map(ConsultaDTO::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<ConsultaDTO> buscar(Long id) {

        return Optional.ofNullable(
                em.find(Consulta.class, id))
                .map(ConsultaDTO::de);
    }

    @Transactional
    public ConsultaDTO crear(ConsultaNuevaDTO datos) {

        Cliente cliente = datos.clienteId() == null
                ? null
                : em.find(Cliente.class, datos.clienteId());

        Usuario usuario = datos.usuarioId() == null
                ? null
                : em.find(Usuario.class, datos.usuarioId());

        if (cliente == null || usuario == null) {
            throw new ConsultaRechazadaException(
                    400,
                    "No existe: revisa cliente o usuario");
        }

        Consulta x = new Consulta();

        x.setCliente(cliente);
        x.setUsuario(usuario);
        x.setFecha(datos.fecha());
        x.setIndicaciones(datos.indicaciones());

        em.persist(x);
        em.flush();

        return ConsultaDTO.de(x);
    }

    // SQL nativo: sesiones sugeridas por servicio.
    @SuppressWarnings("unchecked")
    public List<ReporteDTO> reporte() {

        List<Object[]> filas = em.createNativeQuery("""
                SELECT s.titulo, COUNT(*), SUM(cs.sesiones)
                FROM consulta_servicios cs
                JOIN servicios s ON s.id = cs.servicio_id
                GROUP BY s.titulo
                ORDER BY 3 DESC
                """).getResultList();

        return filas.stream()
                .map(f -> new ReporteDTO(
                        (String) f[0],
                        ((Number) f[1]).longValue(),
                        f.length > 2 && f[2] != null
                                ? new BigDecimal(f[2].toString())
                                : null))
                .toList();
    }
}