document.addEventListener("DOMContentLoaded", () => {
    const form = document.querySelector("[data-login-form]");
    const status = document.querySelector("[data-status]");

    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        status.textContent = "Accesso in corso...";
        status.className = "status";

        const formData = new FormData(form);
        const email = formData.get("email").trim();
        const password = formData.get("password");
        const authorization = `Basic ${btoa(`${email}:${password}`)}`;

        try {
            const response = await fetch("/me/account", {
                headers: {
                    Authorization: authorization
                }
            });

            if (!response.ok) {
                status.textContent = "Credenziali non valide";
                status.className = "status error";
                return;
            }

            const user = await response.json();

            sessionStorage.setItem(AUTH_HEADER_KEY, authorization);
            sessionStorage.setItem(AUTH_EMAIL_KEY, email);
            sessionStorage.setItem(AUTH_ROLE_KEY, user.role);

            status.textContent = "Accesso effettuato.";
            status.className = "status success";
            window.location.href = "/index.html";
        } catch (error) {
            status.textContent = "Errore durante l'accesso";
            status.className = "status error";
        }
    });
});
