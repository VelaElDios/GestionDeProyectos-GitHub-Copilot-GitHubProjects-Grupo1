package es.uclm.esiiab.gps.biblioteca.titulo;

import es.uclm.esiiab.gps.biblioteca.genero.Genero;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/**
 * Película o serie del catálogo, común a todos los usuarios.
 * Las películas tienen duración en minutos y las series, número de temporadas.
 */
@Entity
public class Titulo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false)
    private int anio;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoTitulo tipo;

    /** Solo para películas. */
    private Integer duracionMinutos;

    /** Solo para series. */
    private Integer temporadas;

    @ManyToOne(optional = false)
    @JoinColumn(name = "genero_id", nullable = false)
    private Genero genero;

    protected Titulo() {
        // Constructor vacío requerido por JPA
    }

    public Titulo(String nombre, int anio, TipoTitulo tipo, Integer duracionMinutos,
                  Integer temporadas, Genero genero) {
        actualizar(nombre, anio, tipo, duracionMinutos, temporadas, genero);
    }

    public void actualizar(String nombre, int anio, TipoTitulo tipo, Integer duracionMinutos,
                           Integer temporadas, Genero genero) {
        this.nombre = nombre;
        this.anio = anio;
        this.tipo = tipo;
        this.duracionMinutos = duracionMinutos;
        this.temporadas = temporadas;
        this.genero = genero;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public int getAnio() {
        return anio;
    }

    public TipoTitulo getTipo() {
        return tipo;
    }

    public Integer getDuracionMinutos() {
        return duracionMinutos;
    }

    public Integer getTemporadas() {
        return temporadas;
    }

    public Genero getGenero() {
        return genero;
    }
}
