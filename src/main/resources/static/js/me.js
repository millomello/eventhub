document.addEventListener("DOMContentLoaded", () => {
    const authAction = document.querySelector("[data-auth-action]");
    const pageStatus = document.querySelector("[data-page-status]");
    const profileContent = document.querySelector("[data-profile-content]");
    const profileForm = document.querySelector("[data-profile-form]");
    const profileStatus = document.querySelector("[data-profile-status]");
    const authorization = sessionStorage.getItem(AUTH_HEADER_KEY);
    const email = sessionStorage.getItem(AUTH_EMAIL_KEY);
    const role = sessionStorage.getItem(AUTH_ROLE_KEY);

    setupNavbar();
    loadProfile();

    profileForm.addEventListener("submit", (event) => {
        event.preventDefault();
        updateProfile();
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

    function loadProfile() {
        if (!authorization) {
            pageStatus.innerHTML = `Per modificare il profilo devi effettuare il login. <a href="/login.html">Accedi</a>`;
            pageStatus.className = "status error";
            return;
        }

        fetch("/me", {
            headers: {
                Authorization: authorization
            }
        })
            .then(async response => {
                const profile = await readJson(response);

                if (response.status === 404) {
                    pageStatus.hidden = true;
                    profileContent.hidden = false;
                    return {};
                }

                if (!response.ok) {
                    throw new Error("Profile load failed");
                }

                return profile;
            })
            .then(profile => {
                profileForm.elements.firstName.value = profile.firstName || "";
                profileForm.elements.lastName.value = profile.lastName || "";
                profileForm.elements.city.value = profile.city || "";
                profileForm.elements.photoUrl.value = profile.photoUrl || "";
                profileForm.elements.bio.value = profile.bio || "";
                pageStatus.hidden = true;
                profileContent.hidden = false;
            })
            .catch(() => {
                pageStatus.textContent = "Non riesco a caricare il profilo.";
                pageStatus.className = "status error";
            });
    }

    function updateProfile() {
        profileStatus.textContent = "Salvataggio profilo...";
        profileStatus.className = "status";

        fetch("/me", {
            method: "PUT",
            headers: {
                Authorization: authorization,
                "Content-Type": "application/json"
            },
            body: JSON.stringify(buildProfileRequest())
        })
            .then(async response => {
                const body = await readJson(response);

                if (!response.ok) {
                    profileStatus.textContent = body.message || "Salvataggio non riuscito.";
                    profileStatus.className = "status error";
                    return;
                }

                profileStatus.textContent = "Profilo aggiornato.";
                profileStatus.className = "status success";
            })
            .catch(() => {
                profileStatus.textContent = "Errore durante il salvataggio.";
                profileStatus.className = "status error";
            });
    }

    function buildProfileRequest() {
        const formData = new FormData(profileForm);

        return {
            firstName: formData.get("firstName").trim(),
            lastName: formData.get("lastName").trim(),
            city: formData.get("city").trim(),
            photoUrl: formData.get("photoUrl").trim(),
            bio: formData.get("bio").trim()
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
