package es.uclm.esiiab.gps.biblioteca.titulo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Year;

import es.uclm.esiiab.gps.biblioteca.genero.GeneroRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class TituloControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GeneroRepository generos;

    @Autowired
    private TituloRepository titulos;

    private Long generoId(String nombre) {
        return generos.findAll().stream()
                .filter(g -> g.getNombre().equals(nombre))
                .findFirst().orElseThrow().getId();
    }

    private Long idDe(String nombre) {
        return titulos.findAll().stream()
                .filter(t -> t.getNombre().equals(nombre))
                .findFirst().orElseThrow().getId();
    }

    private static String texto(String valor) {
        return valor == null ? "null" : "\"" + valor + "\"";
    }

    private static String json(String nombre, Integer anio, String tipo,
                               Integer duracion, Integer temporadas, Long generoId) {
        return "{\"nombre\":" + texto(nombre) + ",\"anio\":" + anio + ",\"tipo\":" + texto(tipo)
                + ",\"duracionMinutos\":" + duracion + ",\"temporadas\":" + temporadas
                + ",\"generoId\":" + generoId + "}";
    }

    @Test
    void listaLosTitulosIniciales() throws Exception {
        mockMvc.perform(get("/api/titulos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(6))
                .andExpect(jsonPath("$[0].nombre").value("Alien"))
                .andExpect(jsonPath("$[0].tipo").value("PELICULA"))
                .andExpect(jsonPath("$[0].duracionMinutos").value(117))
                .andExpect(jsonPath("$[0].genero.nombre").value("Ciencia ficción"));
    }

    @Test
    void buscaPorTextoSinDistinguirMayusculas() throws Exception {
        mockMvc.perform(get("/api/titulos").param("texto", "ALI"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Alien"));
    }

    @Test
    void trataLosComodinesComoTextoNormal() throws Exception {
        mockMvc.perform(get("/api/titulos").param("texto", "%"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void filtraPorGenero() throws Exception {
        mockMvc.perform(get("/api/titulos").param("generoId", generoId("Drama").toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Breaking Bad"));
    }

    @Test
    void filtraPorAnio() throws Exception {
        mockMvc.perform(get("/api/titulos").param("anio", "2008"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Breaking Bad"));
    }

    @Test
    void combinaTodosLosFiltros() throws Exception {
        mockMvc.perform(get("/api/titulos")
                        .param("texto", "bad")
                        .param("generoId", generoId("Drama").toString())
                        .param("anio", "2008"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Breaking Bad"));
    }

    @Test
    void devuelveListaVaciaSiNadaCoincide() throws Exception {
        mockMvc.perform(get("/api/titulos").param("texto", "ali").param("anio", "2008"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void rechazaUnAnioNoNumerico() throws Exception {
        mockMvc.perform(get("/api/titulos").param("anio", "dosmil"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El año debe ser un número."));
    }

    @Test
    void obtieneUnTitulo() throws Exception {
        mockMvc.perform(get("/api/titulos/" + idDe("Breaking Bad")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Breaking Bad"))
                .andExpect(jsonPath("$.tipo").value("SERIE"))
                .andExpect(jsonPath("$.temporadas").value(5));
    }

    @Test
    void creaUnaPelicula() throws Exception {
        mockMvc.perform(post("/api/titulos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("  Matrix ", 1999, "PELICULA", 136, null, generoId("Ciencia ficción"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nombre").value("Matrix"))
                .andExpect(jsonPath("$.anio").value(1999))
                .andExpect(jsonPath("$.tipo").value("PELICULA"))
                .andExpect(jsonPath("$.duracionMinutos").value(136))
                .andExpect(jsonPath("$.temporadas").doesNotExist())
                .andExpect(jsonPath("$.genero.nombre").value("Ciencia ficción"));

        mockMvc.perform(get("/api/titulos"))
                .andExpect(jsonPath("$.length()").value(7));
    }

    @Test
    void creaUnaSerie() throws Exception {
        mockMvc.perform(post("/api/titulos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Dark", 2017, "SERIE", null, 3, generoId("Thriller"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("SERIE"))
                .andExpect(jsonPath("$.temporadas").value(3))
                .andExpect(jsonPath("$.duracionMinutos").doesNotExist());
    }

    @Test
    void editaUnTitulo() throws Exception {
        Long id = idDe("Alien");
        mockMvc.perform(put("/api/titulos/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Alien, el octavo pasajero", 1979, "PELICULA", 117, null,
                                generoId("Terror"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.nombre").value("Alien, el octavo pasajero"))
                .andExpect(jsonPath("$.genero.nombre").value("Terror"));

        mockMvc.perform(get("/api/titulos/" + id))
                .andExpect(jsonPath("$.nombre").value("Alien, el octavo pasajero"));
    }

    @Test
    void permiteGuardarUnTituloEditadoSinCambiarSuNombre() throws Exception {
        mockMvc.perform(put("/api/titulos/" + idDe("Alien"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Alien", 1979, "PELICULA", 120, null, generoId("Ciencia ficción"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duracionMinutos").value(120));
    }

    @Test
    void borraUnTitulo() throws Exception {
        Long id = idDe("The Office");
        mockMvc.perform(delete("/api/titulos/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/titulos/" + id))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/titulos"))
                .andExpect(jsonPath("$.length()").value(5));
    }

    @Test
    void devuelve404SiElTituloNoExiste() throws Exception {
        mockMvc.perform(get("/api/titulos/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("El título no existe."));
        mockMvc.perform(put("/api/titulos/9999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Matrix", 1999, "PELICULA", 136, null, generoId("Drama"))))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/titulos/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rechazaUnTituloSinNombre() throws Exception {
        mockMvc.perform(post("/api/titulos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("  ", 1999, "PELICULA", 136, null, generoId("Drama"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El título es obligatorio."));
    }

    @Test
    void rechazaUnNombreDemasiadoLargo() throws Exception {
        mockMvc.perform(post("/api/titulos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("a".repeat(101), 1999, "PELICULA", 136, null, generoId("Drama"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void rechazaUnTituloSinAnio() throws Exception {
        mockMvc.perform(post("/api/titulos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Matrix", null, "PELICULA", 136, null, generoId("Drama"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El año es obligatorio."));
    }

    @Test
    void rechazaUnAnioFueraDeRango() throws Exception {
        mockMvc.perform(post("/api/titulos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Matrix", 1800, "PELICULA", 136, null, generoId("Drama"))))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/titulos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Matrix", Year.now().getValue() + 6, "PELICULA", 136, null,
                                generoId("Drama"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rechazaUnTituloSinGenero() throws Exception {
        mockMvc.perform(post("/api/titulos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Matrix", 1999, "PELICULA", 136, null, null)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El género es obligatorio."));
    }

    @Test
    void rechazaUnGeneroInexistente() throws Exception {
        mockMvc.perform(post("/api/titulos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Matrix", 1999, "PELICULA", 136, null, 9999L)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El género indicado no existe."));
    }

    @Test
    void rechazaUnTituloSinTipoOConTipoDesconocido() throws Exception {
        mockMvc.perform(post("/api/titulos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Matrix", 1999, null, 136, null, generoId("Drama"))))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/titulos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Matrix", 1999, "DOCUMENTAL", 136, null, generoId("Drama"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void rechazaUnaPeliculaSinDuracionOConTemporadas() throws Exception {
        mockMvc.perform(post("/api/titulos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Matrix", 1999, "PELICULA", null, null, generoId("Drama"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("La duración es obligatoria."));
        mockMvc.perform(post("/api/titulos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Matrix", 1999, "PELICULA", 136, 2, generoId("Drama"))))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/titulos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Matrix", 1999, "PELICULA", 0, null, generoId("Drama"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rechazaUnaSerieSinTemporadasOConDuracion() throws Exception {
        mockMvc.perform(post("/api/titulos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Dark", 2017, "SERIE", null, null, generoId("Thriller"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El número de temporadas es obligatorio."));
        mockMvc.perform(post("/api/titulos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Dark", 2017, "SERIE", 50, 3, generoId("Thriller"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Una serie no tiene duración en minutos."));
    }

    @Test
    void rechazaUnTituloDuplicado() throws Exception {
        mockMvc.perform(post("/api/titulos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("alien", 1979, "PELICULA", 117, null, generoId("Terror"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Ya existe una película llamada \"alien\" del año 1979."));
    }

    @Test
    void permiteElMismoNombreSiCambiaElAnioOElTipo() throws Exception {
        mockMvc.perform(post("/api/titulos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Alien", 2024, "PELICULA", 110, null, generoId("Terror"))))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/titulos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Alien", 1979, "SERIE", null, 2, generoId("Terror"))))
                .andExpect(status().isCreated());
    }

    @Test
    void rechazaEditarUnTituloHastaDuplicarOtro() throws Exception {
        mockMvc.perform(put("/api/titulos/" + idDe("Parásitos"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Alien", 1979, "PELICULA", 117, null, generoId("Thriller"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }
}
