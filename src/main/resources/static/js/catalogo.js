// Página del catálogo: lista, añade, edita y borra películas y series
// usando la API REST /api/titulos (y /api/generos para el desplegable de géneros).

const API_TITULOS = "/api/titulos";
const API_GENEROS = "/api/generos";

const cuerpoTabla = document.getElementById("lista-titulos");
const contenedorTabla = document.getElementById("tabla-contenedor");
const avisoVacio = document.getElementById("catalogo-vacio");
const mensajeLista = document.getElementById("mensaje-lista");

const formulario = document.getElementById("form-titulo");
const tituloFormulario = document.getElementById("titulo-formulario");
const campoNombre = document.getElementById("nombre-titulo");
const campoTipo = document.getElementById("tipo-titulo");
const campoAnio = document.getElementById("anio-titulo");
const campoGenero = document.getElementById("genero-titulo");
const campoDuracion = document.getElementById("duracion-titulo");
const campoTemporadas = document.getElementById("temporadas-titulo");
const bloqueDuracion = document.getElementById("campo-duracion");
const bloqueTemporadas = document.getElementById("campo-temporadas");
const botonGuardar = document.getElementById("boton-guardar");
const botonCancelar = document.getElementById("boton-cancelar");
const mensajeFormulario = document.getElementById("mensaje-titulo");

const formularioBusqueda = document.getElementById("form-busqueda");
const campoBuscarTexto = document.getElementById("buscar-texto");
const campoBuscarGenero = document.getElementById("buscar-genero");
const campoBuscarAnio = document.getElementById("buscar-anio");
const botonLimpiar = document.getElementById("boton-limpiar");
const avisoSinResultados = document.getElementById("busqueda-sin-resultados");

// Id del título que se está editando (null = se está añadiendo uno nuevo).
let idEnEdicion = null;
let titulosActuales = [];
let estadosPorTitulo = new Map();
// Filtros de la última búsqueda; se mantienen al añadir, editar o borrar.
let filtros = new URLSearchParams();

function mostrarMensaje(elemento, texto, tipo) {
    elemento.textContent = texto;
    elemento.className = "mensaje " + (tipo || "");
}

// Llama a la API y devuelve { ok, datos }. datos es null si la respuesta no tiene cuerpo.
async function llamar(url, opciones) {
    const respuesta = await fetch(url, opciones);
    let datos = null;
    if (respuesta.status !== 204) {
        try {
            datos = await respuesta.json();
        } catch (e) {
            datos = null;
        }
    }
    return { ok: respuesta.ok, datos };
}

function etiquetaTipo(tipo) {
    return tipo === "SERIE" ? "Serie" : "Película";
}

function textoDuracion(titulo) {
    if (titulo.tipo === "SERIE") {
        return titulo.temporadas + (titulo.temporadas === 1 ? " temporada" : " temporadas");
    }
    return titulo.duracionMinutos + " min";
}

function celda(texto) {
    const td = document.createElement("td");
    td.textContent = texto;
    return td;
}

