package pe.edu.senati.citas_gerente_web.dao;

public class ConsultaRechazadaException extends RuntimeException {

    private final int estado;

    public ConsultaRechazadaException(int estado, String mensaje) {
        super(mensaje);
        this.estado = estado;
    }

    public int getEstado() {
        return estado;
    }
}