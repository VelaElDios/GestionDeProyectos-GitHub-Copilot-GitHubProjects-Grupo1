package es.uclm.esiiab.gps.biblioteca.entrada;

import java.util.List;

import es.uclm.esiiab.gps.biblioteca.titulo.Titulo;
import es.uclm.esiiab.gps.biblioteca.titulo.TituloNoEncontradoException;
import es.uclm.esiiab.gps.biblioteca.titulo.TituloRepository;
import es.uclm.esiiab.gps.biblioteca.usuario.Usuario;
import es.uclm.esiiab.gps.biblioteca.usuario.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EntradaBibliotecaService {

    private final EntradaBibliotecaRepository repositorio;
    private final UsuarioRepository repositorioUsuarios;
    private final TituloRepository repositorioTitulos;

    public EntradaBibliotecaService(EntradaBibliotecaRepository repositorio,
                                    UsuarioRepository repositorioUsuarios,
                                    TituloRepository repositorioTitulos) {
        this.repositorio = repositorio;
        this.repositorioUsuarios = repositorioUsuarios;
        this.repositorioTitulos = repositorioTitulos;
    }

    @Transactional(readOnly = true)
    public List<EntradaBiblioteca> listar(Long usuarioId) {
        usuario(usuarioId);
        return repositorio.findAllByUsuario_IdOrderByTitulo_NombreAsc(usuarioId);
    }

    @Transactional
    public EntradaBiblioteca guardar(Long usuarioId, Long tituloId, EstadoVisionado estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado es obligatorio.");
        }

        Usuario usuario = usuario(usuarioId);
        Titulo titulo = repositorioTitulos.findById(tituloId)
                .orElseThrow(TituloNoEncontradoException::new);
        EntradaBiblioteca entrada = repositorio.findByUsuario_IdAndTitulo_Id(usuarioId, tituloId)
                .orElseGet(() -> new EntradaBiblioteca(usuario, titulo, estado));
        if (entrada.getId() != null) {
            entrada.actualizarEstado(estado);
        }
        return repositorio.save(entrada);
    }

    @Transactional
    public void eliminar(Long usuarioId, Long tituloId) {
        usuario(usuarioId);
        repositorio.findByUsuario_IdAndTitulo_Id(usuarioId, tituloId)
                .ifPresent(repositorio::delete);
    }

    @Transactional
    public EntradaBiblioteca guardarValoracion(Long usuarioId, Long tituloId,
                                                Integer puntuacion, String resena) {
        usuario(usuarioId);
        repositorioTitulos.findById(tituloId)
                .orElseThrow(TituloNoEncontradoException::new);
        EntradaBiblioteca entrada = repositorio.findByUsuario_IdAndTitulo_Id(usuarioId, tituloId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El título no está en tu biblioteca personal."));

        if (puntuacion == null) {
            throw new IllegalArgumentException("La puntuación es obligatoria.");
        }
        if (puntuacion < 1 || puntuacion > 5) {
            throw new IllegalArgumentException("La puntuación debe estar entre 1 y 5.");
        }

        String resenaNormalizada = resena == null ? null : resena.trim();
        if (resenaNormalizada != null && resenaNormalizada.isEmpty()) {
            resenaNormalizada = null;
        }
        if (resenaNormalizada != null && resenaNormalizada.length() > 280) {
            throw new IllegalArgumentException(
                    "La reseña no puede superar los 280 caracteres.");
        }

        entrada.actualizarValoracion(puntuacion, resenaNormalizada);
        return repositorio.save(entrada);
    }

    @Transactional
    public void eliminarValoracion(Long usuarioId, Long tituloId) {
        usuario(usuarioId);
        repositorioTitulos.findById(tituloId)
                .orElseThrow(TituloNoEncontradoException::new);
        EntradaBiblioteca entrada = repositorio.findByUsuario_IdAndTitulo_Id(usuarioId, tituloId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El título no está en tu biblioteca personal."));
        entrada.eliminarValoracion();
        repositorio.save(entrada);
    }

    private Usuario usuario(Long usuarioId) {
        return repositorioUsuarios.findById(usuarioId)
                .orElseThrow(SesionBibliotecaNoIniciadaException::new);
    }
}
