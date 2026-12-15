const formularioRegistro = document.querySelector("#form-registro");
const mensajeRegistro = document.querySelector("#mensaje-registro");

formularioRegistro.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    mensajeRegistro.textContent = "";
    mensajeRegistro.classList.remove("error");

    const credenciales = {
        nombreUsuario: formularioRegistro.elements.nombreUsuario.value,
        contrasena: formularioRegistro.elements.contrasena.value
    };

    try {
        const respuesta = await fetch("/api/usuarios", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(credenciales)
        });

        if (!respuesta.ok) {
            const resultado = await respuesta.json();
            throw new Error(resultado.error || "No se pudo crear la cuenta.");
        }

        window.location.assign("index.html");
    } catch (error) {
        mensajeRegistro.textContent = error.message || "No se pudo conectar con el servidor.";
        mensajeRegistro.classList.add("error");
    }
});
