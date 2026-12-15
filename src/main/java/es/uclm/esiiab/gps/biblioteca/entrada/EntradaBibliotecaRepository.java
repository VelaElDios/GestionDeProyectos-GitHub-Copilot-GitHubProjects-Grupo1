package es.uclm.esiiab.gps.biblioteca.entrada;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EntradaBibliotecaRepository extends JpaRepository<EntradaBiblioteca, Long> {

    @EntityGraph(attributePaths = {"titulo", "titulo.genero"})
    List<EntradaBiblioteca> findAllByUsuario_IdOrderByTitulo_NombreAsc(Long usuarioId);

    @EntityGraph(attributePaths = {"titulo", "titulo.genero"})
    Optional<EntradaBiblioteca> findByUsuario_IdAndTitulo_Id(Long usuarioId, Long tituloId);

    @Modifying
    @Query("delete from EntradaBiblioteca entrada where entrada.titulo.id = :tituloId")
    void deleteByTituloId(@Param("tituloId") Long tituloId);
}
