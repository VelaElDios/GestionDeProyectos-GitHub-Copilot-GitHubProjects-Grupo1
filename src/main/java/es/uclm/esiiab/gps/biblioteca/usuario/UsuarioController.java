package es.uclm.esiiab.gps.biblioteca.usuario;

import java.util.Map;
import java.util.Optional;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UsuarioController {

    private static final String ATRIBUTO_USUARIO_ID = "usuarioId";
    private static final String ERROR_CREDENCIALES = "Usuario o contraseña incorrectos";

    private final UsuarioService servicio;

    public UsuarioController(UsuarioService servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/api/usuarios")
    public ResponseEntity<UsuarioRespuesta> registrar(
            @RequestBody Credenciales credenciales,
            HttpServletRequest peticion) {
        Usuario usuario = servicio.registrar(credenciales.nombreUsuario(), credenciales.contrasena());
        peticion.getSession(true).setAttribute(ATRIBUTO_USUARIO_ID, usuario.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta(usuario));
    }

    @PostMapping("/api/sesion")
    public ResponseEntity<?> iniciarSesion(
            @RequestBody Credenciales credenciales,
            HttpServletRequest peticion) {
        Optional<Usuario> usuario = servicio.autenticar(credenciales.nombreUsuario(), credenciales.contrasena());
        if (usuario.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", ERROR_CREDENCIALES));
        }

        peticion.getSession(true).setAttribute(ATRIBUTO_USUARIO_ID, usuario.get().getId());
        return ResponseEntity.ok(respuesta(usuario.get()));
    }

    @DeleteMapping("/api/sesion")
    public ResponseEntity<Void> cerrarSesion(HttpServletRequest peticion) {
        HttpSession sesion = peticion.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/sesion")
    public ResponseEntity<?> obtenerSesion(HttpServletRequest peticion) {
        HttpSession sesion = peticion.getSession(false);
        if (sesion == null || !(sesion.getAttribute(ATRIBUTO_USUARIO_ID) instanceof Long usuarioId)) {
            return sesionNoIniciada();
        }

        Optional<Usuario> usuario = servicio.buscarPorId(usuarioId);
        if (usuario.isEmpty()) {
            return sesionNoIniciada();
        }
        return ResponseEntity.ok(respuesta(usuario.get()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> datosNoValidos(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }

    private static ResponseEntity<Map<String, String>> sesionNoIniciada() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "No hay una sesión iniciada"));
    }

    private static UsuarioRespuesta respuesta(Usuario usuario) {
        return new UsuarioRespuesta(usuario.getId(), usuario.getNombreUsuario());
    }

    public record Credenciales(String nombreUsuario, String contrasena) {
    }

    public record UsuarioRespuesta(Long id, String nombreUsuario) {
    }
}
