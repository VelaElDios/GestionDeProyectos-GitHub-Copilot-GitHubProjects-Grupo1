package es.uclm.esiiab.gps.biblioteca.titulo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TituloRepository extends JpaRepository<Titulo, Long> {

    List<Titulo> findAllByOrderByNombreAsc();

    boolean existsByNombreIgnoreCaseAndAnioAndTipo(String nombre, int anio, TipoTitulo tipo);

    boolean existsByNombreIgnoreCaseAndAnioAndTipoAndIdNot(String nombre, int anio, TipoTitulo tipo, Long id);
}
