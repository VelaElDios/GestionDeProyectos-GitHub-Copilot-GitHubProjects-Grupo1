package es.uclm.esiiab.gps.biblioteca.usuario;

import java.time.LocalDateTime;
import java.util.Locale;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String nombreUsuario;

    @Column(nullable = false, unique = true, length = 60)
    private String nombreUsuarioNormalizado;

    @Column(nullable = false, length = 60)
    private String contrasena;

    @Column(nullable = false)
    private LocalDateTime fechaAlta;

    protected Usuario() {
        // Constructor vacío requerido por JPA
    }

    Usuario(String nombreUsuario, String contrasena) {
        this.nombreUsuario = nombreUsuario;
        this.nombreUsuarioNormalizado = nombreUsuario.toLowerCase(Locale.ROOT);
        this.contrasena = contrasena;
        this.fechaAlta = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public LocalDateTime getFechaAlta() {
        return fechaAlta;
    }

    String hashContrasena() {
        return contrasena;
    }
}
