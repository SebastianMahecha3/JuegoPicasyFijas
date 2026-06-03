package PicasYFijas.HernandezMahecha.recursos;

import PicasYFijas.HernandezMahecha.entidades.Juego;
import PicasYFijas.HernandezMahecha.entidades.Usuario;
import PicasYFijas.HernandezMahecha.servicios.ServicioJuego;
import PicasYFijas.HernandezMahecha.servicios.ServicioUsuario;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/juego")
public class JuegoRecurso {

    @Autowired private ServicioJuego servicioJuego;
    @Autowired private ServicioUsuario servicioUsuario;

    /* --- Verificar sesión --- */
    private Usuario obtenerUsuarioSesion(HttpSession session) {
        Long id = (Long) session.getAttribute("usuarioId");
        if (id == null) return null;
        return servicioUsuario.buscarPorId(id).orElse(null);
    }

    /* -------- TABLERO DE JUEGO -------- */
    @GetMapping
    public String tablero(HttpSession session, Model model) {
        if (session.getAttribute("usuarioId") == null) return "redirect:/login";

        // Iniciar partida nueva si no hay secreto en sesión
        if (session.getAttribute("secreto") == null) {
            session.setAttribute("secreto", servicioJuego.generarSecreto());
            session.setAttribute("intentos", 0);
            session.setAttribute("tiempoInicio", System.currentTimeMillis());
            session.setAttribute("historial", new ArrayList<String>());
        }

        model.addAttribute("intentos", session.getAttribute("intentos"));
        model.addAttribute("historial", session.getAttribute("historial"));
        model.addAttribute("username", session.getAttribute("usuarioNombre"));
        model.addAttribute("avatar", session.getAttribute("usuarioAvatar"));
        model.addAttribute("gano", session.getAttribute("gano"));
        model.addAttribute("perdio", session.getAttribute("perdio"));
        return "juego";
    }

    /* -------- PROCESAR INTENTO -------- */
    @PostMapping("/intento")
    public String procesarIntento(@RequestParam String intento,
                                   HttpSession session) {
        if (session.getAttribute("usuarioId") == null) return "redirect:/login";
        if (session.getAttribute("gano") != null || session.getAttribute("perdio") != null)
            return "redirect:/juego";

        String secreto = (String) session.getAttribute("secreto");
        int intentosUsados = (int) session.getAttribute("intentos");

        if (!servicioJuego.esIntentoValido(intento)) {
            session.setAttribute("errorIntento", "Ingresa 4 dígitos sin repetir.");
            return "redirect:/juego";
        }
        session.removeAttribute("errorIntento");

        ServicioJuego.ResultadoIntento resultado = servicioJuego.evaluar(secreto, intento);
        intentosUsados++;
        session.setAttribute("intentos", intentosUsados);

        @SuppressWarnings("unchecked")
        List<String> historial = (List<String>) session.getAttribute("historial");
        historial.add(intento + " → " + resultado.fijas() + " fija(s), " + resultado.picas() + " pica(s)");
        session.setAttribute("historial", historial);

        if (resultado.gano()) {
            long tiempo = (System.currentTimeMillis() - (long) session.getAttribute("tiempoInicio")) / 1000;
            Usuario usuario = obtenerUsuarioSesion(session);
            if (usuario != null) servicioJuego.guardarJuego(usuario, intentosUsados, tiempo, true);
            session.setAttribute("gano", true);
            session.setAttribute("tiempo", tiempo);
        }

        return "redirect:/juego";
    }

    /* -------- NUEVA PARTIDA -------- */
    @GetMapping("/nueva")
    public String nuevaPartida(HttpSession session) {
        session.removeAttribute("secreto");
        session.removeAttribute("intentos");
        session.removeAttribute("tiempoInicio");
        session.removeAttribute("historial");
        session.removeAttribute("gano");
        session.removeAttribute("perdio");
        session.removeAttribute("tiempo");
        session.removeAttribute("errorIntento");
        return "redirect:/juego";
    }

    /* -------- RENDIRSE -------- */
    @PostMapping("/rendirse")
    public String rendirse(HttpSession session) {
        if (session.getAttribute("usuarioId") == null) return "redirect:/login";
        String secreto = (String) session.getAttribute("secreto");
        int intentosUsados = (int) session.getAttribute("intentos");
        long tiempo = (System.currentTimeMillis() - (long) session.getAttribute("tiempoInicio")) / 1000;
        Usuario usuario = obtenerUsuarioSesion(session);
        if (usuario != null) servicioJuego.guardarJuego(usuario, intentosUsados, tiempo, false);
        session.setAttribute("perdio", true);
        session.setAttribute("secreto_revelado", secreto);
        return "redirect:/juego";
    }

    /* -------- RANKING -------- */
    @GetMapping("/ranking")
    public String ranking(HttpSession session, Model model) {
        if (session.getAttribute("usuarioId") == null) return "redirect:/login";
        List<Juego> ranking = servicioJuego.obtenerRanking();
        model.addAttribute("ranking", ranking);
        model.addAttribute("username", session.getAttribute("usuarioNombre"));
        model.addAttribute("avatar", session.getAttribute("usuarioAvatar"));
        return "ranking";
    }
}
