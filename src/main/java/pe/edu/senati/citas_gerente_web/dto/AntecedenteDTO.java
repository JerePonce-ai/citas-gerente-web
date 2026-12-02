package pe.edu.senati.citas_gerente_web.dto;

import java.time.LocalDate;
import pe.edu.senati.citas_gerente_web.modelo.Antecedente;

public record AntecedenteDTO(
        Long id,
        LocalDate fecha,
        String descripcion
) {

    public static AntecedenteDTO de(Antecedente a) {

        return new AntecedenteDTO(
                a.getId(),
                a.getFecha(),
                a.getDescripcion()
        );
    }
}