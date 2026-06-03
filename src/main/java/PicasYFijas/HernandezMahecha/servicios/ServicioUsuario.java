package PicasYFijas.HernandezMahecha.servicios;

import PicasYFijas.HernandezMahecha.dto.UsuarioDto;
import PicasYFijas.HernandezMahecha.entidades.Usuario;
import PicasYFijas.HernandezMahecha.repositorios.RepositorioUsuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class ServicioUsuario {

    public static final List<String> AVATARES_DISPONIBLES = Arrays.asList(
            "avatar1.png",
            "avatar2.png",
            "avatar3.png",
            "avatar4.png",
            "avatar5.png",
            "avatar6.png"
    );

    @Autowired
    private RepositorioUsuario repositorioUsuario;

    public UsuarioDto registrar(String username, String contraseña, String avatar, UsuarioDto usuarioDto) {
        if (repositorioUsuario.existsByUsername(username)) {
            throw new IllegalArgumentException("El nombre de usuario ya existe: " + username);
        }
        if (!AVATARES_DISPONIBLES.contains(avatar)) {
            throw new IllegalArgumentException("Avatar inválido. Opciones: " + AVATARES_DISPONIBLES);
        }
        Usuario usuario = Usuario.builder()
                .username(usuarioDto.getUsername())
                .contraseña(usuarioDto.getContraseña())
                .avatar(usuarioDto.getAvatar())
                .build();

        Usuario usuarioGuardado = repositorioUsuario.save(usuario);

        UsuarioDto resultadoDto = new UsuarioDto();

        resultadoDto.setUsername(usuarioGuardado.getUsername());
        resultadoDto.setContraseña(usuarioGuardado.getContraseña());
        resultadoDto.setAvatar(usuarioGuardado.getAvatar());

        return resultadoDto;
    }

    public Optional<Usuario> buscarPorUsername(String username) {
        return repositorioUsuario.findByUsername(username);
    }

    public Optional<Usuario> buscarPorId(Long id) {
        return repositorioUsuario.findById(id);
    }

    public List<String> obtenerAvataresDisponibles() {
        return AVATARES_DISPONIBLES;
    }

    public List<Usuario> listarTodos() {
        return repositorioUsuario.findAll();
    }
}
