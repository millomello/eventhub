document.addEventListener("DOMContentLoaded", () => {
    const form = document.querySelector("[data-signup-form]");
    const status = document.querySelector("[data-status]");

    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        status.textContent = "Registrazione in corso...";
        status.className = "status";

        const formData = new FormData(form);
        const payload = {
            email: formData.get("email").trim(),
            password: formData.get("password"),
            firstName: formData.get("firstName").trim(),
            lastName: formData.get("lastName").trim()
        };

        try {
            const response = await fetch("/auth/signup", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(payload)
            });

            if (!response.ok) {
                const error = await response.json();
                status.textContent = error.message || "Registrazione non riuscita";
                status.className = "status error";
                return;
            }

            status.textContent = "Account creato. Ora puoi accedere.";
            status.className = "status success";
            form.reset();
        } catch (error) {
            status.textContent = "Errore durante la registrazione";
            status.className = "status error";
        }
    });
});
