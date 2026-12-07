package pe.edu.senati.citas_gerente_web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class AntecedenteForm {

    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fecha = LocalDate.now();

    @NotBlank(message = "La descripción es obligatoria")
    private String descripcion;

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
