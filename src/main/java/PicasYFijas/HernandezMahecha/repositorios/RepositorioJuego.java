package PicasYFijas.HernandezMahecha.repositorios;

import PicasYFijas.HernandezMahecha.entidades.Juego;
import PicasYFijas.HernandezMahecha.entidades.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface RepositorioJuego extends JpaRepository<Juego, Long> {

    List<Juego> findByUsuario(Usuario usuario);

    List<Juego> findByUsuarioAndGanoTrue(Usuario usuario);

    @Query("""
        SELECT j FROM Juego j
        WHERE j.gano = true
        ORDER BY j.intentos ASC, j.tiempo ASC
    """)
    List<Juego> encontrarRanking();

    long countByUsuario(Usuario usuario);
}
