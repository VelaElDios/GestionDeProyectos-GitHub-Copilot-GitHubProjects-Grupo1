package es.uclm.esiiab.gps.biblioteca.entrada;

import java.time.LocalDateTime;

import es.uclm.esiiab.gps.biblioteca.titulo.Titulo;
import es.uclm.esiiab.gps.biblioteca.usuario.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "titulo_id"}))
public class EntradaBiblioteca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "titulo_id", nullable = false)
    private Titulo titulo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoVisionado estado;

    @Column(nullable = false)
    private LocalDateTime fechaActualizacion;

    @Column
    private Integer puntuacion;

    @Column(length = 280)
    private String resena;

    protected EntradaBiblioteca() {
        // Constructor vacío requerido por JPA
    }

    public EntradaBiblioteca(Usuario usuario, Titulo titulo, EstadoVisionado estado) {
        this.usuario = usuario;
        this.titulo = titulo;
        this.estado = estado;
        this.fechaActualizacion = LocalDateTime.now();
    }

    public void actualizarEstado(EstadoVisionado estado) {
        this.estado = estado;
        this.fechaActualizacion = LocalDateTime.now();
    }

    public void actualizarValoracion(Integer puntuacion, String resena) {
        this.puntuacion = puntuacion;
        this.resena = resena;
    }

    public void eliminarValoracion() {
        this.puntuacion = null;
        this.resena = null;
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Titulo getTitulo() {
        return titulo;
    }

    public EstadoVisionado getEstado() {
        return estado;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public Integer getPuntuacion() {
        return puntuacion;
    }

    public String getResena() {
        return resena;
    }
}
