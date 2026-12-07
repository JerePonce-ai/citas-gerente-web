package pe.edu.senati.citas_gerente_web.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import pe.edu.senati.citas_gerente_web.service.ServicioService;

@Controller
@RequestMapping("/servicios")
public class ServicioPaginaController {

    private final ServicioService service;

    public ServicioPaginaController(ServicioService service) {
        this.service = service;
    }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("servicios", service.listar());
        return "servicios/lista";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("servicio", service.buscar(id));
        return "servicios/editar";
    }
}
