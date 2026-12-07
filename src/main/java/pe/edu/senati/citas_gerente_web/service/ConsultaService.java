package pe.edu.senati.citas_gerente_web.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_gerente_web.dao.ConsultaDao;
import pe.edu.senati.citas_gerente_web.dao.ConsultaRechazadaException;
import pe.edu.senati.citas_gerente_web.dto.ConsultaDTO;
import pe.edu.senati.citas_gerente_web.dto.ConsultaNuevaDTO;
import pe.edu.senati.citas_gerente_web.dto.ReporteDTO;

@Service
public class ConsultaService {

    private final ConsultaDao dao;

    public ConsultaService(ConsultaDao dao) {
        this.dao = dao;
    }

    public List<ConsultaDTO> listar(Long clienteId) {
        return dao.listar(clienteId);
    }

    public void crear(ConsultaNuevaDTO dto) {
        try {
            dao.crear(dto);
        } catch (ConsultaRechazadaException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    public List<ReporteDTO> reporte() {
        return dao.reporte();
    }
}
