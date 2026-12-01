package pe.edu.senati.citas_gerente_web.dao;

import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import pe.edu.senati.citas_gerente_web.modelo.Consulta;

@Repository
public class ConsultaDao {

    private final JdbcTemplate jdbc;

    public ConsultaDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Consulta> FILA = (rs, numFila) -> {
        Consulta x = new Consulta();
        x.setId(rs.getLong("id"));
        x.setClienteId(rs.getObject("cliente_id", Long.class));
        x.setUsuarioId(rs.getObject("usuario_id", Long.class));
        x.setFecha(rs.getObject("fecha", LocalDate.class));
        x.setIndicaciones(rs.getObject("indicaciones", String.class));
        return x;
    };

    public List<Consulta> listar(Long clienteId) {
        if (clienteId == null) {
            return jdbc.query(
                "SELECT * FROM consultas ORDER BY fecha DESC",
                FILA
            );
        }

        return jdbc.query(
            "SELECT * FROM consultas WHERE cliente_id = ? ORDER BY fecha DESC",
            FILA, clienteId
        );
    }

    public Optional<Consulta> buscar(Long id) {
        return jdbc.query(
            "SELECT * FROM consultas WHERE id = ?",
            FILA, id
        ).stream().findFirst();
    }

    public Consulta crear(Consulta x) {

        KeyHolder clave = new GeneratedKeyHolder();

        jdbc.update(con -> {

            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO consultas (cliente_id, usuario_id, fecha, indicaciones) VALUES (?, ?, ?, ?)",
                new String[] {"id"}
            );

            Object[] valores = {
                x.getClienteId(),
                x.getUsuarioId(),
                x.getFecha(),
                x.getIndicaciones()
            };

            for (int i = 0; i < valores.length; i++) {
                ps.setObject(i + 1, valores[i]);
            }

            return ps;

        }, clave);

        x.setId(clave.getKey().longValue());

        return x;
    }
}