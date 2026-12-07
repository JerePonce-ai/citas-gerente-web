package pe.edu.senati.citas_gerente_web.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pe.edu.senati.citas_gerente_web.service.TerapistaService;

@Controller
@RequestMapping("/terapistas")
public class TerapistaPaginaController {

    private final TerapistaService service;

    public TerapistaPaginaController(TerapistaService service) {
        this.service = service;
    }

    @GetMapping
    public String lista(@RequestParam(defaultValue = "false") boolean activos, Model model) {
        model.addAttribute("terapistas", service.listar(activos));
        model.addAttribute("activos", activos);
        return "terapistas/lista";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        model.addAttribute("x", service.buscar(id));
        return "terapistas/detalle";
    }
}
