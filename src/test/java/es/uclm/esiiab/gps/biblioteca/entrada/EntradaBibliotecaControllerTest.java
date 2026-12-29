package es.uclm.esiiab.gps.biblioteca.entrada;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import es.uclm.esiiab.gps.biblioteca.titulo.TituloRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class EntradaBibliotecaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TituloRepository titulos;

    @Test
    void exigeSesionEnTodosLosEndpoints() throws Exception {
        mockMvc.perform(get("/api/biblioteca"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Debes iniciar sesión."));
        mockMvc.perform(put("/api/biblioteca/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"VISTO\"}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/api/biblioteca/1"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(put("/api/biblioteca/1/valoracion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"puntuacion\":5}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/api/biblioteca/1/valoracion"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void guardaActualizaYEliminaUnaValoracionSinDuplicarLaEntrada() throws Exception {
        MockHttpSession sesion = crearSesion("ana");
        Long alienId = idDe("Alien");
        guardar(sesion, alienId, "PENDIENTE");

        mockMvc.perform(put("/api/biblioteca/" + alienId + "/valoracion")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"puntuacion\":4,\"resena\":\"Muy buena\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.puntuacion").value(4))
                .andExpect(jsonPath("$.resena").value("Muy buena"))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));

        mockMvc.perform(put("/api/biblioteca/" + alienId + "/valoracion")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"puntuacion\":5,\"resena\":\"Excelente\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.puntuacion").value(5))
                .andExpect(jsonPath("$.resena").value("Excelente"));

        mockMvc.perform(get("/api/biblioteca").session(sesion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].puntuacion").value(5))
                .andExpect(jsonPath("$[0].resena").value("Excelente"));

        mockMvc.perform(delete("/api/biblioteca/" + alienId + "/valoracion")
                        .session(sesion))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/biblioteca").session(sesion))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].puntuacion").doesNotExist())
                .andExpect(jsonPath("$[0].resena").doesNotExist());
    }

    @Test
    void conservaLaValoracionAlModificarElEstado() throws Exception {
        MockHttpSession sesion = crearSesion("ana");
        Long alienId = idDe("Alien");
        guardar(sesion, alienId, "PENDIENTE");
        mockMvc.perform(put("/api/biblioteca/" + alienId + "/valoracion")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"puntuacion\":3,\"resena\":\"Repetible\"}"))
                .andExpect(status().isOk());

        guardar(sesion, alienId, "VISTO");

        mockMvc.perform(get("/api/biblioteca").session(sesion))
                .andExpect(jsonPath("$[0].estado").value("VISTO"))
                .andExpect(jsonPath("$[0].puntuacion").value(3))
                .andExpect(jsonPath("$[0].resena").value("Repetible"));
    }

    @Test
    void validaPuntuacionYResena() throws Exception {
        MockHttpSession sesion = crearSesion("ana");
        Long alienId = idDe("Alien");
        guardar(sesion, alienId, "VISTO");

        mockMvc.perform(put("/api/biblioteca/" + alienId + "/valoracion")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"puntuacion\":null,\"resena\":\"Prueba\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("La puntuación es obligatoria."));
        mockMvc.perform(put("/api/biblioteca/" + alienId + "/valoracion")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"puntuacion\":0,\"resena\":\"Prueba\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("La puntuación debe estar entre 1 y 5."));
        mockMvc.perform(put("/api/biblioteca/" + alienId + "/valoracion")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"puntuacion\":6,\"resena\":\"Prueba\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("La puntuación debe estar entre 1 y 5."));
        mockMvc.perform(put("/api/biblioteca/" + alienId + "/valoracion")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"puntuacion\":5,\"resena\":\"" + "x".repeat(281) + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("La reseña no puede superar los 280 caracteres."));

        mockMvc.perform(put("/api/biblioteca/" + alienId + "/valoracion")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"puntuacion\":5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.puntuacion").value(5))
                .andExpect(jsonPath("$.resena").doesNotExist());
    }

    @Test
    void impideValorarTitulosFueraDeLaBibliotecaPersonal() throws Exception {
        MockHttpSession ana = crearSesion("ana");
        MockHttpSession luis = crearSesion("luis");
        Long alienId = idDe("Alien");
        guardar(ana, alienId, "VISTO");

        mockMvc.perform(put("/api/biblioteca/" + alienId + "/valoracion")
                        .session(luis)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"puntuacion\":5,\"resena\":\"Ajena\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El título no está en tu biblioteca personal."));

        mockMvc.perform(delete("/api/biblioteca/" + alienId + "/valoracion")
                        .session(luis))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El título no está en tu biblioteca personal."));

        mockMvc.perform(get("/api/biblioteca").session(ana))
                .andExpect(jsonPath("$[0].puntuacion").doesNotExist());
    }

    @Test
    void creaActualizaYEliminaUnaEntradaSinDuplicarla() throws Exception {
        MockHttpSession sesion = crearSesion("ana");
        Long alienId = idDe("Alien");

        MvcResult primeraRespuesta = mockMvc.perform(put("/api/biblioteca/" + alienId)
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"PENDIENTE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.titulo.nombre").value("Alien"))
                .andExpect(jsonPath("$.titulo.genero.nombre").value("Ciencia ficción"))
                .andExpect(jsonPath("$.usuario").doesNotExist())
                .andExpect(jsonPath("$.contrasena").doesNotExist())
                .andReturn();
        String idEntrada = com.jayway.jsonpath.JsonPath.read(
                primeraRespuesta.getResponse().getContentAsString(), "$.id").toString();

        mockMvc.perform(put("/api/biblioteca/" + alienId)
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"VISTO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("VISTO"))
                .andExpect(jsonPath("$.id").value(Long.valueOf(idEntrada)));
        mockMvc.perform(get("/api/biblioteca").session(sesion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(delete("/api/biblioteca/" + alienId).session(sesion))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/biblioteca/" + alienId).session(sesion))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/biblioteca").session(sesion))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void aislaLasBibliotecasPorUsuario() throws Exception {
        MockHttpSession ana = crearSesion("ana");
        MockHttpSession luis = crearSesion("luis");
        Long alienId = idDe("Alien");

        mockMvc.perform(put("/api/biblioteca/" + alienId)
                        .session(ana)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"VISTO\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/biblioteca").session(luis))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(get("/api/biblioteca").session(ana))
                .andExpect(jsonPath("$[0].titulo.nombre").value("Alien"))
                .andExpect(jsonPath("$[0].estado").value("VISTO"));
    }

    @Test
    void listaConTituloCompletoOrdenadaPorNombre() throws Exception {
        MockHttpSession sesion = crearSesion("ana");
        Long alienId = idDe("Alien");
        Long breakingBadId = idDe("Breaking Bad");
        guardar(sesion, alienId, "VISTO");
        guardar(sesion, breakingBadId, "ABANDONADO");

        mockMvc.perform(get("/api/biblioteca").session(sesion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].titulo.nombre").value("Alien"))
                .andExpect(jsonPath("$[0].titulo.tipo").value("PELICULA"))
                .andExpect(jsonPath("$[0].titulo.anio").value(1979))
                .andExpect(jsonPath("$[0].titulo.genero.nombre").value("Ciencia ficción"))
                .andExpect(jsonPath("$[1].titulo.nombre").value("Breaking Bad"));
    }

    @Test
    void devuelve404SiElTituloNoExiste() throws Exception {
        mockMvc.perform(put("/api/biblioteca/999999")
                        .session(crearSesion("ana"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"VISTO\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("El título no existe."));
    }

    @Test
    void rechazaEstadosInvalidos() throws Exception {
        MockHttpSession sesion = crearSesion("ana");
        Long alienId = idDe("Alien");
        mockMvc.perform(put("/api/biblioteca/" + alienId)
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"NO_EXISTE\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El estado no es válido."));
        mockMvc.perform(put("/api/biblioteca/" + alienId)
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":null}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El estado es obligatorio."));
    }

    @Test
    void borrarTituloEliminaSusEntradasEnLaMismaOperacion() throws Exception {
        MockHttpSession sesion = crearSesion("ana");
        Long alienId = idDe("Alien");
        guardar(sesion, alienId, "VISTO");

        mockMvc.perform(delete("/api/titulos/" + alienId))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/biblioteca").session(sesion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    private MockHttpSession crearSesion(String prefijo) throws Exception {
        String nombreUsuario = prefijo + "-" + UUID.randomUUID().toString().substring(0, 8);
        MvcResult resultado = mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreUsuario\":\"" + nombreUsuario
                                + "\",\"contrasena\":\"contrasena-segura\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        MockHttpSession sesion = (MockHttpSession) resultado.getRequest().getSession(false);
        assertNotNull(sesion);
        return sesion;
    }

    private Long idDe(String nombre) {
        return titulos.findAll().stream()
                .filter(titulo -> titulo.getNombre().equals(nombre))
                .findFirst().orElseThrow().getId();
    }

    private void guardar(MockHttpSession sesion, Long tituloId, String estado) throws Exception {
        mockMvc.perform(put("/api/biblioteca/" + tituloId)
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"" + estado + "\"}"))
                .andExpect(status().isOk());
    }
}
