document.addEventListener("DOMContentLoaded", () => {
    const authAction = document.querySelector("[data-auth-action]");
    const pageStatus = document.querySelector("[data-page-status]");
    const organizerContent = document.querySelector("[data-organizer-content]");
    const eventGrid = document.querySelector("[data-organizer-events]");
    const createForm = document.querySelector("[data-create-form]");
    const createStatus = document.querySelector("[data-create-status]");
    const authorization = sessionStorage.getItem(AUTH_HEADER_KEY);
    const email = sessionStorage.getItem(AUTH_EMAIL_KEY);
    const role = sessionStorage.getItem(AUTH_ROLE_KEY);
    let currentUser = null;
    let venues = [];
    let tags = [];
    let speakers = [];
    const selections = {
        "create-venue": null,
        "create-tags": [],
        "create-speakers": []
    };

    setupNavbar();
    setupSearchSelects();
    loadCurrentUser();

    createForm.addEventListener("submit", (event) => {
        event.preventDefault();
        createEvent();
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

    function loadCurrentUser() {
        if (!authorization) {
            pageStatus.innerHTML = `Per accedere all'area organizer devi effettuare il login. <a href="/login.html">Accedi</a>`;
            pageStatus.className = "status error";
            return;
        }

        fetch("/me/account", {
            headers: {
                Authorization: authorization
            }
        })
            .then(response => response.json())
            .then(user => {
                if (user.role !== "ORGANIZER" && user.role !== "ADMIN") {
                    pageStatus.textContent = "Questa pagina e riservata agli organizer.";
                    pageStatus.className = "status error";
                    return;
                }

                currentUser = user;
                pageStatus.hidden = true;
                organizerContent.hidden = false;
                loadSelectOptions();
                loadOrganizerEvents();
            })
            .catch(() => {
                pageStatus.textContent = "Non riesco a caricare l'utente autenticato.";
                pageStatus.className = "status error";
            });
    }

    function loadOrganizerEvents() {
        eventGrid.innerHTML = `<p class="status">Caricamento eventi...</p>`;

        fetch(`/events?organizerId=${currentUser.id}&size=20&sort=startsAt,asc`)
            .then(response => response.json())
            .then(page => {
                const events = page.content || [];

                if (events.length === 0) {
                    eventGrid.innerHTML = `<p class="status">Non hai ancora creato eventi.</p>`;
                    return;
                }

                eventGrid.innerHTML = "";

                for (const event of events) {
                    const startsAt = event.startsAt ? new Date(event.startsAt).toLocaleString("it-IT") : "Data da definire";
                    const seats = event.availableSeats ?? "-";

                    eventGrid.innerHTML += `
                        <article class="event-card">
                            <p class="card-date">${startsAt}</p>
                            <h3>${event.title}</h3>
                            <p>${event.description || "Nessuna descrizione disponibile."}</p>
                            <div class="meta">
                                <span>${event.venueName || "Venue da definire"}</span>
                                <span>${seats} posti</span>
                            </div>
                            <div class="nav-actions card-action">
                                <a class="button detail-button" href="/event-detail.html?id=${event.id}">Dettaglio</a>
                                <a class="button" href="/event-edit.html?id=${event.id}">Modifica</a>
                            </div>
                        </article>
                    `;
                }
            })
            .catch(() => {
                eventGrid.innerHTML = `<p class="status error">Non riesco a caricare i tuoi eventi.</p>`;
            });
    }

    function createEvent() {
        if (!getSelectedVenueId(createForm)) {
            createStatus.textContent = "Seleziona una venue.";
            createStatus.className = "status error";
            return;
        }

        if (!confirm("Vuoi creare questo evento?")) {
            return;
        }

        createStatus.textContent = "Creazione evento...";
        createStatus.className = "status";

        fetch("/events", {
            method: "POST",
            headers: {
                Authorization: authorization,
                "Content-Type": "application/json"
            },
            body: JSON.stringify(buildEventRequest(createForm))
        })
            .then(async response => {
                const body = await readJson(response);

                if (!response.ok) {
                    createStatus.textContent = body.message || "Creazione non riuscita.";
                    createStatus.className = "status error";
                    return;
                }

                createStatus.textContent = "Evento creato.";
                createStatus.className = "status success";
                createForm.reset();
                clearFormSelections("create");
                loadOrganizerEvents();
            })
            .catch(() => {
                createStatus.textContent = "Errore durante la creazione.";
                createStatus.className = "status error";
            });
    }

    function buildEventRequest(form) {
        const formData = new FormData(form);

        return {
            title: formData.get("title").trim(),
            description: formData.get("description").trim(),
            startsAt: formData.get("startsAt"),
            endsAt: formData.get("endsAt"),
            organizerId: currentUser.id,
            venueId: getSelectedVenueId(form),
            tagIds: getSelectedIds(form, "tags"),
            speakerIds: getSelectedIds(form, "speakers")
        };
    }

    function setupSearchSelects() {
        const selectContainers = document.querySelectorAll("[data-select]");

        for (const container of selectContainers) {
            const searchInput = container.querySelector("[data-select-search]");

            searchInput.addEventListener("focus", () => showOptions(container.dataset.select));
            searchInput.addEventListener("input", () => {
                showOptions(container.dataset.select);
                renderSelect(container.dataset.select);
            });
        }

        document.addEventListener("click", (event) => {
            const clickedInsideSelect = event.target.closest("[data-select]");

            if (clickedInsideSelect) {
                return;
            }

            for (const container of selectContainers) {
                hideOptions(container.dataset.select);
            }
        });
    }

    function loadSelectOptions() {
        const headers = { Authorization: authorization };

        Promise.all([
            fetch("/venues", { headers }).then(response => response.json()),
            fetch("/tags").then(response => response.json()),
            fetch("/speakers", { headers }).then(response => response.json())
        ])
            .then(results => {
                venues = results[0];
                tags = results[1];
                speakers = results[2];
                renderAllSelects();
            })
            .catch(() => {
                createStatus.textContent = "Non riesco a caricare venue, tag o speaker.";
                createStatus.className = "status error";
            });
    }

    function renderAllSelects() {
        for (const key of Object.keys(selections)) {
            renderSelect(key);
        }
    }

    function renderSelect(key) {
        const container = document.querySelector(`[data-select="${key}"]`);
        const searchInput = container.querySelector("[data-select-search]");
        const selectedContainer = container.querySelector("[data-select-selected]");
        const optionsContainer = container.querySelector("[data-select-options]");
        const kind = container.dataset.kind;
        const mode = container.dataset.mode;
        const options = getOptionsByKind(kind);
        const search = searchInput.value.trim().toLowerCase();
        const visibleOptions = options.filter(option => getOptionLabel(option, kind).toLowerCase().includes(search));

        renderSelectedItems(key, selectedContainer, kind, mode);

        if (visibleOptions.length === 0) {
            optionsContainer.innerHTML = `<p class="status">Nessun risultato.</p>`;
            return;
        }

        optionsContainer.innerHTML = "";

        for (const option of visibleOptions) {
            const selected = isOptionSelected(key, option.id, mode);

            optionsContainer.innerHTML += `
                <button class="tag-option ${selected ? "selected" : ""}" type="button" data-option-id="${option.id}">
                    ${getOptionLabel(option, kind)}
                </button>
            `;
        }

        const buttons = optionsContainer.querySelectorAll("[data-option-id]");
        for (const button of buttons) {
            button.addEventListener("click", () => toggleOption(key, Number(button.dataset.optionId)));
        }
    }

    function renderSelectedItems(key, selectedContainer, kind, mode) {
        const selected = selections[key];

        if ((mode === "single" && !selected) || (mode === "multiple" && selected.length === 0)) {
            selectedContainer.innerHTML = `<span class="status">Nessuna selezione.</span>`;
            return;
        }

        const selectedItems = mode === "single" ? [selected] : selected;
        selectedContainer.innerHTML = "";

        for (const item of selectedItems) {
            selectedContainer.innerHTML += `
                <button class="tag-chip" type="button" data-remove-option="${item.id}">
                    ${getOptionLabel(item, kind)} x
                </button>
            `;
        }

        const buttons = selectedContainer.querySelectorAll("[data-remove-option]");
        for (const button of buttons) {
            button.addEventListener("click", () => toggleOption(key, Number(button.dataset.removeOption)));
        }
    }

    function toggleOption(key, optionId) {
        const container = document.querySelector(`[data-select="${key}"]`);
        const mode = container.dataset.mode;
        const kind = container.dataset.kind;
        const option = getOptionsByKind(kind).find(item => item.id === optionId);

        if (mode === "single") {
            selections[key] = selections[key] && selections[key].id === optionId ? null : option;
        } else if (isOptionSelected(key, optionId, mode)) {
            selections[key] = selections[key].filter(item => item.id !== optionId);
        } else {
            selections[key].push(option);
        }

        renderSelect(key);
    }

    function isOptionSelected(key, optionId, mode) {
        if (mode === "single") {
            return selections[key] && selections[key].id === optionId;
        }

        return selections[key].some(item => item.id === optionId);
    }

    function showOptions(key) {
        const selectContainers = document.querySelectorAll("[data-select]");

        for (const container of selectContainers) {
            if (container.dataset.select !== key) {
                hideOptions(container.dataset.select);
            }
        }

        document.querySelector(`[data-select="${key}"] [data-select-options]`).hidden = false;
    }

    function hideOptions(key) {
        document.querySelector(`[data-select="${key}"] [data-select-options]`).hidden = true;
    }

    function getOptionsByKind(kind) {
        if (kind === "venue") {
            return venues;
        }

        if (kind === "tag") {
            return tags;
        }

        return speakers;
    }

    function getOptionLabel(option, kind) {
        if (kind === "venue") {
            return `${option.name} - ${option.city}`;
        }

        return option.name;
    }

    function getSelectedVenueId(form) {
        const venue = selections["create-venue"];
        return venue ? venue.id : null;
    }

    function getSelectedIds(form, name) {
        return selections[`create-${name}`].map(item => item.id);
    }

    function clearFormSelections(prefix) {
        selections[`${prefix}-venue`] = null;
        selections[`${prefix}-tags`] = [];
        selections[`${prefix}-speakers`] = [];
        renderSelect(`${prefix}-venue`);
        renderSelect(`${prefix}-tags`);
        renderSelect(`${prefix}-speakers`);
    }

    async function readJson(response) {
        const text = await response.text();

        if (!text) {
            return {};
        }

        return JSON.parse(text);
    }
});