function pintarTitulos(titulos, idNuevo) {
    titulosActuales = titulos;
    cuerpoTabla.innerHTML = "";
    const hayTitulos = titulos.length > 0;
    contenedorTabla.classList.toggle("oculto", !hayTitulos);
    const hayFiltros = filtros.toString() !== "";
    avisoVacio.classList.toggle("oculto", hayTitulos || hayFiltros);
    avisoSinResultados.classList.toggle("oculto", hayTitulos || !hayFiltros);

    for (const titulo of titulos) {
        const fila = document.createElement("tr");
        if (titulo.id === idNuevo) {
            fila.className = "nuevo";
        }
        fila.appendChild(celda(titulo.nombre));
        fila.appendChild(celda(etiquetaTipo(titulo.tipo)));
        fila.appendChild(celda(titulo.anio));
        fila.appendChild(celda(titulo.genero.nombre));
        fila.appendChild(celda(textoDuracion(titulo)));

        const estado = document.createElement("td");
        estado.appendChild(crearControlEstado(titulo, estadosPorTitulo.get(titulo.id) || "", mensaje => {
            if (mensaje === "") {
                estadosPorTitulo.delete(titulo.id);
            } else {
                estadosPorTitulo.set(titulo.id, mensaje);
            }
        }, (texto, tipo) => mostrarMensaje(mensajeLista, texto, tipo)));
        fila.appendChild(estado);

        const acciones = document.createElement("td");
        acciones.className = "acciones";

        const botonEditar = document.createElement("button");
        botonEditar.type = "button";
        botonEditar.className = "secundario";
        botonEditar.textContent = "Editar";
        botonEditar.setAttribute("aria-label", "Editar " + titulo.nombre);
        botonEditar.addEventListener("click", () => empezarEdicion(titulo));

        const botonBorrar = document.createElement("button");
        botonBorrar.type = "button";
        botonBorrar.className = "peligro";
        botonBorrar.textContent = "Borrar";
        botonBorrar.setAttribute("aria-label", "Borrar " + titulo.nombre);
        botonBorrar.addEventListener("click", () => borrarTitulo(titulo));

        acciones.appendChild(botonEditar);
        acciones.appendChild(botonBorrar);
        fila.appendChild(acciones);
        cuerpoTabla.appendChild(fila);
    }
}

async function cargarTitulos(idNuevo) {
    try {
        const [respuestaTitulos, respuestaBiblioteca] = await Promise.all([
            llamar(filtros.toString() === "" ? API_TITULOS : API_TITULOS + "?" + filtros),
            llamar("/api/biblioteca")
        ]);
        if (!respuestaTitulos.ok) {
            throw new Error("Error de la API");
        }
        if (!respuestaBiblioteca.ok) {
            throw new Error((respuestaBiblioteca.datos && respuestaBiblioteca.datos.error)
                || "No se ha podido cargar tu biblioteca.");
        }
        estadosPorTitulo = new Map(respuestaBiblioteca.datos.map(entrada => [entrada.titulo.id, entrada.estado]));
        pintarTitulos(respuestaTitulos.datos, idNuevo);
    } catch (e) {
        cuerpoTabla.innerHTML = "";
        contenedorTabla.classList.add("oculto");
        avisoVacio.classList.add("oculto");
        avisoSinResultados.classList.add("oculto");
        mostrarMensaje(mensajeLista,
            e.message || "No se han podido cargar los títulos. Comprueba que la aplicación está arrancada.", "error");
    }
}

async function cargarGeneros() {
    try {
        const { ok, datos } = await llamar(API_GENEROS);
        if (!ok) {
            throw new Error("Error de la API");
        }
        for (const genero of datos) {
            const opcion = document.createElement("option");
            opcion.value = genero.id;
            opcion.textContent = genero.nombre;
            campoGenero.appendChild(opcion);
            campoBuscarGenero.appendChild(opcion.cloneNode(true));
        }
    } catch (e) {
        mostrarMensaje(mensajeFormulario, "No se han podido cargar los géneros.", "error");
    }
}

// Muestra la duración o las temporadas según el tipo elegido.
function actualizarCamposSegunTipo() {
    const esSerie = campoTipo.value === "SERIE";
    bloqueDuracion.classList.toggle("oculto", esSerie);
    bloqueTemporadas.classList.toggle("oculto", !esSerie);
}

function numeroOVacio(campo) {
    const valor = campo.value.trim();
    return valor === "" ? null : Number(valor);
}

function limpiarFormulario() {
    formulario.reset();
    idEnEdicion = null;
    tituloFormulario.textContent = "Añadir título";
    botonGuardar.textContent = "Guardar título";
    botonCancelar.classList.add("oculto");
    actualizarCamposSegunTipo();
}

