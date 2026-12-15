const cabeceraSesion = document.querySelector("#sesion-usuario");

async function comprobarSesion() {
    try {
        const respuesta = await fetch("/api/sesion");
        if (respuesta.status === 401) {
            window.location.replace("login.html");
            return;
        }
        if (!respuesta.ok) {
            throw new Error("No se pudo comprobar la sesión.");
        }

        const usuario = await respuesta.json();
        const saludo = document.createElement("span");
        saludo.textContent = `Hola, ${usuario.nombreUsuario}`;

        const cerrarSesion = document.createElement("button");
        cerrarSesion.type = "button";
        cerrarSesion.textContent = "Cerrar sesión";
        cerrarSesion.addEventListener("click", async () => {
            try {
                const cierre = await fetch("/api/sesion", { method: "DELETE" });
                if (!cierre.ok) {
                    throw new Error("No se pudo cerrar la sesión.");
                }
                window.location.assign("login.html");
            } catch (error) {
                mostrarErrorSesion(error);
            }
        });

        cabeceraSesion.append(saludo, cerrarSesion);
    } catch (error) {
        mostrarErrorSesion(error);
    }
}

function mostrarErrorSesion(error) {
    const mensaje = document.createElement("p");
    mensaje.className = "mensaje error";
    mensaje.setAttribute("role", "alert");
    mensaje.textContent = error.message || "No se pudo comprobar la sesión.";
    cabeceraSesion.replaceChildren(mensaje);
}

comprobarSesion();
