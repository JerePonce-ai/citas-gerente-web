package pe.edu.senati.citas_gerente_web.dto;

import java.time.LocalDate;
import pe.edu.senati.citas_gerente_web.modelo.Consulta;

public record ConsultaDTO(
        Long id,
        LocalDate fecha,
        String indicaciones,
        String cliente,
        String usuario) {

    public static ConsultaDTO de(Consulta x) {
        return new ConsultaDTO(
                x.getId(),
                x.getFecha(),
                x.getIndicaciones(),
                x.getCliente().getNombres() + " " +
                x.getCliente().getApellidos(),
                x.getUsuario().getEmail()
        );
    }
}