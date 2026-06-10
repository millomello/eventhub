document.addEventListener("DOMContentLoaded", () => {
    const authAction = document.querySelector("[data-auth-action]");
    const pageStatus = document.querySelector("[data-page-status]");
    const adminContent = document.querySelector("[data-admin-content]");
    const usersTable = document.querySelector("[data-users-table]");
    const usersStatus = document.querySelector("[data-users-status]");
    const venuesList = document.querySelector("[data-venues-list]");
    const venuesStatus = document.querySelector("[data-venues-status]");
    const createVenueForm = document.querySelector("[data-create-venue-form]");
    const editVenueForm = document.querySelector("[data-edit-venue-form]");
    const createVenueStatus = document.querySelector("[data-create-venue-status]");
    const editVenueStatus = document.querySelector("[data-edit-venue-status]");
    const tabButtons = document.querySelectorAll("[data-admin-tab]");
    const adminSections = document.querySelectorAll("[data-admin-section]");
    const tagsList = document.querySelector("[data-tags-list]");
    const tagsStatus = document.querySelector("[data-tags-status]");
    const createTagForm = document.querySelector("[data-create-tag-form]");
    const editTagForm = document.querySelector("[data-edit-tag-form]");
    const createTagStatus = document.querySelector("[data-create-tag-status]");
    const editTagStatus = document.querySelector("[data-edit-tag-status]");
    const speakersList = document.querySelector("[data-speakers-list]");
    const speakersStatus = document.querySelector("[data-speakers-status]");
    const createSpeakerForm = document.querySelector("[data-create-speaker-form]");
    const editSpeakerForm = document.querySelector("[data-edit-speaker-form]");
    const createSpeakerStatus = document.querySelector("[data-create-speaker-status]");
    const editSpeakerStatus = document.querySelector("[data-edit-speaker-status]");
    const authorization = sessionStorage.getItem(AUTH_HEADER_KEY);
    const email = sessionStorage.getItem(AUTH_EMAIL_KEY);
    const role = sessionStorage.getItem(AUTH_ROLE_KEY);

    setupNavbar();
    setupAdminTabs();
    loadCurrentUser();

    createVenueForm.addEventListener("submit", (event) => {
        event.preventDefault();
        createVenue();
    });

    editVenueForm.addEventListener("submit", (event) => {
        event.preventDefault();
        updateVenue();
    });

    createTagForm.addEventListener("submit", (event) => {
        event.preventDefault();
        createTag();
    });

    editTagForm.addEventListener("submit", (event) => {
        event.preventDefault();
        updateTag();
    });

    createSpeakerForm.addEventListener("submit", (event) => {
        event.preventDefault();
        createSpeaker();
    });

    editSpeakerForm.addEventListener("submit", (event) => {
        event.preventDefault();
        updateSpeaker();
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

    function setupAdminTabs() {
        for (const button of tabButtons) {
            button.addEventListener("click", () => showAdminSection(button.dataset.adminTab));
        }
    }

    function showAdminSection(sectionName) {
        for (const button of tabButtons) {
            button.classList.toggle("active", button.dataset.adminTab === sectionName);
        }

        for (const section of adminSections) {
            section.hidden = section.dataset.adminSection !== sectionName;
        }
    }

    function loadCurrentUser() {
        if (!authorization) {
            pageStatus.innerHTML = `Per accedere all'area admin devi effettuare il login. <a href="/login.html">Accedi</a>`;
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
                if (user.role !== "ADMIN") {
                    pageStatus.textContent = "Questa pagina e riservata agli admin.";
                    pageStatus.className = "status error";
                    return;
                }

                pageStatus.hidden = true;
                adminContent.hidden = false;
                loadUsers();
                loadVenues();
                loadTags();
                loadSpeakers();
            })
            .catch(() => {
                pageStatus.textContent = "Non riesco a caricare l'utente autenticato.";
                pageStatus.className = "status error";
            });
    }

    function loadUsers() {
        usersTable.innerHTML = `<tr><td colspan="6">Caricamento utenti...</td></tr>`;

        fetch("/users", {
            headers: {
                Authorization: authorization
            }
        })
            .then(response => response.json())
            .then(users => {
                usersTable.innerHTML = "";

                for (const user of users) {
                    const statusControl = user.role === "ADMIN"
                        ? ""
                        : `
                            <select data-status-user-id="${user.id}" data-current-banned="${user.banned}">
                                <option value="false" ${!user.banned ? "selected" : ""}>Attivo</option>
                                <option value="true" ${user.banned ? "selected" : ""}>Bannato</option>
                            </select>
                        `;

                    usersTable.innerHTML += `
                        <tr>
                            <td>${user.id}</td>
                            <td>${user.email}</td>
                            <td>${user.firstName || ""} ${user.lastName || ""}</td>
                            <td>
                                <select data-role-user-id="${user.id}">
                                    <option value="USER" ${user.role === "USER" ? "selected" : ""}>USER</option>
                                    <option value="ORGANIZER" ${user.role === "ORGANIZER" ? "selected" : ""}>ORGANIZER</option>
                                    <option value="ADMIN" ${user.role === "ADMIN" ? "selected" : ""}>ADMIN</option>
                                </select>
                            </td>
                            <td>
                                ${statusControl}
                            </td>
                            <td>
                                <div class="nav-actions">
                                    <button class="button" type="button" data-save-user="${user.id}">Salva</button>
                                </div>
                            </td>
                        </tr>
                    `;
                }

                addUserButtonListeners();
            })
            .catch(() => {
                usersTable.innerHTML = `<tr><td colspan="6">Non riesco a caricare gli utenti.</td></tr>`;
            });
    }

    function addUserButtonListeners() {
        const saveButtons = usersTable.querySelectorAll("[data-save-user]");
        for (const button of saveButtons) {
            button.addEventListener("click", () => saveUserChanges(button.dataset.saveUser));
        }
    }

    async function saveUserChanges(userId) {
        const roleSelect = usersTable.querySelector(`[data-role-user-id="${userId}"]`);
        const statusSelect = usersTable.querySelector(`[data-status-user-id="${userId}"]`);
        const selectedRole = roleSelect.value;
        const selectedBanned = statusSelect ? statusSelect.value === "true" : false;
        const currentBanned = statusSelect ? statusSelect.dataset.currentBanned === "true" : false;

        if (selectedRole === "ADMIN" && selectedBanned) {
            usersStatus.textContent = "Gli utenti admin non possono essere bannati.";
            usersStatus.className = "status error";
            return;
        }

        if (!confirm("Vuoi salvare ruolo e stato per questo utente?")) {
            return;
        }

        usersStatus.textContent = "Aggiornamento utente...";
        usersStatus.className = "status";

        try {
            const roleResponse = await fetch(`/admin/users/${userId}/role`, {
                method: "PUT",
                headers: {
                    Authorization: authorization,
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({ role: selectedRole })
            });
            const roleBody = await readJson(roleResponse);

            if (!roleResponse.ok) {
                usersStatus.textContent = roleBody.message || "Aggiornamento ruolo non riuscito.";
                usersStatus.className = "status error";
                return;
            }

            if (selectedBanned !== currentBanned) {
                const action = selectedBanned ? "ban" : "unban";
                const statusResponse = await fetch(`/admin/users/${userId}/${action}`, {
                    method: "PATCH",
                    headers: {
                        Authorization: authorization
                    }
                });
                const statusBody = await readJson(statusResponse);

                if (!statusResponse.ok) {
                    usersStatus.textContent = statusBody.message || "Aggiornamento stato non riuscito.";
                    usersStatus.className = "status error";
                    return;
                }
            }

            usersStatus.textContent = "Utente aggiornato.";
            usersStatus.className = "status success";
            loadUsers();
        } catch (error) {
            usersStatus.textContent = "Errore durante l'aggiornamento utente.";
            usersStatus.className = "status error";
        }
    }

    function loadVenues() {
        venuesList.innerHTML = `<p class="status">Caricamento venue...</p>`;

        fetch("/venues", {
            headers: {
                Authorization: authorization
            }
        })
            .then(response => response.json())
            .then(venues => {
                if (venues.length === 0) {
                    venuesList.innerHTML = `<p class="status">Non ci sono venue.</p>`;
                    return;
                }

                venuesList.innerHTML = "";

                for (const venue of venues) {
                    venuesList.innerHTML += `
                        <article class="event-card">
                            <h3>${venue.name}</h3>
                            <p>${venue.address}</p>
                            <div class="meta">
                                <span>ID ${venue.id}</span>
                                <span>${venue.city}</span>
                                <span>${venue.capacity} posti</span>
                            </div>
                            <div class="nav-actions card-action">
                                <button class="button" type="button" data-edit-venue="${venue.id}">Modifica</button>
                                <button class="button secondary" type="button" data-delete-venue="${venue.id}">Elimina</button>
                            </div>
                        </article>
                    `;
                }

                addVenueButtonListeners();
            })
            .catch(() => {
                venuesList.innerHTML = `<p class="status error">Non riesco a caricare le venue.</p>`;
            });
    }

    function addVenueButtonListeners() {
        const editButtons = venuesList.querySelectorAll("[data-edit-venue]");
        for (const button of editButtons) {
            button.addEventListener("click", () => loadVenueInEditForm(button.dataset.editVenue));
        }

        const deleteButtons = venuesList.querySelectorAll("[data-delete-venue]");
        for (const button of deleteButtons) {
            button.addEventListener("click", () => deleteVenue(button.dataset.deleteVenue));
        }
    }

    function createVenue() {
        if (!confirm("Vuoi creare questa venue?")) {
            return;
        }

        createVenueStatus.textContent = "Creazione venue...";
        createVenueStatus.className = "status";

        fetch("/venues", {
            method: "POST",
            headers: {
                Authorization: authorization,
                "Content-Type": "application/json"
            },
            body: JSON.stringify(buildVenueRequest(createVenueForm))
        })
            .then(async response => {
                const body = await readJson(response);

                if (!response.ok) {
                    createVenueStatus.textContent = body.message || "Creazione venue non riuscita.";
                    createVenueStatus.className = "status error";
                    return;
                }

                createVenueStatus.textContent = "Venue creata.";
                createVenueStatus.className = "status success";
                createVenueForm.reset();
                loadVenues();
            })
            .catch(() => {
                createVenueStatus.textContent = "Errore durante la creazione venue.";
                createVenueStatus.className = "status error";
            });
    }

    function updateVenue() {
        const formData = new FormData(editVenueForm);
        const venueId = formData.get("id");

        if (!confirm("Vuoi salvare le modifiche a questa venue?")) {
            return;
        }

        editVenueStatus.textContent = "Salvataggio venue...";
        editVenueStatus.className = "status";

        fetch(`/venues/${venueId}`, {
            method: "PUT",
            headers: {
                Authorization: authorization,
                "Content-Type": "application/json"
            },
            body: JSON.stringify(buildVenueRequest(editVenueForm))
        })
            .then(async response => {
                const body = await readJson(response);

                if (!response.ok) {
                    editVenueStatus.textContent = body.message || "Modifica venue non riuscita.";
                    editVenueStatus.className = "status error";
                    return;
                }

                editVenueStatus.textContent = "Venue aggiornata.";
                editVenueStatus.className = "status success";
                loadVenues();
            })
            .catch(() => {
                editVenueStatus.textContent = "Errore durante la modifica venue.";
                editVenueStatus.className = "status error";
            });
    }

    function deleteVenue(venueId) {
        if (!confirm("Vuoi eliminare questa venue?")) {
            return;
        }

        venuesStatus.textContent = "Eliminazione venue...";
        venuesStatus.className = "status";

        fetch(`/venues/${venueId}`, {
            method: "DELETE",
            headers: {
                Authorization: authorization
            }
        })
            .then(async response => {
                const body = await readJson(response);

                if (!response.ok) {
                    venuesStatus.textContent = body.message || "Eliminazione venue non riuscita.";
                    venuesStatus.className = "status error";
                    return;
                }

                venuesStatus.textContent = "Venue eliminata.";
                venuesStatus.className = "status success";
                loadVenues();
            })
            .catch(() => {
                venuesStatus.textContent = "Errore durante l'eliminazione venue.";
                venuesStatus.className = "status error";
            });
    }

    function loadVenueInEditForm(venueId) {
        fetch(`/venues/${venueId}`, {
            headers: {
                Authorization: authorization
            }
        })
            .then(response => response.json())
            .then(venue => {
                editVenueForm.elements.id.value = venue.id;
                editVenueForm.elements.name.value = venue.name;
                editVenueForm.elements.address.value = venue.address;
                editVenueForm.elements.city.value = venue.city;
                editVenueForm.elements.capacity.value = venue.capacity;
                editVenueStatus.textContent = `Stai modificando: ${venue.name}`;
                editVenueStatus.className = "status";
            })
            .catch(() => {
                editVenueStatus.textContent = "Non riesco a caricare la venue.";
                editVenueStatus.className = "status error";
            });
    }

    function loadTags() {
        tagsList.innerHTML = `<p class="status">Caricamento tag...</p>`;

        fetch("/tags")
            .then(response => response.json())
            .then(tags => {
                if (tags.length === 0) {
                    tagsList.innerHTML = `<p class="status">Non ci sono tag.</p>`;
                    return;
                }

                tagsList.innerHTML = "";

                for (const tag of tags) {
                    tagsList.innerHTML += `
                        <article class="event-card">
                            <h3>${tag.name}</h3>
                            <div class="meta">
                                <span>ID ${tag.id}</span>
                            </div>
                            <div class="nav-actions card-action">
                                <button class="button" type="button" data-edit-tag="${tag.id}">Modifica</button>
                                <button class="button secondary" type="button" data-delete-tag="${tag.id}">Elimina</button>
                            </div>
                        </article>
                    `;
                }

                addTagButtonListeners();
            })
            .catch(() => {
                tagsList.innerHTML = `<p class="status error">Non riesco a caricare i tag.</p>`;
            });
    }

    function addTagButtonListeners() {
        const editButtons = tagsList.querySelectorAll("[data-edit-tag]");
        for (const button of editButtons) {
            button.addEventListener("click", () => loadTagInEditForm(button.dataset.editTag));
        }

        const deleteButtons = tagsList.querySelectorAll("[data-delete-tag]");
        for (const button of deleteButtons) {
            button.addEventListener("click", () => deleteTag(button.dataset.deleteTag));
        }
    }

    function createTag() {
        if (!confirm("Vuoi creare questo tag?")) {
            return;
        }

        createTagStatus.textContent = "Creazione tag...";
        createTagStatus.className = "status";

        fetch("/tags", {
            method: "POST",
            headers: {
                Authorization: authorization,
                "Content-Type": "application/json"
            },
            body: JSON.stringify(buildTagRequest(createTagForm))
        })
            .then(async response => {
                const body = await readJson(response);

                if (!response.ok) {
                    createTagStatus.textContent = body.message || "Creazione tag non riuscita.";
                    createTagStatus.className = "status error";
                    return;
                }

                createTagStatus.textContent = "Tag creato.";
                createTagStatus.className = "status success";
                createTagForm.reset();
                loadTags();
            })
            .catch(() => {
                createTagStatus.textContent = "Errore durante la creazione tag.";
                createTagStatus.className = "status error";
            });
    }

    function updateTag() {
        const formData = new FormData(editTagForm);
        const tagId = formData.get("id");

        if (!confirm("Vuoi salvare le modifiche a questo tag?")) {
            return;
        }

        editTagStatus.textContent = "Salvataggio tag...";
        editTagStatus.className = "status";

        fetch(`/tags/${tagId}`, {
            method: "PUT",
            headers: {
                Authorization: authorization,
                "Content-Type": "application/json"
            },
            body: JSON.stringify(buildTagRequest(editTagForm))
        })
            .then(async response => {
                const body = await readJson(response);

                if (!response.ok) {
                    editTagStatus.textContent = body.message || "Modifica tag non riuscita.";
                    editTagStatus.className = "status error";
                    return;
                }

                editTagStatus.textContent = "Tag aggiornato.";
                editTagStatus.className = "status success";
                loadTags();
            })
            .catch(() => {
                editTagStatus.textContent = "Errore durante la modifica tag.";
                editTagStatus.className = "status error";
            });
    }

    function deleteTag(tagId) {
        if (!confirm("Vuoi eliminare questo tag?")) {
            return;
        }

        tagsStatus.textContent = "Eliminazione tag...";
        tagsStatus.className = "status";

        fetch(`/tags/${tagId}`, {
            method: "DELETE",
            headers: {
                Authorization: authorization
            }
        })
            .then(async response => {
                const body = await readJson(response);

                if (!response.ok) {
                    tagsStatus.textContent = body.message || "Eliminazione tag non riuscita.";
                    tagsStatus.className = "status error";
                    return;
                }

                tagsStatus.textContent = "Tag eliminato.";
                tagsStatus.className = "status success";
                loadTags();
            })
            .catch(() => {
                tagsStatus.textContent = "Errore durante l'eliminazione tag.";
                tagsStatus.className = "status error";
            });
    }

    function loadTagInEditForm(tagId) {
        fetch(`/tags/${tagId}`, {
            headers: {
                Authorization: authorization
            }
        })
            .then(response => response.json())
            .then(tag => {
                editTagForm.elements.id.value = tag.id;
                editTagForm.elements.name.value = tag.name;
                editTagStatus.textContent = `Stai modificando: ${tag.name}`;
                editTagStatus.className = "status";
            })
            .catch(() => {
                editTagStatus.textContent = "Non riesco a caricare il tag.";
                editTagStatus.className = "status error";
            });
    }

    function loadSpeakers() {
        speakersList.innerHTML = `<p class="status">Caricamento speaker...</p>`;

        fetch("/speakers", {
            headers: {
                Authorization: authorization
            }
        })
            .then(response => response.json())
            .then(speakers => {
                if (speakers.length === 0) {
                    speakersList.innerHTML = `<p class="status">Non ci sono speaker.</p>`;
                    return;
                }

                speakersList.innerHTML = "";

                for (const speaker of speakers) {
                    speakersList.innerHTML += `
                        <article class="event-card">
                            <h3>${speaker.name}</h3>
                            <p>${speaker.bio || "Nessuna bio disponibile."}</p>
                            <div class="meta">
                                <span>ID ${speaker.id}</span>
                            </div>
                            <div class="nav-actions card-action">
                                <button class="button" type="button" data-edit-speaker="${speaker.id}">Modifica</button>
                                <button class="button secondary" type="button" data-delete-speaker="${speaker.id}">Elimina</button>
                            </div>
                        </article>
                    `;
                }

                addSpeakerButtonListeners();
            })
            .catch(() => {
                speakersList.innerHTML = `<p class="status error">Non riesco a caricare gli speaker.</p>`;
            });
    }

    function addSpeakerButtonListeners() {
        const editButtons = speakersList.querySelectorAll("[data-edit-speaker]");
        for (const button of editButtons) {
            button.addEventListener("click", () => loadSpeakerInEditForm(button.dataset.editSpeaker));
        }

        const deleteButtons = speakersList.querySelectorAll("[data-delete-speaker]");
        for (const button of deleteButtons) {
            button.addEventListener("click", () => deleteSpeaker(button.dataset.deleteSpeaker));
        }
    }

    function createSpeaker() {
        if (!confirm("Vuoi creare questo speaker?")) {
            return;
        }

        createSpeakerStatus.textContent = "Creazione speaker...";
        createSpeakerStatus.className = "status";

        fetch("/speakers", {
            method: "POST",
            headers: {
                Authorization: authorization,
                "Content-Type": "application/json"
            },
            body: JSON.stringify(buildSpeakerRequest(createSpeakerForm))
        })
            .then(async response => {
                const body = await readJson(response);

                if (!response.ok) {
                    createSpeakerStatus.textContent = body.message || "Creazione speaker non riuscita.";
                    createSpeakerStatus.className = "status error";
                    return;
                }

                createSpeakerStatus.textContent = "Speaker creato.";
                createSpeakerStatus.className = "status success";
                createSpeakerForm.reset();
                loadSpeakers();
            })
            .catch(() => {
                createSpeakerStatus.textContent = "Errore durante la creazione speaker.";
                createSpeakerStatus.className = "status error";
            });
    }

    function updateSpeaker() {
        const formData = new FormData(editSpeakerForm);
        const speakerId = formData.get("id");

        if (!confirm("Vuoi salvare le modifiche a questo speaker?")) {
            return;
        }

        editSpeakerStatus.textContent = "Salvataggio speaker...";
        editSpeakerStatus.className = "status";

        fetch(`/speakers/${speakerId}`, {
            method: "PUT",
            headers: {
                Authorization: authorization,
                "Content-Type": "application/json"
            },
            body: JSON.stringify(buildSpeakerRequest(editSpeakerForm))
        })
            .then(async response => {
                const body = await readJson(response);

                if (!response.ok) {
                    editSpeakerStatus.textContent = body.message || "Modifica speaker non riuscita.";
                    editSpeakerStatus.className = "status error";
                    return;
                }

                editSpeakerStatus.textContent = "Speaker aggiornato.";
                editSpeakerStatus.className = "status success";
                loadSpeakers();
            })
            .catch(() => {
                editSpeakerStatus.textContent = "Errore durante la modifica speaker.";
                editSpeakerStatus.className = "status error";
            });
    }

    function deleteSpeaker(speakerId) {
        if (!confirm("Vuoi eliminare questo speaker?")) {
            return;
        }

        speakersStatus.textContent = "Eliminazione speaker...";
        speakersStatus.className = "status";

        fetch(`/speakers/${speakerId}`, {
            method: "DELETE",
            headers: {
                Authorization: authorization
            }
        })
            .then(async response => {
                const body = await readJson(response);

                if (!response.ok) {
                    speakersStatus.textContent = body.message || "Eliminazione speaker non riuscita.";
                    speakersStatus.className = "status error";
                    return;
                }

                speakersStatus.textContent = "Speaker eliminato.";
                speakersStatus.className = "status success";
                loadSpeakers();
            })
            .catch(() => {
                speakersStatus.textContent = "Errore durante l'eliminazione speaker.";
                speakersStatus.className = "status error";
            });
    }

    function loadSpeakerInEditForm(speakerId) {
        fetch(`/speakers/${speakerId}`, {
            headers: {
                Authorization: authorization
            }
        })
            .then(response => response.json())
            .then(speaker => {
                editSpeakerForm.elements.id.value = speaker.id;
                editSpeakerForm.elements.name.value = speaker.name;
                editSpeakerForm.elements.photoUrl.value = speaker.photoUrl || "";
                editSpeakerForm.elements.bio.value = speaker.bio || "";
                editSpeakerStatus.textContent = `Stai modificando: ${speaker.name}`;
                editSpeakerStatus.className = "status";
            })
            .catch(() => {
                editSpeakerStatus.textContent = "Non riesco a caricare lo speaker.";
                editSpeakerStatus.className = "status error";
            });
    }

    function buildVenueRequest(form) {
        const formData = new FormData(form);

        return {
            name: formData.get("name").trim(),
            address: formData.get("address").trim(),
            city: formData.get("city").trim(),
            capacity: Number(formData.get("capacity"))
        };
    }

    function buildTagRequest(form) {
        const formData = new FormData(form);

        return {
            name: formData.get("name").trim()
        };
    }

    function buildSpeakerRequest(form) {
        const formData = new FormData(form);

        return {
            name: formData.get("name").trim(),
            bio: formData.get("bio").trim(),
            photoUrl: formData.get("photoUrl").trim()
        };
    }

    async function readJson(response) {
        const text = await response.text();

        if (!text) {
            return {};
        }

        return JSON.parse(text);
    }
});
