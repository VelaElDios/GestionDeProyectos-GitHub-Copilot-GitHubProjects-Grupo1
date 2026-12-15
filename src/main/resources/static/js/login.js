const formularioLogin = document.querySelector("#form-login");
const mensajeLogin = document.querySelector("#mensaje-login");

formularioLogin.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    mensajeLogin.textContent = "";
    mensajeLogin.classList.remove("error");

    const credenciales = {
        nombreUsuario: formularioLogin.elements.nombreUsuario.value,
        contrasena: formularioLogin.elements.contrasena.value
    };

    try {
        const respuesta = await fetch("/api/sesion", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(credenciales)
        });

        if (!respuesta.ok) {
            const resultado = await respuesta.json();
            throw new Error(resultado.error || "No se pudo iniciar sesión.");
        }

        window.location.assign("index.html");
    } catch (error) {
        mensajeLogin.textContent = error.message || "No se pudo conectar con el servidor.";
        mensajeLogin.classList.add("error");
    }
});
