document.addEventListener("DOMContentLoaded", () => {
    const eventGrid = document.querySelector("[data-events]");
    const authAction = document.querySelector("[data-auth-action]");
    const email = sessionStorage.getItem(AUTH_EMAIL_KEY);
    const role = sessionStorage.getItem(AUTH_ROLE_KEY);

    if (email && authAction) {
        authAction.innerHTML = "";

        authAction.innerHTML += `<a class="nav-link" href="/events.html">Eventi</a>`;
        authAction.innerHTML += `<a class="nav-link" href="/my-bookings.html">Prenotazioni</a>`;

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

    if (!eventGrid) {
        return;
    }

    fetch("/events?page=0&size=30&sort=startsAt,asc")
        .then(response => response.json())
        .then(page => {
            const now = new Date();
            const events = (page.content || [])
                .filter(event => !event.endsAt || new Date(event.endsAt) >= now)
                .slice(0, 8);

            if (events.length === 0) {
                eventGrid.innerHTML = `<p class="status">Non ci sono prossimi eventi disponibili.</p>`;
                return;
            }

            eventGrid.innerHTML = "";

            for (const event of events) {
                const date = event.startsAt ? new Date(event.startsAt).toLocaleString("it-IT") : "Data da definire";
                const seats = event.availableSeats ?? "-";

                eventGrid.innerHTML += `
                    <article class="event-card">
                        <p class="card-date">${date}</p>
                        <h3>${event.title}</h3>
                        <p>${event.description || "Nessuna descrizione disponibile."}</p>
                        <div class="meta">
                            <span>${event.venueName || "Venue da definire"}</span>
                            <span>${seats} posti</span>
                        </div>
                        <a class="button detail-button card-action" href="/event-detail.html?id=${event.id}">Dettaglio</a>
                    </article>
                `;
            }
        })
        .catch(() => {
            eventGrid.innerHTML = `<p class="status error">Non riesco a caricare gli eventi.</p>`;
        });
});
