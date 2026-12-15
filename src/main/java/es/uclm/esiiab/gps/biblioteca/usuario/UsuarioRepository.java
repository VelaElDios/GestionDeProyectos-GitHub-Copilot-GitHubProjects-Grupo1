package es.uclm.esiiab.gps.biblioteca.usuario;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByNombreUsuarioNormalizado(String nombreUsuarioNormalizado);

    Optional<Usuario> findByNombreUsuarioNormalizado(String nombreUsuarioNormalizado);
}