function empezarEdicion(titulo) {
    idEnEdicion = titulo.id;
    campoNombre.value = titulo.nombre;
    campoTipo.value = titulo.tipo;
    campoAnio.value = titulo.anio;
    campoGenero.value = titulo.genero.id;
    campoDuracion.value = titulo.duracionMinutos === null ? "" : titulo.duracionMinutos;
    campoTemporadas.value = titulo.temporadas === null ? "" : titulo.temporadas;
    actualizarCamposSegunTipo();

    tituloFormulario.textContent = "Editar título";
    botonGuardar.textContent = "Guardar cambios";
    botonCancelar.classList.remove("oculto");
    mostrarMensaje(mensajeFormulario, "");
    mostrarMensaje(mensajeLista, "");
    formulario.scrollIntoView({ behavior: "smooth", block: "center" });
    campoNombre.focus();
}

async function borrarTitulo(titulo) {
    if (!window.confirm("¿Borrar \"" + titulo.nombre + "\"?")) {
        return;
    }
    try {
        const { ok, datos } = await llamar(API_TITULOS + "/" + titulo.id, { method: "DELETE" });
        if (!ok) {
            mostrarMensaje(mensajeLista,
                (datos && datos.error) || "No se ha podido borrar el título.", "error");
            return;
        }
        if (idEnEdicion === titulo.id) {
            limpiarFormulario();
        }
        mostrarMensaje(mensajeFormulario, "");
        mostrarMensaje(mensajeLista, "Título borrado: " + titulo.nombre + ".", "exito");
        await cargarTitulos();
    } catch (e) {
        mostrarMensaje(mensajeLista, "No se ha podido conectar con la aplicación.", "error");
    }
}

formulario.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    const esSerie = campoTipo.value === "SERIE";
    const datos = {
        nombre: campoNombre.value.trim(),
        anio: numeroOVacio(campoAnio),
        tipo: campoTipo.value,
        duracionMinutos: esSerie ? null : numeroOVacio(campoDuracion),
        temporadas: esSerie ? numeroOVacio(campoTemporadas) : null,
        generoId: campoGenero.value === "" ? null : Number(campoGenero.value)
    };
    const editando = idEnEdicion !== null;
    const url = editando ? API_TITULOS + "/" + idEnEdicion : API_TITULOS;

    try {
        const { ok, datos: respuesta } = await llamar(url, {
            method: editando ? "PUT" : "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(datos)
        });
        if (!ok) {
            mostrarMensaje(mensajeFormulario,
                (respuesta && respuesta.error) || "No se ha podido guardar el título.", "error");
            return;
        }
        mostrarMensaje(mensajeLista, "");
        limpiarFormulario();
        mostrarMensaje(mensajeFormulario,
            editando ? "Título actualizado." : "Título añadido: " + respuesta.nombre + ".", "exito");
        await cargarTitulos(respuesta.id);
    } catch (e) {
        mostrarMensaje(mensajeFormulario, "No se ha podido conectar con la aplicación.", "error");
    }
});

formularioBusqueda.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    const anio = campoBuscarAnio.value.trim();
    if (anio !== "" && !/^\d{1,9}$/.test(anio)) {
        mostrarMensaje(mensajeLista, "El año debe ser un número.", "error");
        return;
    }
    const nuevos = new URLSearchParams();
    const texto = campoBuscarTexto.value.trim();
    if (texto !== "") {
        nuevos.set("texto", texto);
    }
    if (campoBuscarGenero.value !== "") {
        nuevos.set("generoId", campoBuscarGenero.value);
    }
    if (anio !== "") {
        nuevos.set("anio", anio);
    }
    filtros = nuevos;
    mostrarMensaje(mensajeLista, "");
    await cargarTitulos();
});

botonLimpiar.addEventListener("click", async () => {
    formularioBusqueda.reset();
    filtros = new URLSearchParams();
    mostrarMensaje(mensajeLista, "");
    await cargarTitulos();
});

botonCancelar.addEventListener("click", () => {
    limpiarFormulario();
    mostrarMensaje(mensajeFormulario, "");
});

campoTipo.addEventListener("change", actualizarCamposSegunTipo);

actualizarCamposSegunTipo();
cargarGeneros();
cargarTitulos();
