package pe.edu.senati.citas_gerente_web.web;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.senati.citas_gerente_web.modelo.Servicio;
import pe.edu.senati.citas_gerente_web.service.TerapistaService;

/**
 * Reto 4 (integrante 2): páginas de terapistas con Thymeleaf.
 * Antes (reto 3): TerapistaWebServlet armaba el HTML con out.println y Agregar/Quitar usaban fetch.
 * Ahora: el controlador llena el Model y Thymeleaf arma todo en el servidor.
 * Agregar y Quitar son formularios POST + redirect (POST-Redirect-GET).
 */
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

    /** La página trae los datos, sus servicios, el total y las opciones del select. */
    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("x", service.buscar(id));
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("error", e.getReason());   // id inexistente: vuelve a la lista con aviso
            return "redirect:/terapistas";
        }
        List<Servicio> servicios = service.servicios(id);           // antes: los pedía fetch
        model.addAttribute("servicios", servicios);
        model.addAttribute("total", service.total(servicios));
        model.addAttribute("disponibles", service.disponibles(id)); // solo los que aún no tiene
        return "terapistas/detalle";
    }

    /** Agregar: formulario POST. Hibernate hace el INSERT en terapista_servicios. */
    @PostMapping("/{id}/servicios")
    public String agregarServicio(@PathVariable Long id, @RequestParam Long servicioId, RedirectAttributes redirect) {
        try {
            service.agregarServicio(id, servicioId);
            redirect.addFlashAttribute("mensaje", "Servicio agregado");
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("error", e.getReason());
        }
        return "redirect:/terapistas/" + id;
    }

    /** Quitar: otro POST (un formulario no envía DELETE). Hibernate hace el DELETE en terapista_servicios. */
    @PostMapping("/{id}/servicios/{servicioId}/quitar")
    public String quitarServicio(@PathVariable Long id, @PathVariable Long servicioId, RedirectAttributes redirect) {
        try {
            service.quitarServicio(id, servicioId);
            redirect.addFlashAttribute("mensaje", "Servicio quitado");
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("error", e.getReason());
        }
        return "redirect:/terapistas/" + id;
    }
}