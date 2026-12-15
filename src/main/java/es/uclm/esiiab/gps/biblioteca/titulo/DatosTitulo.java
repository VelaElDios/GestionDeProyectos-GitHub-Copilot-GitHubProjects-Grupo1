package es.uclm.esiiab.gps.biblioteca.titulo;

/** Datos que envía el cliente para crear o editar un título. */
public record DatosTitulo(String nombre, Integer anio, TipoTitulo tipo,
                          Integer duracionMinutos, Integer temporadas, Long generoId) {
}
