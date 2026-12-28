const OPCIONES_ESTADO = [
    { valor: "", etiqueta: "Sin marcar", guardado: "sin marcar" },
    { valor: "VISTO", etiqueta: "Visto", guardado: "visto" },
    { valor: "PENDIENTE", etiqueta: "Pendiente", guardado: "pendiente" },
    { valor: "ABANDONADO", etiqueta: "Abandonado", guardado: "abandonado" }
];

function crearControlEstado(titulo, estado, alGuardar, mostrarMensaje) {
    const selector = document.createElement("select");
    selector.setAttribute("aria-label", "Mi estado de " + titulo.nombre);
    for (const opcionEstado of OPCIONES_ESTADO) {
        const opcion = document.createElement("option");
        opcion.value = opcionEstado.valor;
        opcion.textContent = opcionEstado.etiqueta;
        selector.appendChild(opcion);
    }
    selector.value = estado;
    selector.addEventListener("change", async () => {
        const estadoAnterior = selector.dataset.estadoAnterior || "";
        const estadoNuevo = selector.value;
        selector.disabled = true;
        try {
            const respuesta = await fetch("/api/biblioteca/" + titulo.id, {
                method: estadoNuevo === "" ? "DELETE" : "PUT",
                headers: { "Content-Type": "application/json" },
                ...(estadoNuevo === "" ? {} : { body: JSON.stringify({ estado: estadoNuevo }) })
            });
            let datos = null;
            if (respuesta.status !== 204) {
                try {
                    datos = await respuesta.json();
                } catch (error) {
                    datos = null;
                }
            }
            if (!respuesta.ok) {
                throw new Error((datos && datos.error) || "No se ha podido guardar el estado.");
            }
            selector.dataset.estadoAnterior = estadoNuevo;
            alGuardar(estadoNuevo);
            const etiqueta = OPCIONES_ESTADO.find(opcionEstado => opcionEstado.valor === estadoNuevo).guardado;
            mostrarMensaje(`Guardado: ${titulo.nombre} está ${etiqueta}.`, "exito");
        } catch (error) {
            selector.value = estadoAnterior;
            mostrarMensaje(error.message || "No se ha podido guardar el estado.", "error");
        } finally {
            selector.disabled = false;
        }
    });
    selector.dataset.estadoAnterior = estado;
    return selector;
}
