# EventHub Academy 2026

EventHub e' una piattaforma Spring Boot per pubblicare eventi, prenotare biglietti standard/VIP e raccogliere feedback post-evento.

## Stack

- Java 17+
- Spring Boot 3.x
- Spring Data JPA / Hibernate
- Spring Security con HTTP Basic e password BCrypt
- PostgreSQL in Docker
- springdoc-openapi / Swagger UI
- Frontend statico HTML, CSS e JavaScript vanilla

## Avvio locale

Prerequisiti:

- Docker
- Java 17 o superiore

Comandi:

```bash
docker compose up -d
./mvnw spring-boot:run
```

URL utili:

- Frontend: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- Adminer: http://localhost:8081

Database:

- Host: `localhost`
- Porta: `5433`
- Database: `eventhub`
- User: `eventhub`
- Password: `eventhub`

## Credenziali demo

Tutti gli account seed usano password `password`.

- Admin: `admin@eventhub.local`
- Organizer: `organizer@eventhub.local`
- User: `user@eventhub.local`

## Funzionalita' implementate

- Registrazione e login HTTP Basic.
- Ruoli `USER`, `ORGANIZER`, `ADMIN`.
- Profilo utente modificabile.
- Cataloghi venue, tag e speaker.
- CRUD eventi per organizer/admin.
- Lista eventi pubblica con filtri data, tag, venue e organizer.
- Prenotazione ticket standard/VIP.
- Cancellazione prenotazione prima dell'inizio evento.
- Feedback solo dopo evento concluso e con ticket valido.
- Ban utente con cancellazione automatica dei ticket futuri.
- Gestione errori centralizzata con JSON uniforme.
- Frontend statico minimo per demo end-to-end.

## Test

```bash
./mvnw test
```

Sono presenti test sul caricamento del contesto e test unitari iniziali per `EventService` e `TicketService`.

## Roadmap prossimi step

- Completare CRUD update per tag e speaker.
- Espandere la collection Postman.
- Migliorare la pagina organizer con modifica evento e partecipanti.
- Aggiungere piu' test sulle regole di business.
- Preparare script demo finale.
