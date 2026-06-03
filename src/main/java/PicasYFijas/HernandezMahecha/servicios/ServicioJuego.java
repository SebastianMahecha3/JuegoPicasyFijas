package PicasYFijas.HernandezMahecha.servicios;

import PicasYFijas.HernandezMahecha.entidades.Juego;
import PicasYFijas.HernandezMahecha.entidades.Usuario;
import PicasYFijas.HernandezMahecha.repositorios.RepositorioJuego;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ServicioJuego {
    @Autowired
    private RepositorioJuego repositorioJuego;

    /**
     * Genera un número secreto de 4 dígitos SIN repetidos.
     * Ejemplo válido:   "4827", "1093"
     * Ejemplo inválido: "1123", "4441"
     */
    public String generarSecreto() {
        List<Integer> digitos = new ArrayList<>(Arrays.asList(0,1,2,3,4,5,6,7,8,9));
        Collections.shuffle(digitos);

        // El primer dígito no puede ser 0
        if (digitos.get(0) == 0) {
            int indice = 1 + new Random().nextInt(9);
            Collections.swap(digitos, 0, indice);
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 4; i++) sb.append(digitos.get(i));
        return sb.toString();
    }

    /**
     * Valida que el intento del usuario:
     * - Tenga exactamente 4 dígitos
     * - No tenga dígitos repetidos
     */
    public boolean esIntentoValido(String intento) {
        if (intento == null || intento.length() != 4) return false;
        if (!intento.matches("\\d{4}"))               return false;
        return intento.chars().distinct().count() == 4; // sin repetidos
    }

    /**
     * Resultado de evaluar un intento.
     *
     * @param fijas  Dígito correcto en posición correcta
     * @param picas  Dígito correcto en posición incorrecta
     * @param gano   true si fijas == 4
     */
    public record ResultadoIntento(int fijas, int picas, boolean gano) {}

    /**
     * Evalúa un intento contra el número secreto.
     *
     * Ejemplo:
     *   secreto = "4827"
     *   intento = "4286"
     *   → fijas=1 (el 4 está en posición 0), picas=2 (el 2 y el 8 existen pero en otra posición)
     */
    public ResultadoIntento evaluar(String secreto, String intento) {
        if (!esIntentoValido(intento)) {
            throw new IllegalArgumentException(
                    "Intento inválido: debe tener 4 dígitos sin repetir. Recibido: " + intento
            );
        }

        int fijas = 0;
        int picas = 0;

        for (int i = 0; i < 4; i++) {
            if (intento.charAt(i) == secreto.charAt(i)) {
                fijas++;
            } else if (secreto.indexOf(intento.charAt(i)) >= 0) {
                picas++;
            }
        }

        return new ResultadoIntento(fijas, picas, fijas == 4);
    }

    // ----------------------------------------------------------------
    //  Persistencia
    // ----------------------------------------------------------------

    /**
     * Guarda una partida terminada en la base de datos.
     *
     * @param usuario  el jugador
     * @param intentos número de intentos usados
     * @param tiempo   segundos que tardó
     * @param gano     true si adivinó el número
     */
    public Juego guardarJuego(Usuario usuario, int intentos, long tiempo, boolean gano) {
        Juego juego = new Juego(intentos, tiempo, gano, usuario);
        return repositorioJuego.save(juego);
    }

    // ----------------------------------------------------------------
    //  Ranking y estadísticas
    // ----------------------------------------------------------------

    /** Ranking global: partidas ganadas ordenadas por menos intentos y menor tiempo. */
    public List<Juego> obtenerRanking() {
        return repositorioJuego.encontrarRanking();
    }

    /** Todas las partidas jugadas por un usuario. */
    public List<Juego> obtenerJuegosPorUsuario(Usuario usuario) {
        return repositorioJuego.findByUsuario(usuario);
    }

    /** Solo las partidas ganadas de un usuario. */
    public List<Juego> obtenerJuegosGanadosPorUsuario(Usuario usuario) {
        return repositorioJuego.findByUsuarioAndGanoTrue(usuario);
    }

    /** Total de partidas jugadas por un usuario. */
    public long contarJuegosPorUsuario(Usuario usuario) {
        return repositorioJuego.countByUsuario(usuario);
    }
}
