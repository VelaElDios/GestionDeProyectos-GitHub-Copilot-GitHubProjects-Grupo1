const cuerpoBiblioteca = document.getElementById("lista-biblioteca");
const contenedorBiblioteca = document.getElementById("tabla-biblioteca-contenedor");
const avisoBibliotecaVacia = document.getElementById("biblioteca-vacia");
const mensajeBiblioteca = document.getElementById("mensaje-biblioteca");

function mostrarMensajeBiblioteca(texto, tipo) {
    mensajeBiblioteca.textContent = texto;
    mensajeBiblioteca.className = "mensaje " + (tipo || "");
}

function celdaBiblioteca(texto) {
    const celda = document.createElement("td");
    celda.textContent = texto;
    return celda;
}

function etiquetaTipoBiblioteca(tipo) {
    return tipo === "SERIE" ? "Serie" : "Película";
}

function crearControlValoracion(entrada, mostrarMensaje) {
    const contenedor = document.createElement("div");
    contenedor.className = "valoracion";

    const titulo = document.createElement("strong");
    titulo.textContent = "Mi valoración";
    contenedor.appendChild(titulo);

    const selector = document.createElement("select");
    selector.setAttribute("aria-label", "Puntuación de " + entrada.titulo.nombre);
    const opcionInicial = document.createElement("option");
    opcionInicial.value = "";
    opcionInicial.textContent = "Sin puntuación";
    selector.appendChild(opcionInicial);
    for (let estrellas = 1; estrellas <= 5; estrellas++) {
        const opcion = document.createElement("option");
        opcion.value = String(estrellas);
        opcion.textContent = "★".repeat(estrellas) + " (" + estrellas + ")";
        selector.appendChild(opcion);
    }
    selector.value = entrada.puntuacion ? String(entrada.puntuacion) : "";
    contenedor.appendChild(selector);

    const resena = document.createElement("textarea");
    resena.rows = 3;
    resena.maxLength = 280;
    resena.setAttribute("aria-label", "Reseña de " + entrada.titulo.nombre);
    resena.placeholder = "Escribe una reseña breve...";
    resena.value = entrada.resena || "";
    contenedor.appendChild(resena);

    const contador = document.createElement("small");
    contador.className = "contador-resena";
    contenedor.appendChild(contador);

    const actualizarContador = () => {
        contador.textContent = resena.value.length + "/280 caracteres";
    };
    resena.addEventListener("input", actualizarContador);
    actualizarContador();

    const botones = document.createElement("div");
    botones.className = "acciones-valoracion";

    const guardar = document.createElement("button");
    guardar.type = "button";
    guardar.textContent = "Guardar valoración";

    const quitar = document.createElement("button");
    quitar.type = "button";
    quitar.className = "peligro";
    quitar.textContent = "Quitar valoración";

    guardar.addEventListener("click", async () => {
        if (selector.value === "") {
            mostrarMensaje("Selecciona una puntuación entre 1 y 5 estrellas.", "error");
            return;
        }
        guardar.disabled = true;
        quitar.disabled = true;
        try {
            const respuesta = await fetch("/api/biblioteca/" + entrada.titulo.id + "/valoracion", {
                method: "PUT",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({
                    puntuacion: Number(selector.value),
                    resena: resena.value
                })
            });
            const datos = await respuesta.json().catch(() => null);
            if (!respuesta.ok) {
                throw new Error((datos && datos.error) || "No se ha podido guardar la valoración.");
            }
            entrada.puntuacion = datos.puntuacion;
            entrada.resena = datos.resena;
            selector.value = datos.puntuacion ? String(datos.puntuacion) : "";
            resena.value = datos.resena || "";
            actualizarContador();
            mostrarMensaje("Valoración guardada para " + entrada.titulo.nombre + ".", "exito");
        } catch (error) {
            mostrarMensaje(error.message || "No se ha podido guardar la valoración.", "error");
        } finally {
            guardar.disabled = false;
            quitar.disabled = false;
        }
    });

    quitar.addEventListener("click", async () => {
        guardar.disabled = true;
        quitar.disabled = true;
        try {
            const respuesta = await fetch("/api/biblioteca/" + entrada.titulo.id + "/valoracion", {
                method: "DELETE"
            });
            if (!respuesta.ok) {
                const datos = await respuesta.json().catch(() => null);
                throw new Error((datos && datos.error) || "No se ha podido quitar la valoración.");
            }
            entrada.puntuacion = null;
            entrada.resena = null;
            selector.value = "";
            resena.value = "";
            actualizarContador();
            mostrarMensaje("Valoración quitada de " + entrada.titulo.nombre + ".", "exito");
        } catch (error) {
            mostrarMensaje(error.message || "No se ha podido quitar la valoración.", "error");
        } finally {
            guardar.disabled = false;
            quitar.disabled = false;
        }
    });

    botones.appendChild(guardar);
    botones.appendChild(quitar);
    contenedor.appendChild(botones);
    return contenedor;
}

function pintarBiblioteca(entradas) {
    cuerpoBiblioteca.replaceChildren();
    const hayEntradas = entradas.length > 0;
    contenedorBiblioteca.classList.toggle("oculto", !hayEntradas);
    avisoBibliotecaVacia.classList.toggle("oculto", hayEntradas);

    for (const entrada of entradas) {
        if (!entrada || !entrada.titulo) {
            continue;
        }
        const fila = document.createElement("tr");
        fila.appendChild(celdaBiblioteca(entrada.titulo.nombre));
        const celdaEstado = document.createElement("td");
        celdaEstado.appendChild(crearControlEstado(entrada.titulo, entrada.estado, estado => {
            if (estado === "") {
                fila.remove();
                const quedanEntradas = cuerpoBiblioteca.children.length > 0;
                contenedorBiblioteca.classList.toggle("oculto", !quedanEntradas);
                avisoBibliotecaVacia.classList.toggle("oculto", quedanEntradas);
            }
        }, mostrarMensajeBiblioteca));
        fila.appendChild(celdaEstado);
        fila.appendChild(celdaBiblioteca(etiquetaTipoBiblioteca(entrada.titulo.tipo)));
        fila.appendChild(celdaBiblioteca(entrada.titulo.anio));
        fila.appendChild(celdaBiblioteca(
            entrada.titulo.genero && entrada.titulo.genero.nombre
                ? entrada.titulo.genero.nombre
                : "Sin género"
        ));
        const celdaValoracion = document.createElement("td");
        celdaValoracion.appendChild(crearControlValoracion(entrada, (texto, tipo) => {
            mostrarMensajeBiblioteca(texto, tipo);
        }));
        fila.appendChild(celdaValoracion);
        cuerpoBiblioteca.appendChild(fila);
    }
}

async function cargarBiblioteca() {
    try {
        const respuesta = await fetch("/api/biblioteca");
        let datos = null;
        try {
            datos = await respuesta.json();
        } catch (error) {
            datos = null;
        }
        if (!respuesta.ok) {
            throw new Error((datos && datos.error) || "No se ha podido cargar tu biblioteca.");
        }
        pintarBiblioteca(datos);
    } catch (error) {
        cuerpoBiblioteca.replaceChildren();
        contenedorBiblioteca.classList.add("oculto");
        avisoBibliotecaVacia.classList.add("oculto");
        mostrarMensajeBiblioteca(error.message || "No se ha podido conectar con la aplicación.", "error");
    }
}

cargarBiblioteca();
