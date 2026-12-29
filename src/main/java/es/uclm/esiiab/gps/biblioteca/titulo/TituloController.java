package es.uclm.esiiab.gps.biblioteca.titulo;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * API REST del catálogo de películas y series.
 *   GET    /api/titulos        lista los títulos ordenados por nombre; filtros opcionales
 *                              y combinables: ?texto=&generoId=&anio=
 *   GET    /api/titulos/{id}   devuelve un título
 *   POST   /api/titulos        crea un título
 *   PUT    /api/titulos/{id}   edita un título
 *   DELETE /api/titulos/{id}   borra un título
 * Cuerpo de POST y PUT: {"nombre", "anio", "tipo", "duracionMinutos", "temporadas", "generoId"}
 */
@RestController
@RequestMapping("/api/titulos")
public class TituloController {

    private final TituloService servicio;

    public TituloController(TituloService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Titulo> listar(@RequestParam(required = false) String texto,
                               @RequestParam(required = false) Long generoId,
                               @RequestParam(required = false) String anio) {
        return servicio.buscar(texto, generoId, anio);
    }

    @GetMapping("/{id}")
    public Titulo obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping
    public ResponseEntity<Titulo> crear(@RequestBody DatosTitulo datos) {
        Titulo creado = servicio.crear(datos);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PutMapping("/{id}")
    public Titulo actualizar(@PathVariable Long id, @RequestBody DatosTitulo datos) {
        return servicio.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> datosNoValidos(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> cuerpoNoValido(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest()
                .body(Map.of("error", "Los datos enviados no son válidos."));
    }

    @ExceptionHandler(TituloNoEncontradoException.class)
    public ResponseEntity<Map<String, String>> noEncontrado(TituloNoEncontradoException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
    }
}
