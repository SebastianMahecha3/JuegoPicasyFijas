package PicasYFijas.HernandezMahecha.recursos;

import PicasYFijas.HernandezMahecha.dto.UsuarioDto;
import PicasYFijas.HernandezMahecha.entidades.Usuario;
import PicasYFijas.HernandezMahecha.servicios.ServicioUsuario;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping
public class UsuarioRecurso {

    @Autowired
    private ServicioUsuario servicioUsuario;

    /* -------- INDEX -------- */
    @GetMapping("/")
    public String index(HttpSession session) {
        if (session.getAttribute("usuarioId") != null) return "redirect:/juego";
        return "redirect:/login";
    }

    /* -------- LOGIN -------- */
    @GetMapping("/login")
    public String loginForm(HttpSession session, Model model) {
        if (session.getAttribute("usuarioId") != null) return "redirect:/juego";
        model.addAttribute("usuarioDto", new UsuarioDto());
        return "login";
    }

    @PostMapping("/login")
    public String loginSubmit(@RequestParam String username,
                               @RequestParam String contrasena,
                               HttpSession session,
                               RedirectAttributes ra) {
        Optional<Usuario> opt = servicioUsuario.buscarPorUsername(username);
        if (opt.isEmpty() || !opt.get().getContraseña().equals(contrasena)) {
            ra.addFlashAttribute("error", "Usuario o contraseña incorrectos");
            return "redirect:/login";
        }
        Usuario u = opt.get();
        session.setAttribute("usuarioId", u.getId());
        session.setAttribute("usuarioNombre", u.getUsername());
        session.setAttribute("usuarioAvatar", u.getAvatar());
        return "redirect:/juego";
    }

    /* -------- REGISTRO -------- */
    @GetMapping("/registro")
    public String registroForm(Model model) {
        model.addAttribute("usuarioDto", new UsuarioDto());
        model.addAttribute("avatares", ServicioUsuario.AVATARES_DISPONIBLES);
        return "registro";
    }

    @PostMapping("/registro")
    public String registroSubmit(@Valid @ModelAttribute UsuarioDto usuarioDto,
                                  BindingResult br,
                                  Model model,
                                  RedirectAttributes ra) {
        if (br.hasErrors()) {
            model.addAttribute("avatares", ServicioUsuario.AVATARES_DISPONIBLES);
            return "registro";
        }
        try {
            servicioUsuario.registrar(
                    usuarioDto.getUsername(),
                    usuarioDto.getContraseña(),
                    usuarioDto.getAvatar(),
                    usuarioDto
            );
            ra.addFlashAttribute("exito", "¡Registro exitoso! Ya puedes iniciar sesión.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("avatares", ServicioUsuario.AVATARES_DISPONIBLES);
            return "registro";
        }
    }

    /* -------- LOGOUT -------- */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
