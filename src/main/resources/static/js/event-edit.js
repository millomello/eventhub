document.addEventListener("DOMContentLoaded", () => {
    const authAction = document.querySelector("[data-auth-action]");
    const pageStatus = document.querySelector("[data-page-status]");
    const editContent = document.querySelector("[data-edit-content]");
    const editForm = document.querySelector("[data-edit-form]");
    const editStatus = document.querySelector("[data-edit-status]");
    const eventTitle = document.querySelector("[data-event-title]");
    const authorization = sessionStorage.getItem(AUTH_HEADER_KEY);
    const email = sessionStorage.getItem(AUTH_EMAIL_KEY);
    const role = sessionStorage.getItem(AUTH_ROLE_KEY);
    const params = new URLSearchParams(window.location.search);
    const eventId = params.get("id");
    let currentUser = null;
    let currentEvent = null;
    let venues = [];
    let tags = [];
    let speakers = [];
    const selections = {
        "edit-venue": null,
        "edit-tags": [],
        "edit-speakers": []
    };

    setupNavbar();
    setupSearchSelects();
    loadCurrentUser();

    editForm.addEventListener("submit", (event) => {
        event.preventDefault();
        updateEvent();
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
            pageStatus.innerHTML = `Per modificare un evento devi effettuare il login. <a href="/login.html">Accedi</a>`;
            pageStatus.className = "status error";
            return;
        }

        if (!eventId) {
            pageStatus.textContent = "Evento non valido.";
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
                return loadSelectOptions().then(loadEvent);
            })
            .catch(() => {
                pageStatus.textContent = "Non riesco a caricare l'utente autenticato.";
                pageStatus.className = "status error";
            });
    }

    function loadEvent() {
        return fetch(`/events/${eventId}`)
            .then(response => response.json())
            .then(event => {
                if (currentUser.role !== "ADMIN" && event.organizerId !== currentUser.id) {
                    pageStatus.textContent = "Puoi modificare solo i tuoi eventi.";
                    pageStatus.className = "status error";
                    return;
                }

                currentEvent = event;
                eventTitle.textContent = event.title || "Evento";
                editForm.elements.title.value = event.title || "";
                editForm.elements.description.value = event.description || "";
                editForm.elements.startsAt.value = formatForInput(event.startsAt);
                editForm.elements.endsAt.value = formatForInput(event.endsAt);
                selections["edit-venue"] = venues.find(venue => venue.id === event.venueId) || null;
                selections["edit-tags"] = event.tags || [];
                selections["edit-speakers"] = event.speakers || [];
                renderAllSelects();
                pageStatus.hidden = true;
                editContent.hidden = false;
            })
            .catch(() => {
                pageStatus.textContent = "Non riesco a caricare l'evento da modificare.";
                pageStatus.className = "status error";
            });
    }

    function updateEvent() {
        if (!selections["edit-venue"]) {
            editStatus.textContent = "Seleziona una venue.";
            editStatus.className = "status error";
            return;
        }

        if (!confirm("Vuoi salvare le modifiche a questo evento?")) {
            return;
        }

        editStatus.textContent = "Salvataggio modifiche...";
        editStatus.className = "status";

        fetch(`/events/${eventId}`, {
            method: "PUT",
            headers: {
                Authorization: authorization,
                "Content-Type": "application/json"
            },
            body: JSON.stringify(buildEventRequest())
        })
            .then(async response => {
                const body = await readJson(response);

                if (!response.ok) {
                    editStatus.textContent = body.message || "Modifica non riuscita.";
                    editStatus.className = "status error";
                    return;
                }

                currentEvent = body;
                eventTitle.textContent = body.title;
                editStatus.textContent = "Evento aggiornato.";
                editStatus.className = "status success";
            })
            .catch(() => {
                editStatus.textContent = "Errore durante la modifica.";
                editStatus.className = "status error";
            });
    }

    function buildEventRequest() {
        const formData = new FormData(editForm);

        return {
            title: formData.get("title").trim(),
            description: formData.get("description").trim(),
            startsAt: formData.get("startsAt"),
            endsAt: formData.get("endsAt"),
            organizerId: currentEvent.organizerId,
            venueId: selections["edit-venue"].id,
            tagIds: selections["edit-tags"].map(item => item.id),
            speakerIds: selections["edit-speakers"].map(item => item.id)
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

        return Promise.all([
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
                pageStatus.textContent = "Non riesco a caricare venue, tag o speaker.";
                pageStatus.className = "status error";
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

    function formatForInput(value) {
        if (!value) {
            return "";
        }

        return value.substring(0, 16);
    }

    async function readJson(response) {
        const text = await response.text();

        if (!text) {
            return {};
        }

        return JSON.parse(text);
    }
});
