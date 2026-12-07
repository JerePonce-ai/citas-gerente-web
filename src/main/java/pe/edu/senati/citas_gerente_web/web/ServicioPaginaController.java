package pe.edu.senati.citas_gerente_web.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import pe.edu.senati.citas_gerente_web.dao.ServicioDao;
import pe.edu.senati.citas_gerente_web.modelo.Servicio;

@Controller
@RequestMapping("/servicios")
public class ServicioPaginaController {

    private final ServicioDao dao;

    public ServicioPaginaController(ServicioDao dao) {
        this.dao = dao;
    }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("servicios", dao.listar());
        return "servicios/lista";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Servicio servicio = dao.buscar(id).orElse(null);
        if (servicio == null) {
            model.addAttribute("error", "No existe el servicio " + id);
        } else {
            model.addAttribute("servicio", servicio);
        }
        return "servicios/editar";
    }
}
