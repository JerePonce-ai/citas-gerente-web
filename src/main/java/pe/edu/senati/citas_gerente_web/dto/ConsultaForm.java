package pe.edu.senati.citas_gerente_web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class ConsultaForm {

    @NotNull(message = "Selecciona un cliente")
    private Long clienteId;

    private Long usuarioId;

    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fecha = LocalDate.now();

    @NotBlank(message = "Las indicaciones son obligatorias")
    private String indicaciones;

    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getIndicaciones() { return indicaciones; }
    public void setIndicaciones(String indicaciones) { this.indicaciones = indicaciones; }

    public ConsultaNuevaDTO aDTO() {
        return new ConsultaNuevaDTO(clienteId, usuarioId, fecha, indicaciones);
    }
}
