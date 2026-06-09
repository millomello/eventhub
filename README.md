# EventHub Academy 2026

EventHub e' una piattaforma full stack per pubblicare eventi, prenotare biglietti standard/VIP e lasciare feedback sugli eventi conclusi.

## Stack

- Java 17+
- Spring Boot 4.x
- Spring Data JPA / Hibernate
- Spring Security con HTTP Basic e BCrypt
- PostgreSQL e Adminer con Docker
- MapStruct e Lombok
- Swagger/OpenAPI
- Frontend statico HTML, CSS e JavaScript

## Setup

Prerequisiti:

- Docker Desktop
- Java 17 o superiore

Avvio database e Adminer:

```bash
docker compose up -d
```

Avvio applicazione:

```bash
./mvnw spring-boot:run
```

URL principali:

- Frontend: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Adminer: `http://localhost:8081`

Database:

- Host: `localhost`
- Porta: `5433`
- Database: `eventhub`
- User: `eventhub`
- Password: `eventhub`

Adminer:

- Server: `postgres`
- Database: `eventhub`
- User: `eventhub`
- Password: `eventhub`

## Credenziali Demo

Tutti gli account demo usano password:

```text
password
```

Account disponibili:

- Admin: `admin@eventhub.local`
- Organizer: `organizer@eventhub.local`
- User: `user@eventhub.local`

## Comandi Utili

Avviare i container:

```bash
docker compose up -d
```

Fermare i container:

```bash
docker compose down
```

Avviare Spring Boot:

```bash
./mvnw spring-boot:run
```

Eseguire i test:

```bash
./mvnw test
```

Verificare il file Docker Compose:

```bash
docker compose config
```

## Funzionalita'

- Registrazione e login con HTTP Basic.
- Ruoli `USER`, `ORGANIZER`, `ADMIN`.
- Navbar dinamica in base al ruolo.
- Modifica del proprio profilo utente dall'area personale.
- Lista eventi pubblica con filtri per data, tag, venue e organizer.
- Dettaglio evento con venue, speaker, tag, posti disponibili e feedback.
- Prenotazione ticket `STANDARD` o `VIP`.
- Cancellazione prenotazioni solo per eventi non conclusi.
- Area personale con prenotazioni divise tra prossimi eventi ed eventi conclusi.
- Feedback solo per eventi conclusi e solo con ticket valido.
- Media voto per evento.
- CRUD utenti, profili, venue, speaker, eventi, ticket e feedback.
- Gestione admin per utenti, ruoli, ban e venue.
- Blocco ban per utenti admin.
- Seeder iniziale con dati demo.
- Gestione errori centralizzata con risposte JSON.
- Documentazione API tramite Swagger.
- Collection Postman in `docs/postman/`.

## Screenshot

Home:

![Home](docs/screenshots/home.png)

Lista eventi:

![Lista eventi](docs/screenshots/events.png)

Dettaglio evento:

![Dettaglio evento](docs/screenshots/event-detail.png)
