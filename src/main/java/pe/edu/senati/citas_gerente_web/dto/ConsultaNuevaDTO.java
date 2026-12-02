package pe.edu.senati.citas_gerente_web.dto;

import java.time.LocalDate;

public record ConsultaNuevaDTO(
        Long clienteId,
        Long usuarioId,
        LocalDate fecha,
        String indicaciones) {
}