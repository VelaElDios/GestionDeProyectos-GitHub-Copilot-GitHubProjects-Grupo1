package es.uclm.esiiab.gps.biblioteca.usuario;

import java.util.Locale;
import java.util.Optional;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository repositorio;
    private final BCryptPasswordEncoder codificador;

    public UsuarioService(UsuarioRepository repositorio, BCryptPasswordEncoder codificador) {
        this.repositorio = repositorio;
        this.codificador = codificador;
    }

    @Transactional
    public Usuario registrar(String nombreUsuario, String contrasena) {
        validarNombreUsuario(nombreUsuario);
        validarContrasena(contrasena);

        String normalizado = nombreUsuario.toLowerCase(Locale.ROOT);
        if (repositorio.existsByNombreUsuarioNormalizado(normalizado)) {
            throw new IllegalArgumentException("Ese nombre de usuario ya está en uso");
        }

        return repositorio.save(new Usuario(nombreUsuario, codificador.encode(contrasena)));
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> autenticar(String nombreUsuario, String contrasena) {
        if (nombreUsuario == null || contrasena == null) {
            return Optional.empty();
        }

        return repositorio.findByNombreUsuarioNormalizado(nombreUsuario.toLowerCase(Locale.ROOT))
                .filter(usuario -> codificador.matches(contrasena, usuario.hashContrasena()));
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorId(Long id) {
        return repositorio.findById(id);
    }

    private void validarNombreUsuario(String nombreUsuario) {
        if (nombreUsuario == null || nombreUsuario.isBlank()) {
            throw new IllegalArgumentException("El nombre de usuario es obligatorio");
        }
        if (nombreUsuario.length() < 3 || nombreUsuario.length() > 20) {
            throw new IllegalArgumentException("El nombre de usuario debe tener entre 3 y 20 caracteres");
        }
        if (nombreUsuario.chars().anyMatch(Character::isWhitespace)) {
            throw new IllegalArgumentException("El nombre de usuario no puede contener espacios");
        }
    }

    private void validarContrasena(String contrasena) {
        if (contrasena == null || contrasena.length() < 8) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres");
        }
        if (contrasena.length() > 72) {
            throw new IllegalArgumentException("La contraseña no puede superar 72 caracteres");
        }
    }
}
