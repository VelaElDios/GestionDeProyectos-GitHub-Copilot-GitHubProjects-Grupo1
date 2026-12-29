package es.uclm.esiiab.gps.biblioteca.titulo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TituloRepository extends JpaRepository<Titulo, Long> {

    /** Cada filtro es opcional: si llega a null no se aplica. El patrón va en minúsculas. */
    @Query("""
            select t from Titulo t
            where (:patron is null or lower(t.nombre) like :patron escape '!')
              and (:generoId is null or t.genero.id = :generoId)
              and (:anio is null or t.anio = :anio)
            order by t.nombre
            """)
    List<Titulo> buscar(@Param("patron") String patron,
                        @Param("generoId") Long generoId,
                        @Param("anio") Integer anio);

    boolean existsByNombreIgnoreCaseAndAnioAndTipo(String nombre, int anio, TipoTitulo tipo);

    boolean existsByNombreIgnoreCaseAndAnioAndTipoAndIdNot(String nombre, int anio, TipoTitulo tipo, Long id);
}
