package pe.edu.senati.citas_gerente_web.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pe.edu.senati.citas_gerente_web.comun.Sesion;
import pe.edu.senati.citas_gerente_web.dao.UsuarioDao;
import pe.edu.senati.citas_gerente_web.modelo.UsuarioLogin;
import pe.edu.senati.citas_gerente_web.modelo.UsuarioSesion;

@Controller
public class LoginPaginaController {

    private final UsuarioDao dao;

    public LoginPaginaController(UsuarioDao dao) {
        this.dao = dao;
    }

    @GetMapping("/login")
    public String loginForm(@RequestParam(required = false) String salio, Model model) {
        if (salio != null) {
            model.addAttribute("mensaje", "Cerraste sesión.");
        }
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
                        HttpSession session, Model model) {
        UsuarioLogin u = dao.buscarPorEmail(email == null ? "" : email.trim())
                .filter(x -> x.password().equals(password))
                .orElse(null);

        if (u == null || !Boolean.TRUE.equals(u.activo())) {
            model.addAttribute("error", "Correo o contraseña incorrectos, o usuario inactivo");
            model.addAttribute("email", email);
            return "login";
        }

        session.setAttribute(Sesion.USUARIO, new UsuarioSesion(u.id(), u.email(), u.rol()));
        return "redirect:/hibernate";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?salio";
    }
}