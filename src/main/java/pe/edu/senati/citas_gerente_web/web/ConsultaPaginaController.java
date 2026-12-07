package pe.edu.senati.citas_gerente_web.web;

import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.senati.citas_gerente_web.comun.Sesion;
import pe.edu.senati.citas_gerente_web.dao.ClienteDao;
import pe.edu.senati.citas_gerente_web.dto.ConsultaForm;
import pe.edu.senati.citas_gerente_web.dto.ReporteDTO;
import pe.edu.senati.citas_gerente_web.modelo.UsuarioSesion;
import pe.edu.senati.citas_gerente_web.service.ConsultaService;

/** Páginas de consultas. */
@Controller
@RequestMapping("/consultas")
public class ConsultaPaginaController {

    private final ConsultaService service;
    private final ClienteDao clienteDao;

    public ConsultaPaginaController(ConsultaService service, ClienteDao clienteDao) {
        this.service = service;
        this.clienteDao = clienteDao;
    }

    @GetMapping
    public String lista(@RequestParam(required = false) Long clienteId, Model model) {
        model.addAttribute("consultas", service.listar(clienteId));
        model.addAttribute("clienteId", clienteId);
        return "consultas/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(HttpServletRequest req, Model model) {
        ConsultaForm form = new ConsultaForm();
        UsuarioSesion u = (UsuarioSesion) req.getSession().getAttribute(Sesion.USUARIO);
        form.setUsuarioId(u.id());   // el usuario que inició sesión
        model.addAttribute("form", form);
        cargarListas(model);
        return "consultas/nuevo";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("form") ConsultaForm form, BindingResult errores,
                        Model model, RedirectAttributes redirect) {
        if (!errores.hasErrors()) {
            try {
                service.crear(form.aDTO());
                redirect.addFlashAttribute("mensaje", "Guardado");
                return "redirect:/consultas";
            } catch (ResponseStatusException e) {
                errores.reject("guardar", e.getReason());   // error de todo el formulario, no de un campo
            }
        }
        cargarListas(model);
        return "consultas/nuevo";
    }

    /** Opciones de los <select>. */
    private void cargarListas(Model model) {
        model.addAttribute("clientes", clienteDao.listar(null));
    }

    /**
     * Reto 4 · GET /consultas/reporte: el reporte con SQL nativo, en una tabla con barras.
     * El controlador calcula el máximo; la plantilla dibuja cada barra con th:style.
     */
    @GetMapping("/reporte")
    public String reporte(Model model) {
        List<ReporteDTO> filas = service.reporte();
        long maximo = filas.stream().mapToLong(ReporteDTO::cantidad).max().orElse(1);
        model.addAttribute("filas", filas);
        model.addAttribute("maximo", Math.max(maximo, 1));
        return "consultas/reporte";
    }
}