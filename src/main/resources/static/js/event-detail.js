document.addEventListener("DOMContentLoaded", () => {
    const eventDetail = document.querySelector("[data-event-detail]");
    const feedbackPanel = document.querySelector("[data-feedback-panel]");
    const bookingPanel = document.querySelector("[data-booking-panel]");
    const bookingForm = document.querySelector("[data-booking-form]");
    const bookingStatus = document.querySelector("[data-booking-status]");
    const authAction = document.querySelector("[data-auth-action]");
    const email = sessionStorage.getItem(AUTH_EMAIL_KEY);
    const role = sessionStorage.getItem(AUTH_ROLE_KEY);
    const authorization = sessionStorage.getItem(AUTH_HEADER_KEY);
    const params = new URLSearchParams(window.location.search);
    const eventId = params.get("id");
    const ticketPrices = {
        STANDARD: "25.00",
        VIP: "75.00"
    };

    if (email && authAction) {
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

    if (!eventId) {
        eventDetail.innerHTML = `<p class="status error">Evento non trovato.</p>`;
        bookingPanel.hidden = true;
        return;
    }

    if (!authorization) {
        bookingPanel.innerHTML = `
            <h2>Prenota un ticket</h2>
            <p class="status">Per prenotare devi effettuare l'accesso.</p>
            <a class="button" href="/login.html">Accedi</a>
        `;
    }

    loadEvent();

    bookingForm.addEventListener("submit", (event) => {
        event.preventDefault();
        bookTicket();
    });

    function loadEvent() {
        fetch(`/events/${eventId}`)
            .then(async response => {
                const event = await readJson(response);

                if (!response.ok) {
                    throw new Error(event.message || "Evento non trovato.");
                }

                return event;
            })
            .then(event => {
                const startsAt = event.startsAt ? new Date(event.startsAt).toLocaleString("it-IT") : "Data da definire";
                const endsAt = event.endsAt ? new Date(event.endsAt).toLocaleString("it-IT") : "Data da definire";
                const seats = event.availableSeats ?? "-";
                const tags = event.tags || [];
                const speakers = event.speakers || [];
                const concluded = event.endsAt && new Date(event.endsAt) < new Date();

                eventDetail.innerHTML = `
                    <div>
                        <p class="eyebrow">Dettaglio evento</p>
                        <h1>${event.title}</h1>
                        <p>${event.description || "Nessuna descrizione disponibile."}</p>
                    </div>
                    <div class="detail-grid">
                        <div>
                            <h2>Quando</h2>
                            <p>Inizio: ${startsAt}</p>
                            <p>Fine: ${endsAt}</p>
                        </div>
                        <div>
                            <h2>Dove</h2>
                            <p>${event.venueName || "Venue da definire"}</p>
                        </div>
                        <div>
                            <h2>Posti</h2>
                            <p>${seats} disponibili</p>
                        </div>
                        <div>
                            <h2>Organizer</h2>
                            <p>${event.organizerEmail || "Organizer da definire"}</p>
                        </div>
                    </div>
                    <div class="detail-list">
                        <h2>Tag</h2>
                        <p>${formatNames(tags)}</p>
                    </div>
                    <div class="detail-list">
                        <h2>Speaker</h2>
                        <p>${formatNames(speakers)}</p>
                    </div>
                `;

                loadFeedbacks(concluded);
            })
            .catch(() => {
                eventDetail.innerHTML = `<p class="status error">Non riesco a caricare il dettaglio evento.</p>`;
                feedbackPanel.hidden = true;
                bookingPanel.hidden = true;
            });
    }

    function loadFeedbacks(concluded) {
        feedbackPanel.hidden = false;

        if (!concluded) {
            feedbackPanel.innerHTML = `
                <h2>Feedback</h2>
                <p class="status">I feedback saranno disponibili dopo la conclusione dell'evento.</p>
            `;
            return;
        }

        Promise.all([
            fetch(`/events/${eventId}/rating`).then(response => response.json()),
            fetch(`/events/${eventId}/feedbacks`).then(response => response.json())
        ])
            .then(([rating, feedbacks]) => {
                const average = Number(rating.averageRating || 0).toFixed(1);

                if (feedbacks.length === 0) {
                    feedbackPanel.innerHTML = `
                        <h2>Feedback</h2>
                        <p class="rating-summary">Media voti: ${average}/5</p>
                        <p class="status">Non ci sono ancora feedback per questo evento.</p>
                    `;
                    return;
                }

                feedbackPanel.innerHTML = `
                    <h2>Feedback</h2>
                    <p class="rating-summary">Media voti: ${average}/5</p>
                    <div class="feedback-list">
                        ${feedbacks.map(buildFeedbackCard).join("")}
                    </div>
                `;
            })
            .catch(() => {
                feedbackPanel.innerHTML = `
                    <h2>Feedback</h2>
                    <p class="status error">Non riesco a caricare i feedback.</p>
                `;
            });
    }

    function buildFeedbackCard(feedback) {
        return `
            <article class="feedback-card">
                <div class="meta">
                    <span>${feedback.userEmail || "Utente"}</span>
                    <span>${feedback.rating}/5</span>
                </div>
                <p>${feedback.comment || "Nessun commento."}</p>
            </article>
        `;
    }

    function bookTicket() {
        if (!authorization) {
            bookingStatus.textContent = "Devi effettuare l'accesso.";
            bookingStatus.className = "status error";
            return;
        }

        const formData = new FormData(bookingForm);
        const type = formData.get("type");
        const price = ticketPrices[type];
        const confirmed = confirm(`Confermi l'acquisto del ticket ${type} al prezzo di ${price} euro?`);

        if (!confirmed) {
            bookingStatus.textContent = "Prenotazione annullata.";
            bookingStatus.className = "status";
            return;
        }

        bookingStatus.textContent = "Prenotazione in corso...";
        bookingStatus.className = "status";

        fetch(`/events/${eventId}/book`, {
            method: "POST",
            headers: {
                Authorization: authorization,
                "Content-Type": "application/json"
            },
            body: JSON.stringify({ type: type })
        })
            .then(async response => {
                const body = await readJson(response);

                if (!response.ok) {
                    bookingStatus.textContent = body.message || "Prenotazione non riuscita.";
                    bookingStatus.className = "status error";
                    return;
                }

                bookingStatus.textContent = `Prenotazione confermata. Ticket ${body.type}, prezzo ${body.price} euro.`;
                bookingStatus.className = "status success";
                loadEvent();
            })
            .catch(() => {
                bookingStatus.textContent = "Errore durante la prenotazione.";
                bookingStatus.className = "status error";
            });
    }

    async function readJson(response) {
        const text = await response.text();

        if (!text) {
            return {};
        }

        return JSON.parse(text);
    }

    function formatNames(items) {
        if (items.length === 0) {
            return "Nessuno";
        }

        return items.map(item => item.name).join(", ");
    }
});
