const AUTH_HEADER_KEY = "eventhub.authorization";
const AUTH_EMAIL_KEY = "eventhub.email";
const AUTH_ROLE_KEY = "eventhub.role";

function logout() {
    sessionStorage.removeItem(AUTH_HEADER_KEY);
    sessionStorage.removeItem(AUTH_EMAIL_KEY);
    sessionStorage.removeItem(AUTH_ROLE_KEY);
    window.location.href = "/index.html";
}
