package es.uclm.esiiab.gps.biblioteca.titulo;

/** Se pide un título que no existe en el catálogo. */
public class TituloNoEncontradoException extends RuntimeException {

    public TituloNoEncontradoException() {
        super("El título no existe.");
    }
}
