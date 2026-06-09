document.addEventListener("DOMContentLoaded", () => {
    const authAction = document.querySelector("[data-auth-action]");
    const form = document.querySelector("[data-feedback-form]");
    const status = document.querySelector("[data-feedback-status]");
    const authorization = sessionStorage.getItem(AUTH_HEADER_KEY);
    const email = sessionStorage.getItem(AUTH_EMAIL_KEY);
    const role = sessionStorage.getItem(AUTH_ROLE_KEY);
    const params = new URLSearchParams(window.location.search);
    const eventId = params.get("eventId");

    setupNavbar();

    form.addEventListener("submit", (event) => {
        event.preventDefault();
        sendFeedback();
    });

    function setupNavbar() {
        if (!email || !authAction) {
            return;
        }

        authAction.innerHTML = `
            <a class="nav-link" href="/events.html">Eventi</a>
            <a class="nav-link" href="/my-bookings.html">Prenotazioni</a>
        `;

        if (role === "ADMIN") {
            authAction.innerHTML += `<a class="nav-link" href="/admin.html">Lista utenti</a>`;
        }

        if (role === "ORGANIZER" || role === "ADMIN") {
            authAction.innerHTML += `<a class="nav-link" href="/organizer-events.html">I miei eventi</a>`;
        }

        authAction.innerHTML += `
            <a class="nav-user" href="/me.html">${email} - ${role}</a>
            <button class="nav-link nav-button" type="button" data-logout>Esci</button>
        `;
        authAction.querySelector("[data-logout]").addEventListener("click", logout);
    }

    function sendFeedback() {
        if (!authorization) {
            status.textContent = "Devi effettuare l'accesso.";
            status.className = "status error";
            return;
        }

        if (!eventId) {
            status.textContent = "Evento non valido.";
            status.className = "status error";
            return;
        }

        const formData = new FormData(form);

        status.textContent = "Invio feedback...";
        status.className = "status";

        fetch(`/events/${eventId}/feedback`, {
            method: "POST",
            headers: {
                Authorization: authorization,
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                rating: Number(formData.get("rating")),
                comment: formData.get("comment").trim()
            })
        })
            .then(async response => {
                const body = await readJson(response);

                if (!response.ok) {
                    status.textContent = body.message || "Feedback non inviato.";
                    status.className = "status error";
                    return;
                }

                status.textContent = "Feedback inviato.";
                status.className = "status success";
                form.reset();
            })
            .catch(() => {
                status.textContent = "Errore durante l'invio feedback.";
                status.className = "status error";
            });
    }

    async function readJson(response) {
        const text = await response.text();

        if (!text) {
            return {};
        }

        return JSON.parse(text);
    }
});
