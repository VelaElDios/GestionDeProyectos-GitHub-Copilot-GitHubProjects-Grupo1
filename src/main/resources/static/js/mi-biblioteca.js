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

function pintarBiblioteca(entradas) {
    cuerpoBiblioteca.replaceChildren();
    const hayEntradas = entradas.length > 0;
    contenedorBiblioteca.classList.toggle("oculto", !hayEntradas);
    avisoBibliotecaVacia.classList.toggle("oculto", hayEntradas);

    for (const entrada of entradas) {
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
        fila.appendChild(celdaBiblioteca(entrada.titulo.genero.nombre));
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
