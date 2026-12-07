package pe.edu.senati.citas_gerente_web.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_gerente_web.dao.ClienteDao;
import pe.edu.senati.citas_gerente_web.dto.AntecedenteForm;
import pe.edu.senati.citas_gerente_web.dto.ResumenDTO;
import pe.edu.senati.citas_gerente_web.modelo.Antecedente;
import pe.edu.senati.citas_gerente_web.modelo.Cliente;

@Service
public class ClienteService {

    private final ClienteDao dao;

    public ClienteService(ClienteDao dao) {
        this.dao = dao;
    }

    public List<Cliente> listar(String dni) {
        return dao.listar(dni);
    }

    public Cliente buscar(Long id) {
        return dao.buscar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el cliente " + id));
    }

    public List<Antecedente> antecedentes(Long id) {
        return dao.buscarConAntecedentes(id)
                .map(Cliente::getAntecedentes)
                .orElse(List.of());
    }

    public void agregarAntecedente(Long id, AntecedenteForm form) {
        if (dao.agregarAntecedente(id, form.getFecha(), form.getDescripcion()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el cliente " + id);
        }
    }

    public List<ResumenDTO> resumen() {
        return dao.resumen();
    }
}
