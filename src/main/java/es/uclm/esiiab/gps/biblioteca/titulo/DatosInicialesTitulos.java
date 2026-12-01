package es.uclm.esiiab.gps.biblioteca.titulo;

import java.util.List;

import es.uclm.esiiab.gps.biblioteca.genero.GeneroRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Carga unos títulos de ejemplo SOLO si la tabla está vacía.
 * Se ejecuta después de los géneros (@Order), porque los necesita.
 */
@Component
@Order(2)
public class DatosInicialesTitulos implements CommandLineRunner {

    private record Ejemplo(String nombre, int anio, TipoTitulo tipo, Integer duracionMinutos,
                           Integer temporadas, String genero) {
    }

    private static final List<Ejemplo> TITULOS = List.of(
            new Ejemplo("Alien", 1979, TipoTitulo.PELICULA, 117, null, "Ciencia ficción"),
            new Ejemplo("El viaje de Chihiro", 2001, TipoTitulo.PELICULA, 125, null, "Animación"),
            new Ejemplo("Parásitos", 2019, TipoTitulo.PELICULA, 132, null, "Thriller"),
            new Ejemplo("Breaking Bad", 2008, TipoTitulo.SERIE, null, 5, "Drama"),
            new Ejemplo("Stranger Things", 2016, TipoTitulo.SERIE, null, 4, "Fantasía"),
            new Ejemplo("The Office", 2005, TipoTitulo.SERIE, null, 9, "Comedia"));

    private final TituloRepository repositorio;
    private final GeneroRepository repositorioGeneros;

    public DatosInicialesTitulos(TituloRepository repositorio, GeneroRepository repositorioGeneros) {
        this.repositorio = repositorio;
        this.repositorioGeneros = repositorioGeneros;
    }

    @Override
    public void run(String... args) {
        if (repositorio.count() > 0) {
            return;
        }
        for (Ejemplo e : TITULOS) {
            repositorioGeneros.findAll().stream()
                    .filter(g -> g.getNombre().equals(e.genero()))
                    .findFirst()
                    .ifPresent(g -> repositorio.save(new Titulo(e.nombre(), e.anio(), e.tipo(),
                            e.duracionMinutos(), e.temporadas(), g)));
        }
    }
}
