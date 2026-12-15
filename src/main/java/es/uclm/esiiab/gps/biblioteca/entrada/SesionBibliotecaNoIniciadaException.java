package es.uclm.esiiab.gps.biblioteca.entrada;

public class SesionBibliotecaNoIniciadaException extends RuntimeException {

    public SesionBibliotecaNoIniciadaException() {
        super("Debes iniciar sesión.");
    }
}
