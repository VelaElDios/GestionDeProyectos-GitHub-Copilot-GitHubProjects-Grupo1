package es.uclm.esiiab.gps.biblioteca.usuario;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void registraUsuarioYIniciaSesionSinExponerLaContrasena() throws Exception {
        String nombreUsuario = nombreDePrueba();
        MvcResult resultado = mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(nombreUsuario, "contrasena-segura")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nombreUsuario").value(nombreUsuario))
                .andExpect(jsonPath("$.contrasena").doesNotExist())
                .andExpect(jsonPath("$.fechaAlta").doesNotExist())
                .andReturn();

        MockHttpSession sesion = (MockHttpSession) resultado.getRequest().getSession(false);
        assertNotNull(sesion);
        mockMvc.perform(get("/api/sesion").session(sesion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreUsuario").value(nombreUsuario))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$.contrasena").doesNotExist());

        Usuario guardado = usuarioRepository.findByNombreUsuarioNormalizado(nombreUsuario.toLowerCase())
                .orElseThrow();
        String hash = jdbcTemplate.queryForObject(
                "SELECT contrasena FROM usuario WHERE id = ?", String.class, guardado.getId());
        assertNotNull(hash);
        assertTrue(hash.startsWith("$2"));
        assertNotEquals("contrasena-segura", hash);
    }

    @Test
    void rechazaNombresDuplicadosSinDistinguirMayusculas() throws Exception {
        String nombreUsuario = nombreDePrueba();
        crearUsuario(nombreUsuario, "contrasena-segura");

        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(nombreUsuario.toUpperCase(), "otra-contrasena")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Ese nombre de usuario ya está en uso"));
    }

    @Test
    void rechazaNombresInvalidos() throws Exception {
        rechazarRegistro("ab", "El nombre de usuario debe tener entre 3 y 20 caracteres");
        rechazarRegistro("abcdefghijklmnopqrstu", "El nombre de usuario debe tener entre 3 y 20 caracteres");
        rechazarRegistro("nombre con espacio", "El nombre de usuario no puede contener espacios");
        rechazarRegistro(nombreDePrueba(), "La contraseña no puede superar 72 caracteres",
                "x".repeat(73));
    }

    @Test
    void rechazaContrasenasCortas() throws Exception {
        rechazarRegistro(nombreDePrueba(), "La contraseña debe tener al menos 8 caracteres", "corta");
    }

    @Test
    void credencialesIncorrectasDevuelvenElMismoError() throws Exception {
        String nombreUsuario = nombreDePrueba();
        crearUsuario(nombreUsuario, "contrasena-segura");

        mockMvc.perform(post("/api/sesion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(nombreUsuario, "incorrecta")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Usuario o contraseña incorrectos"));

        mockMvc.perform(post("/api/sesion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(nombreDePrueba(), "contrasena-segura")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Usuario o contraseña incorrectos"));
    }

    @Test
    void iniciarSesionPermiteRecuperarSesionYCerrarSesion() throws Exception {
        String nombreUsuario = nombreDePrueba();
        crearUsuario(nombreUsuario, "contrasena-segura");

        MvcResult resultado = mockMvc.perform(post("/api/sesion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(nombreUsuario, "contrasena-segura")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreUsuario").value(nombreUsuario))
                .andExpect(jsonPath("$.contrasena").doesNotExist())
                .andReturn();

        MockHttpSession sesion = (MockHttpSession) resultado.getRequest().getSession(false);
        assertNotNull(sesion);
        mockMvc.perform(delete("/api/sesion").session(sesion))
                .andExpect(status().isNoContent());
        assertTrue(sesion.isInvalid());
    }

    @Test
    void requiereSesionParaConsultarSesionActual() throws Exception {
        mockMvc.perform(get("/api/sesion"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").exists());
        mockMvc.perform(get("/api/generos"))
                .andExpect(status().isOk());
    }

    private void crearUsuario(String nombreUsuario, String contrasena) throws Exception {
        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(nombreUsuario, contrasena)))
                .andExpect(status().isCreated());
    }

    private void rechazarRegistro(String nombreUsuario, String mensaje) throws Exception {
        rechazarRegistro(nombreUsuario, mensaje, "contrasena-segura");
    }

    private void rechazarRegistro(String nombreUsuario, String mensaje, String contrasena) throws Exception {
        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(nombreUsuario, contrasena)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(mensaje));
    }

    private String cuerpo(String nombreUsuario, String contrasena) {
        return "{\"nombreUsuario\":\"" + nombreUsuario + "\",\"contrasena\":\"" + contrasena + "\"}";
    }

    private String nombreDePrueba() {
        return "u" + UUID.randomUUID().toString().replace("-", "").substring(0, 18);
    }
}
