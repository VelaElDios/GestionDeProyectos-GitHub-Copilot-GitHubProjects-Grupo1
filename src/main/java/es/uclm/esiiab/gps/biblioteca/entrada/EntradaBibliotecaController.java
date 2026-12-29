package es.uclm.esiiab.gps.biblioteca.entrada;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import es.uclm.esiiab.gps.biblioteca.titulo.Titulo;
import es.uclm.esiiab.gps.biblioteca.titulo.TituloNoEncontradoException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/biblioteca")
public class EntradaBibliotecaController {

    private static final String ATRIBUTO_USUARIO_ID = "usuarioId";

    private final EntradaBibliotecaService servicio;

    public EntradaBibliotecaController(EntradaBibliotecaService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<EntradaBibliotecaRespuesta> listar(HttpServletRequest peticion) {
        return servicio.listar(usuarioId(peticion)).stream()
                .map(EntradaBibliotecaRespuesta::desde)
                .toList();
    }

    @PutMapping("/{tituloId}")
    public EntradaBibliotecaRespuesta guardar(@PathVariable Long tituloId,
                                               @RequestBody ActualizarEstado peticion,
                                               HttpServletRequest solicitud) {
        EntradaBiblioteca entrada = servicio.guardar(usuarioId(solicitud), tituloId, peticion.estado());
        return EntradaBibliotecaRespuesta.desde(entrada);
    }

    @DeleteMapping("/{tituloId}")
    public ResponseEntity<Void> eliminar(@PathVariable Long tituloId, HttpServletRequest peticion) {
        servicio.eliminar(usuarioId(peticion), tituloId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{tituloId}/valoracion")
    public EntradaBibliotecaRespuesta guardarValoracion(@PathVariable Long tituloId,
                                                         @RequestBody Valoracion valoracion,
                                                         HttpServletRequest peticion) {
        EntradaBiblioteca entrada = servicio.guardarValoracion(usuarioId(peticion), tituloId,
                valoracion.puntuacion(), valoracion.resena());
        return EntradaBibliotecaRespuesta.desde(entrada);
    }

    @DeleteMapping("/{tituloId}/valoracion")
    public ResponseEntity<Void> eliminarValoracion(@PathVariable Long tituloId,
                                                    HttpServletRequest peticion) {
        servicio.eliminarValoracion(usuarioId(peticion), tituloId);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(SesionBibliotecaNoIniciadaException.class)
    public ResponseEntity<Map<String, String>> sesionNoIniciada(SesionBibliotecaNoIniciadaException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(TituloNoEncontradoException.class)
    public ResponseEntity<Map<String, String>> tituloNoEncontrado(TituloNoEncontradoException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> datosNoValidos(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> cuerpoNoValido(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest()
                .body(Map.of("error", "El estado no es válido."));
    }

    private Long usuarioId(HttpServletRequest peticion) {
        HttpSession sesion = peticion.getSession(false);
        if (sesion == null || !(sesion.getAttribute(ATRIBUTO_USUARIO_ID) instanceof Long usuarioId)) {
            throw new SesionBibliotecaNoIniciadaException();
        }
        return usuarioId;
    }

    public record ActualizarEstado(EstadoVisionado estado) {
    }

    public record Valoracion(Integer puntuacion, String resena) {
    }

    public record EntradaBibliotecaRespuesta(Long id, EstadoVisionado estado,
                                             LocalDateTime fechaActualizacion, Titulo titulo,
                                             Integer puntuacion, String resena) {
        static EntradaBibliotecaRespuesta desde(EntradaBiblioteca entrada) {
            return new EntradaBibliotecaRespuesta(entrada.getId(), entrada.getEstado(),
                    entrada.getFechaActualizacion(), entrada.getTitulo(),
                    entrada.getPuntuacion(), entrada.getResena());
        }
    }
}
