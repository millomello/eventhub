document.addEventListener("DOMContentLoaded", () => {
    const eventGrid = document.querySelector("[data-events]");
    const form = document.querySelector("[data-filter-form]");
    const filterBody = document.querySelector("[data-filter-body]");
    const toggleFiltersButton = document.querySelector("[data-toggle-filters]");
    const resetButton = document.querySelector("[data-reset]");
    const tagSearch = document.querySelector("#tagSearch");
    const tagOptions = document.querySelector("[data-tag-options]");
    const selectedTagsContainer = document.querySelector("[data-selected-tags]");
    const authAction = document.querySelector("[data-auth-action]");
    const email = sessionStorage.getItem(AUTH_EMAIL_KEY);
    const role = sessionStorage.getItem(AUTH_ROLE_KEY);
    let allTags = [];
    let selectedTags = [];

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

    renderSelectedTags();
    loadTags();
    loadEvents();

    form.addEventListener("submit", (event) => {
        event.preventDefault();
        loadEvents();
    });

    toggleFiltersButton.addEventListener("click", () => {
        const isOpen = !filterBody.hidden;

        filterBody.hidden = isOpen;
        toggleFiltersButton.setAttribute("aria-expanded", String(!isOpen));
        toggleFiltersButton.textContent = isOpen ? "Apri filtri" : "Chiudi filtri";
    });

    resetButton.addEventListener("click", () => {
        form.reset();
        selectedTags = [];
        renderSelectedTags();
        renderTagOptions();
        loadEvents();
    });

    tagSearch.addEventListener("input", () => {
        showTagOptions();
        renderTagOptions();
    });

    tagSearch.addEventListener("focus", () => {
        showTagOptions();
    });

    document.addEventListener("click", (event) => {
        const clickedInsideTagFilter = event.target.closest(".tag-filter");

        if (!clickedInsideTagFilter) {
            hideTagOptions();
        }
    });

    function showTagOptions() {
        tagOptions.hidden = false;
    }

    function hideTagOptions() {
        tagOptions.hidden = true;
    }

    function loadTags() {
        fetch("/tags")
            .then(response => response.json())
            .then(tags => {
                allTags = tags;
                renderTagOptions();
            })
            .catch(() => {
                tagOptions.innerHTML = `<p class="status error">Non riesco a caricare i tag.</p>`;
            });
    }

    function renderTagOptions() {
        const search = tagSearch.value.trim().toLowerCase();
        const visibleTags = allTags.filter(tag => tag.name.toLowerCase().includes(search));

        if (visibleTags.length === 0) {
            tagOptions.innerHTML = `<p class="status">Nessun tag trovato.</p>`;
            return;
        }

        tagOptions.innerHTML = "";

        for (const tag of visibleTags) {
            const selected = selectedTags.some(selectedTag => selectedTag.id === tag.id);

            tagOptions.innerHTML += `
                <button class="tag-option ${selected ? "selected" : ""}" type="button" data-tag-id="${tag.id}">
                    ${tag.name}
                </button>
            `;
        }

        const buttons = tagOptions.querySelectorAll("[data-tag-id]");
        for (const button of buttons) {
            button.addEventListener("click", () => toggleTag(Number(button.dataset.tagId)));
        }
    }

    function toggleTag(tagId) {
        const alreadySelected = selectedTags.some(tag => tag.id === tagId);

        if (alreadySelected) {
            selectedTags = selectedTags.filter(tag => tag.id !== tagId);
        } else {
            const tag = allTags.find(tag => tag.id === tagId);
            selectedTags.push(tag);
        }

        renderSelectedTags();
        renderTagOptions();
    }

    function renderSelectedTags() {
        if (selectedTags.length === 0) {
            selectedTagsContainer.innerHTML = `<span class="status">Nessun tag selezionato.</span>`;
            return;
        }

        selectedTagsContainer.innerHTML = "";

        for (const tag of selectedTags) {
            selectedTagsContainer.innerHTML += `
                <button class="tag-chip" type="button" data-remove-tag="${tag.id}">
                    ${tag.name} x
                </button>
            `;
        }

        const buttons = selectedTagsContainer.querySelectorAll("[data-remove-tag]");
        for (const button of buttons) {
            button.addEventListener("click", () => toggleTag(Number(button.dataset.removeTag)));
        }
    }

    function loadEvents() {
        const formData = new FormData(form);
        let url = "/events?page=0&size=50&sort=startsAt,asc";
        const date = formData.get("date");
        const showPast = formData.get("showPast") === "on";
        const tagIds = selectedTags.map(tag => tag.id).join(",");

        if (date) {
            url += `&date=${date}`;
        }

        if (tagIds) {
            url += `&tagIds=${encodeURIComponent(tagIds)}`;
        }

        eventGrid.innerHTML = `<p class="status">Caricamento eventi...</p>`;

        fetch(url)
            .then(response => response.json())
            .then(page => {
                const now = new Date();
                let events = page.content || [];

                if (!showPast) {
                    events = events.filter(event => !event.endsAt || new Date(event.endsAt) >= now);
                }

                if (events.length === 0) {
                    eventGrid.innerHTML = `<p class="status">Nessun evento trovato.</p>`;
                    return;
                }

                eventGrid.innerHTML = "";

                for (const event of events) {
                    const dateLabel = event.startsAt ? new Date(event.startsAt).toLocaleString("it-IT") : "Data da definire";
                    const seats = event.availableSeats ?? "-";

                    eventGrid.innerHTML += `
                        <article class="event-card">
                            <p class="card-date">${dateLabel}</p>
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
    }
});
