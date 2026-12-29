package es.uclm.esiiab.gps.biblioteca.titulo;

import java.time.Year;
import java.util.List;
import java.util.Locale;

import es.uclm.esiiab.gps.biblioteca.entrada.EntradaBibliotecaRepository;
import es.uclm.esiiab.gps.biblioteca.genero.Genero;
import es.uclm.esiiab.gps.biblioteca.genero.GeneroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lógica de negocio del catálogo. Las validaciones y la comprobación de duplicados
 * van aquí, no en el controlador.
 */
@Service
public class TituloService {

    private static final int ANIO_MINIMO = 1888;
    private static final int MARGEN_ANIOS_FUTUROS = 5;
    private static final int LONGITUD_MAXIMA_NOMBRE = 100;
    private static final int DURACION_MAXIMA = 1000;
    private static final int TEMPORADAS_MAXIMAS = 100;

    private final TituloRepository repositorio;
    private final GeneroRepository repositorioGeneros;
    private final EntradaBibliotecaRepository repositorioEntradas;

    public TituloService(TituloRepository repositorio, GeneroRepository repositorioGeneros,
                         EntradaBibliotecaRepository repositorioEntradas) {
        this.repositorio = repositorio;
        this.repositorioGeneros = repositorioGeneros;
        this.repositorioEntradas = repositorioEntradas;
    }

    @Transactional(readOnly = true)
    public List<Titulo> buscar(String texto, Long generoId, String anio) {
        return repositorio.buscar(patron(texto), generoId, anioBuscado(anio));
    }

    @Transactional(readOnly = true)
    public Titulo obtener(Long id) {
        return repositorio.findById(id).orElseThrow(TituloNoEncontradoException::new);
    }

    @Transactional
    public Titulo crear(DatosTitulo datos) {
        String nombre = validar(datos);
        if (repositorio.existsByNombreIgnoreCaseAndAnioAndTipo(nombre, datos.anio(), datos.tipo())) {
            throw duplicado(nombre, datos);
        }
        Genero genero = buscarGenero(datos.generoId());
        return repositorio.save(new Titulo(nombre, datos.anio(), datos.tipo(),
                datos.duracionMinutos(), datos.temporadas(), genero));
    }

    @Transactional
    public Titulo actualizar(Long id, DatosTitulo datos) {
        Titulo titulo = obtener(id);
        String nombre = validar(datos);
        if (repositorio.existsByNombreIgnoreCaseAndAnioAndTipoAndIdNot(nombre, datos.anio(), datos.tipo(), id)) {
            throw duplicado(nombre, datos);
        }
        Genero genero = buscarGenero(datos.generoId());
        titulo.actualizar(nombre, datos.anio(), datos.tipo(),
                datos.duracionMinutos(), datos.temporadas(), genero);
        return titulo;
    }

    @Transactional
    public void eliminar(Long id) {
        Titulo titulo = obtener(id);
        repositorioEntradas.deleteByTituloId(id);
        repositorio.delete(titulo);
    }

    /** Convierte el texto buscado en un patrón LIKE, tratando % y _ como caracteres normales. */
    private String patron(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        String literal = texto.strip().toLowerCase(Locale.ROOT)
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
        return "%" + literal + "%";
    }

    private Integer anioBuscado(String anio) {
        if (anio == null || anio.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(anio.strip());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El año debe ser un número.");
        }
    }

    /** Valida los datos y devuelve el nombre ya recortado. */
    private String validar(DatosTitulo datos) {
        if (datos == null || datos.nombre() == null || datos.nombre().isBlank()) {
            throw new IllegalArgumentException("El título es obligatorio.");
        }
        String nombre = datos.nombre().strip();
        if (nombre.length() > LONGITUD_MAXIMA_NOMBRE) {
            throw new IllegalArgumentException(
                    "El título no puede superar " + LONGITUD_MAXIMA_NOMBRE + " caracteres.");
        }
        if (datos.anio() == null) {
            throw new IllegalArgumentException("El año es obligatorio.");
        }
        int anioMaximo = Year.now().getValue() + MARGEN_ANIOS_FUTUROS;
        if (datos.anio() < ANIO_MINIMO || datos.anio() > anioMaximo) {
            throw new IllegalArgumentException(
                    "El año debe estar entre " + ANIO_MINIMO + " y " + anioMaximo + ".");
        }
        if (datos.tipo() == null) {
            throw new IllegalArgumentException("El tipo (película o serie) es obligatorio.");
        }
        if (datos.generoId() == null) {
            throw new IllegalArgumentException("El género es obligatorio.");
        }
        if (datos.tipo() == TipoTitulo.PELICULA) {
            validarPelicula(datos);
        } else {
            validarSerie(datos);
        }
        return nombre;
    }

    private void validarPelicula(DatosTitulo datos) {
        if (datos.duracionMinutos() == null) {
            throw new IllegalArgumentException("La duración es obligatoria.");
        }
        if (datos.duracionMinutos() < 1 || datos.duracionMinutos() > DURACION_MAXIMA) {
            throw new IllegalArgumentException(
                    "La duración debe estar entre 1 y " + DURACION_MAXIMA + " minutos.");
        }
        if (datos.temporadas() != null) {
            throw new IllegalArgumentException("Una película no tiene temporadas.");
        }
    }

    private void validarSerie(DatosTitulo datos) {
        if (datos.temporadas() == null) {
            throw new IllegalArgumentException("El número de temporadas es obligatorio.");
        }
        if (datos.temporadas() < 1 || datos.temporadas() > TEMPORADAS_MAXIMAS) {
            throw new IllegalArgumentException(
                    "Las temporadas deben estar entre 1 y " + TEMPORADAS_MAXIMAS + ".");
        }
        if (datos.duracionMinutos() != null) {
            throw new IllegalArgumentException("Una serie no tiene duración en minutos.");
        }
    }

    private Genero buscarGenero(Long generoId) {
        return repositorioGeneros.findById(generoId)
                .orElseThrow(() -> new IllegalArgumentException("El género indicado no existe."));
    }

    private IllegalArgumentException duplicado(String nombre, DatosTitulo datos) {
        String tipo = datos.tipo() == TipoTitulo.PELICULA ? "una película" : "una serie";
        return new IllegalArgumentException(
                "Ya existe " + tipo + " llamada \"" + nombre + "\" del año " + datos.anio() + ".");
    }
}
