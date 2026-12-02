package pe.edu.senati.citas_gerente_web.dto;

import java.math.BigDecimal;

public record ReporteDTO(
        String nombre,
        Long cantidad,
        BigDecimal total) {
}