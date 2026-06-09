document.addEventListener("DOMContentLoaded", () => {
    const authAction = document.querySelector("[data-auth-action]");
    const pageStatus = document.querySelector("[data-page-status]");
    const bookingsContainer = document.querySelector("[data-bookings]");
    const authorization = sessionStorage.getItem(AUTH_HEADER_KEY);
    const email = sessionStorage.getItem(AUTH_EMAIL_KEY);
    const role = sessionStorage.getItem(AUTH_ROLE_KEY);

    setupNavbar();
    bookingsContainer.addEventListener("click", handleCancelClick);
    loadBookings();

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

    function loadBookings() {
        if (!authorization) {
            pageStatus.innerHTML = `Per vedere le tue prenotazioni devi effettuare il login. <a href="/login.html">Accedi</a>`;
            pageStatus.className = "status error";
            return;
        }

        fetch("/me/bookings", {
            headers: {
                Authorization: authorization
            }
        })
            .then(response => response.json())
            .then(bookings => {
                pageStatus.hidden = true;
                bookingsContainer.hidden = false;

                if (bookings.length === 0) {
                    bookingsContainer.innerHTML = `<p class="status">Non hai ancora prenotazioni.</p>`;
                    return;
                }

                showBookingSections(bookings);
            })
            .catch(() => {
                pageStatus.textContent = "Non riesco a caricare le prenotazioni.";
                pageStatus.className = "status error";
            });
    }

    function showBookingSections(bookings) {
        const futureBookings = bookings.filter(booking => !isConcluded(booking));
        const concludedBookings = bookings.filter(booking => isConcluded(booking));

        bookingsContainer.innerHTML = `
            ${buildBookingSection("Prossimi eventi", futureBookings, "Non hai prenotazioni per eventi futuri.")}
            ${buildBookingSection("Eventi conclusi", concludedBookings, "Non hai prenotazioni per eventi conclusi.")}
        `;
    }

    function buildBookingSection(title, bookings, emptyMessage) {
        if (bookings.length === 0) {
            return `
                <section class="booking-section">
                    <h2>${title}</h2>
                    <p class="status">${emptyMessage}</p>
                </section>
            `;
        }

        return `
            <section class="booking-section">
                <h2>${title}</h2>
                <div class="event-grid">
                    ${bookings.map(buildBookingCard).join("")}
                </div>
            </section>
        `;
    }

    function handleCancelClick(event) {
        const button = event.target.closest("[data-cancel-ticket-id]");

        if (!button) {
            return;
        }

        const ticketId = button.dataset.cancelTicketId;
        const confirmed = confirm("Vuoi cancellare questa prenotazione?");

        if (!confirmed) {
            return;
        }

        pageStatus.hidden = false;
        pageStatus.textContent = "Cancellazione prenotazione...";
        pageStatus.className = "status";

        fetch(`/tickets/${ticketId}`, {
            method: "DELETE",
            headers: {
                Authorization: authorization
            }
        })
            .then(response => {
                if (!response.ok) {
                    throw new Error("Errore cancellazione");
                }

                pageStatus.textContent = "Prenotazione cancellata.";
                pageStatus.className = "status success";
                loadBookings();
            })
            .catch(() => {
                pageStatus.textContent = "Non riesco a cancellare la prenotazione.";
                pageStatus.className = "status error";
            });
    }

    function buildBookingCard(booking) {
        const startsAt = booking.eventStartsAt ? new Date(booking.eventStartsAt).toLocaleString("it-IT") : "Data da definire";
        const concluded = isConcluded(booking);
        const canReview = concluded && booking.status === "ACTIVE";
        let feedbackLink = "";
        let cancelButton = "";

        if (canReview) {
            feedbackLink = `<a class="button" href="/feedback.html?eventId=${booking.eventId}">Lascia feedback</a>`;
        }

        if (booking.status === "ACTIVE" && !concluded) {
            cancelButton = `<button class="button danger" type="button" data-cancel-ticket-id="${booking.id}">Cancella</button>`;
        }

        return `
            <article class="event-card">
                <p class="card-date">${startsAt}</p>
                <h3>${booking.eventTitle}</h3>
                <div class="meta">
                    <span>Ticket ${booking.type}</span>
                    <span>${booking.price} euro</span>
                    <span>${booking.status}</span>
                </div>
                <div class="nav-actions card-action">
                    <a class="button detail-button" href="/event-detail.html?id=${booking.eventId}">Dettaglio</a>
                    ${feedbackLink}
                    ${cancelButton}
                </div>
            </article>
        `;
    }

    function isConcluded(booking) {
        return booking.eventEndsAt && new Date(booking.eventEndsAt) < new Date();
    }
});
