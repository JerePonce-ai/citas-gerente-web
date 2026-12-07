package pe.edu.senati.citas_gerente_web.web;

import java.math.BigDecimal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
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
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("servicio", service.buscar(id));
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("error", e.getReason());
            return "redirect:/servicios";
        }
        return "servicios/editar";
    }

    /** Guardar los cambios: formulario POST + redirect, el mensaje viaja como flash. */
    @PostMapping("/{id}/editar")
    public String guardar(@PathVariable Long id,
                          @RequestParam String titulo,
                          @RequestParam(required = false) String descripcion,
                          @RequestParam BigDecimal costo,
                          @RequestParam Integer duracion,
                          RedirectAttributes redirect) {
        try {
            service.actualizar(id, titulo, descripcion, costo, duracion);
            redirect.addFlashAttribute("mensaje", "Servicio guardado");
            return "redirect:/servicios";
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("error", e.getReason());
            return "redirect:/servicios/" + id + "/editar";
        }
    }
}
