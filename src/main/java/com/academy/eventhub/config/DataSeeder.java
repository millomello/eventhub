package com.academy.eventhub.config;

import com.academy.eventhub.model.Event;
import com.academy.eventhub.model.Feedback;
import com.academy.eventhub.model.Profile;
import com.academy.eventhub.model.Role;
import com.academy.eventhub.model.RoleName;
import com.academy.eventhub.model.Speaker;
import com.academy.eventhub.model.Tag;
import com.academy.eventhub.model.Ticket;
import com.academy.eventhub.model.TicketStatus;
import com.academy.eventhub.model.TicketType;
import com.academy.eventhub.model.User;
import com.academy.eventhub.model.Venue;
import com.academy.eventhub.repository.EventRepository;
import com.academy.eventhub.repository.FeedbackRepository;
import com.academy.eventhub.repository.ProfileRepository;
import com.academy.eventhub.repository.RoleRepository;
import com.academy.eventhub.repository.SpeakerRepository;
import com.academy.eventhub.repository.TagRepository;
import com.academy.eventhub.repository.TicketRepository;
import com.academy.eventhub.repository.UserRepository;
import com.academy.eventhub.repository.VenueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;

@Configuration
@RequiredArgsConstructor
public class DataSeeder {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final VenueRepository venueRepository;
    private final TagRepository tagRepository;
    private final SpeakerRepository speakerRepository;
    private final EventRepository eventRepository;
    private final TicketRepository ticketRepository;
    private final FeedbackRepository feedbackRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner seedData() {
        return args -> {
            seedRoles();

            Role adminRole = findRole(RoleName.ADMIN);
            Role organizerRole = findRole(RoleName.ORGANIZER);
            Role userRole = findRole(RoleName.USER);

            User admin = findOrCreateUser("admin@eventhub.local", adminRole);
            User organizer = findOrCreateUser("organizer@eventhub.local", organizerRole);
            User secondOrganizer = findOrCreateUser("organizer2@eventhub.local", organizerRole);
            User demoUser = findOrCreateUser("user@eventhub.local", userRole);
            User mario = findOrCreateUser("mario.rossi@eventhub.local", userRole);
            User giulia = findOrCreateUser("giulia.bianchi@eventhub.local", userRole);
            User luca = findOrCreateUser("luca.verdi@eventhub.local", userRole);

            findOrCreateProfile(admin, "Ada", "Admin", "Gestisce EventHub e controlla i dati demo.", "Milano");
            findOrCreateProfile(organizer, "Olivia", "Organizer", "Organizzatrice di eventi tech e workshop.", "Milano");
            findOrCreateProfile(secondOrganizer, "Marco", "Planner", "Cura conferenze, meetup e format live.", "Torino");
            findOrCreateProfile(demoUser, "Demo", "User", "Account utente demo per provare prenotazioni e feedback.", "Roma");
            findOrCreateProfile(mario, "Mario", "Rossi", "Appassionato di sviluppo backend.", "Roma");
            findOrCreateProfile(giulia, "Giulia", "Bianchi", "Frontend developer in formazione.", "Bologna");
            findOrCreateProfile(luca, "Luca", "Verdi", "Ama eventi tech, musica e networking.", "Napoli");

            Venue teatroAurora = findOrCreateVenue("Teatro Aurora", "Via Roma 18", "Milano", 180);
            Venue spazioLambda = findOrCreateVenue("Spazio Lambda", "Corso Galileo 42", "Torino", 90);
            Venue arenaNavigli = findOrCreateVenue("Arena Navigli", "Alzaia Naviglio 12", "Milano", 320);
            findOrCreateVenue("Officina Garibaldi", "Via Manzoni 7", "Firenze", 120);
            findOrCreateVenue("Hub Centrale", "Via Indipendenza 44", "Bologna", 150);
            findOrCreateVenue("Sala Expo Porta Nuova", "Piazza Gae Aulenti 3", "Milano", 240);
            findOrCreateVenue("Chiostro Digitale", "Via Ostiense 92", "Roma", 110);
            findOrCreateVenue("Loft Vesuvio", "Via Toledo 61", "Napoli", 80);
            findOrCreateVenue("Campus Darsena", "Calata Andalò 5", "Genova", 200);

            Tag java = findOrCreateTag("Java");
            Tag spring = findOrCreateTag("Spring");
            Tag frontend = findOrCreateTag("Frontend");
            Tag design = findOrCreateTag("Design");
            Tag career = findOrCreateTag("Career");
            Tag music = findOrCreateTag("Music");
            findOrCreateTag("Backend");
            findOrCreateTag("Cloud");
            findOrCreateTag("DevOps");
            findOrCreateTag("Security");
            findOrCreateTag("UX");
            findOrCreateTag("Data");
            findOrCreateTag("AI");
            findOrCreateTag("Startup");
            findOrCreateTag("Networking");
            findOrCreateTag("Workshop");

            Speaker elena = findOrCreateSpeaker("Elena Fontana", "Software architect specializzata in Java e cloud.");
            Speaker paolo = findOrCreateSpeaker("Paolo Ricci", "Senior backend developer e mentor.");
            Speaker sara = findOrCreateSpeaker("Sara Neri", "UX designer e frontend engineer.");
            Speaker nina = findOrCreateSpeaker("Nina Costa", "Product manager e speaker su carriere digitali.");
            findOrCreateSpeaker("Martina Greco", "Cloud engineer specializzata in deploy e infrastrutture.");
            findOrCreateSpeaker("Andrea Villa", "Consulente in cybersecurity e sicurezza applicativa.");
            findOrCreateSpeaker("Chiara Leone", "Data analyst e formatrice su AI e data visualization.");
            findOrCreateSpeaker("Davide Conti", "Founder e product strategist per startup digitali.");
            findOrCreateSpeaker("Federico Moretti", "Tech recruiter e coach per colloqui tecnici.");
            findOrCreateSpeaker("Laura Romano", "UX researcher esperta di accessibilita e test utente.");
            findOrCreateSpeaker("Roberto Galli", "Software tester specializzato in qualita e automazione.");
            findOrCreateSpeaker("Alice Riva", "Backend engineer con focus su architetture API.");

            Event springBootLab = findOrCreateEvent(
                    "Spring Boot Lab",
                    "Workshop pratico su API REST, sicurezza e persistenza con Spring Boot.",
                    LocalDateTime.now().plusDays(8).withHour(18).withMinute(30).withSecond(0).withNano(0),
                    LocalDateTime.now().plusDays(8).withHour(21).withMinute(0).withSecond(0).withNano(0),
                    organizer,
                    teatroAurora,
                    List.of(java, spring),
                    List.of(elena, paolo)
            );

            Event frontendNight = findOrCreateEvent(
                    "Frontend Night",
                    "Serata dedicata a interfacce web, accessibilita e design dei form.",
                    LocalDateTime.now().plusDays(15).withHour(19).withMinute(0).withSecond(0).withNano(0),
                    LocalDateTime.now().plusDays(15).withHour(22).withMinute(0).withSecond(0).withNano(0),
                    secondOrganizer,
                    spazioLambda,
                    List.of(frontend, design),
                    List.of(sara)
            );

            Event careerMeetup = findOrCreateEvent(
                    "Academy Career Meetup",
                    "Incontro con mentor e aziende per prepararsi ai colloqui tecnici.",
                    LocalDateTime.now().plusDays(28).withHour(17).withMinute(0).withSecond(0).withNano(0),
                    LocalDateTime.now().plusDays(28).withHour(20).withMinute(0).withSecond(0).withNano(0),
                    organizer,
                    arenaNavigli,
                    List.of(career, java),
                    List.of(nina, paolo)
            );

            Event pastConference = findOrCreateEvent(
                    "EventHub Launch Talk",
                    "Evento concluso usato per provare feedback e rating.",
                    LocalDateTime.now().minusDays(12).withHour(18).withMinute(0).withSecond(0).withNano(0),
                    LocalDateTime.now().minusDays(12).withHour(20).withMinute(0).withSecond(0).withNano(0),
                    secondOrganizer,
                    teatroAurora,
                    List.of(spring, career, music),
                    List.of(elena, nina)
            );

            Event javaRetrospective = findOrCreateEvent(
                    "Java Retrospective",
                    "Incontro concluso su buone pratiche Java, refactoring e test automatizzati.",
                    LocalDateTime.now().minusDays(30).withHour(17).withMinute(30).withSecond(0).withNano(0),
                    LocalDateTime.now().minusDays(30).withHour(20).withMinute(0).withSecond(0).withNano(0),
                    organizer,
                    spazioLambda,
                    List.of(java, spring),
                    List.of(paolo)
            );

            Event designSystemsRecap = findOrCreateEvent(
                    "Design Systems Recap",
                    "Workshop concluso su componenti UI, coerenza visuale e collaborazione frontend-design.",
                    LocalDateTime.now().minusDays(45).withHour(18).withMinute(0).withSecond(0).withNano(0),
                    LocalDateTime.now().minusDays(45).withHour(21).withMinute(0).withSecond(0).withNano(0),
                    secondOrganizer,
                    arenaNavigli,
                    List.of(frontend, design),
                    List.of(sara, nina)
            );

            Event apiSecurityDeepDive = findOrCreateEvent(
                    "API Security Deep Dive",
                    "Sessione pratica su autenticazione, autorizzazioni e protezione delle API REST.",
                    LocalDateTime.now().plusDays(4).withHour(18).withMinute(0).withSecond(0).withNano(0),
                    LocalDateTime.now().plusDays(4).withHour(20).withMinute(30).withSecond(0).withNano(0),
                    organizer,
                    teatroAurora,
                    List.of(java, spring),
                    List.of(elena)
            );

            Event uiPortfolioReview = findOrCreateEvent(
                    "UI Portfolio Review",
                    "Revisione guidata di portfolio frontend con focus su layout, accessibilita e storytelling.",
                    LocalDateTime.now().plusDays(6).withHour(17).withMinute(30).withSecond(0).withNano(0),
                    LocalDateTime.now().plusDays(6).withHour(20).withMinute(0).withSecond(0).withNano(0),
                    secondOrganizer,
                    spazioLambda,
                    List.of(frontend, design, career),
                    List.of(sara, nina)
            );

            Event cloudDeployClinic = findOrCreateEvent(
                    "Cloud Deploy Clinic",
                    "Laboratorio su deploy, variabili d'ambiente e configurazione di applicazioni Spring.",
                    LocalDateTime.now().plusDays(10).withHour(18).withMinute(30).withSecond(0).withNano(0),
                    LocalDateTime.now().plusDays(10).withHour(21).withMinute(0).withSecond(0).withNano(0),
                    organizer,
                    arenaNavigli,
                    List.of(java, spring),
                    List.of(paolo, elena)
            );

            Event frontendTestingLab = findOrCreateEvent(
                    "Frontend Testing Lab",
                    "Workshop dedicato a test dei componenti, form e flussi utente nel frontend.",
                    LocalDateTime.now().plusDays(18).withHour(16).withMinute(0).withSecond(0).withNano(0),
                    LocalDateTime.now().plusDays(18).withHour(19).withMinute(0).withSecond(0).withNano(0),
                    secondOrganizer,
                    spazioLambda,
                    List.of(frontend, design),
                    List.of(sara)
            );

            Event techCareerRoundtable = findOrCreateEvent(
                    "Tech Career Roundtable",
                    "Tavola rotonda su colloqui, crescita professionale e primi passi nel settore tech.",
                    LocalDateTime.now().plusDays(22).withHour(18).withMinute(0).withSecond(0).withNano(0),
                    LocalDateTime.now().plusDays(22).withHour(20).withMinute(0).withSecond(0).withNano(0),
                    organizer,
                    teatroAurora,
                    List.of(career),
                    List.of(nina, paolo)
            );

            Event liveCodingNight = findOrCreateEvent(
                    "Live Coding Night",
                    "Serata informale di coding live tra backend, frontend e piccole sfide pratiche.",
                    LocalDateTime.now().plusDays(35).withHour(20).withMinute(0).withSecond(0).withNano(0),
                    LocalDateTime.now().plusDays(35).withHour(22).withMinute(30).withSecond(0).withNano(0),
                    secondOrganizer,
                    arenaNavigli,
                    List.of(java, frontend, music),
                    List.of(elena, sara)
            );

            Event springDataMasterclass = findOrCreateEvent(
                    "Spring Data Masterclass",
                    "Approfondimento su repository, query personalizzate, paginazione e ordinamento.",
                    LocalDateTime.now().plusDays(42).withHour(17).withMinute(0).withSecond(0).withNano(0),
                    LocalDateTime.now().plusDays(42).withHour(20).withMinute(0).withSecond(0).withNano(0),
                    organizer,
                    spazioLambda,
                    List.of(java, spring),
                    List.of(paolo)
            );

            Event productDesignJam = findOrCreateEvent(
                    "Product Design Jam",
                    "Workshop collaborativo per progettare un flusso utente dall'idea al prototipo.",
                    LocalDateTime.now().plusDays(50).withHour(15).withMinute(30).withSecond(0).withNano(0),
                    LocalDateTime.now().plusDays(50).withHour(19).withMinute(0).withSecond(0).withNano(0),
                    secondOrganizer,
                    teatroAurora,
                    List.of(design, frontend),
                    List.of(sara, nina)
            );

            Event backendPatternsRecap = findOrCreateEvent(
                    "Backend Patterns Recap",
                    "Evento concluso su service layer, DTO, mapper e responsabilita dei controller.",
                    LocalDateTime.now().minusDays(18).withHour(18).withMinute(0).withSecond(0).withNano(0),
                    LocalDateTime.now().minusDays(18).withHour(20).withMinute(30).withSecond(0).withNano(0),
                    organizer,
                    arenaNavigli,
                    List.of(java, spring),
                    List.of(elena, paolo)
            );

            Event frontendAccessibilityRecap = findOrCreateEvent(
                    "Frontend Accessibility Recap",
                    "Evento concluso su accessibilita, form usabili e navigazione da tastiera.",
                    LocalDateTime.now().minusDays(24).withHour(17).withMinute(30).withSecond(0).withNano(0),
                    LocalDateTime.now().minusDays(24).withHour(19).withMinute(30).withSecond(0).withNano(0),
                    secondOrganizer,
                    spazioLambda,
                    List.of(frontend, design),
                    List.of(sara)
            );

            Ticket marioSpringTicket = findOrCreateTicket(mario, springBootLab, TicketType.STANDARD, TicketStatus.ACTIVE);
            findOrCreateTicket(giulia, springBootLab, TicketType.VIP, TicketStatus.ACTIVE);
            findOrCreateTicket(luca, frontendNight, TicketType.STANDARD, TicketStatus.ACTIVE);
            findOrCreateTicket(mario, careerMeetup, TicketType.STANDARD, TicketStatus.CANCELLED);
            Ticket marioPastTicket = findOrCreateTicket(mario, pastConference, TicketType.VIP, TicketStatus.ACTIVE);
            Ticket giuliaPastTicket = findOrCreateTicket(giulia, pastConference, TicketType.STANDARD, TicketStatus.ACTIVE);
            Ticket lucaJavaRetrospectiveTicket = findOrCreateTicket(luca, javaRetrospective, TicketType.STANDARD, TicketStatus.ACTIVE);
            Ticket marioDesignSystemsTicket = findOrCreateTicket(mario, designSystemsRecap, TicketType.STANDARD, TicketStatus.ACTIVE);
            Ticket giuliaDesignSystemsTicket = findOrCreateTicket(giulia, designSystemsRecap, TicketType.VIP, TicketStatus.ACTIVE);
            findOrCreateTicket(mario, apiSecurityDeepDive, TicketType.STANDARD, TicketStatus.ACTIVE);
            findOrCreateTicket(giulia, uiPortfolioReview, TicketType.STANDARD, TicketStatus.ACTIVE);
            findOrCreateTicket(luca, cloudDeployClinic, TicketType.VIP, TicketStatus.ACTIVE);
            findOrCreateTicket(mario, frontendTestingLab, TicketType.STANDARD, TicketStatus.ACTIVE);
            findOrCreateTicket(giulia, liveCodingNight, TicketType.VIP, TicketStatus.ACTIVE);
            Ticket lucaBackendPatternsTicket = findOrCreateTicket(luca, backendPatternsRecap, TicketType.STANDARD, TicketStatus.ACTIVE);
            Ticket marioAccessibilityTicket = findOrCreateTicket(mario, frontendAccessibilityRecap, TicketType.STANDARD, TicketStatus.ACTIVE);

            findOrCreateFeedback(marioPastTicket.getUser(), pastConference, 5, "Evento molto chiaro, ottimo ritmo e speaker preparati.");
            findOrCreateFeedback(giuliaPastTicket.getUser(), pastConference, 4, "Mi e piaciuta la parte pratica e avrei voluto ancora piu esempi.");
            findOrCreateFeedback(lucaJavaRetrospectiveTicket.getUser(), javaRetrospective, 4, "Molto utile la parte sui test e sulla pulizia del codice.");
            findOrCreateFeedback(marioDesignSystemsTicket.getUser(), designSystemsRecap, 5, "Ottima panoramica sui componenti riutilizzabili.");
            findOrCreateFeedback(giuliaDesignSystemsTicket.getUser(), designSystemsRecap, 4, "Evento interessante e molto pratico.");
            findOrCreateFeedback(lucaBackendPatternsTicket.getUser(), backendPatternsRecap, 5, "Spiegazione molto chiara della separazione tra service e controller.");
            findOrCreateFeedback(marioAccessibilityTicket.getUser(), frontendAccessibilityRecap, 4, "Utile per capire come migliorare i form lato utente.");

            findOrCreateTicket(luca, marioSpringTicket.getEvent(), TicketType.STANDARD, TicketStatus.CANCELLED);
        };
    }

    private void seedRoles() {
        for (RoleName roleName : RoleName.values()) {
            roleRepository.findByName(roleName).orElseGet(() -> {
                Role role = new Role();
                role.setName(roleName);
                return roleRepository.save(role);
            });
        }
    }

    private Role findRole(RoleName roleName) {
        return roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalStateException("Role " + roleName + " not found"));
    }

    private User findOrCreateUser(String email, Role role) {
        return userRepository.findByEmail(email).orElseGet(() -> {
            User user = new User();
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode("password"));
            user.setRole(role);
            user.setBanned(false);
            return userRepository.save(user);
        });
    }

    private void findOrCreateProfile(User user, String firstName, String lastName, String bio, String city) {
        Profile existingProfile = profileRepository.findByUserId(user.getId()).orElse(null);
        if (existingProfile != null) {
            if (usesExternalOrEmptyImage(existingProfile.getPhotoUrl())) {
                existingProfile.setPhotoUrl("/images/profile-placeholder.jpg");
                profileRepository.save(existingProfile);
            }
            return;
        }

        Profile profile = new Profile();
        profile.setFirstName(firstName);
        profile.setLastName(lastName);
        profile.setBio(bio);
        profile.setCity(city);
        profile.setPhotoUrl("/images/profile-placeholder.jpg");
        profile.setUser(user);

        profileRepository.save(profile);
    }

    private Venue findOrCreateVenue(String name, String address, String city, int capacity) {
        return venueRepository.findAll().stream()
                .filter(venue -> venue.getName().equals(name))
                .findFirst()
                .orElseGet(() -> {
                    Venue venue = new Venue();
                    venue.setName(name);
                    venue.setAddress(address);
                    venue.setCity(city);
                    venue.setCapacity(capacity);
                    return venueRepository.save(venue);
                });
    }

    private Tag findOrCreateTag(String name) {
        return tagRepository.findAll().stream()
                .filter(tag -> tag.getName().equals(name))
                .findFirst()
                .orElseGet(() -> {
                    Tag tag = new Tag();
                    tag.setName(name);
                    return tagRepository.save(tag);
                });
    }

    private Speaker findOrCreateSpeaker(String name, String bio) {
        return speakerRepository.findAll().stream()
                .filter(speaker -> speaker.getName().equals(name))
                .findFirst()
                .map(speaker -> {
                    if (usesExternalOrEmptyImage(speaker.getPhotoUrl())) {
                        speaker.setPhotoUrl("/images/speaker-placeholder.jpg");
                        return speakerRepository.save(speaker);
                    }

                    return speaker;
                })
                .orElseGet(() -> {
                    Speaker speaker = new Speaker();
                    speaker.setName(name);
                    speaker.setBio(bio);
                    speaker.setPhotoUrl("/images/speaker-placeholder.jpg");
                    return speakerRepository.save(speaker);
                });
    }

    private boolean usesExternalOrEmptyImage(String photoUrl) {
        return photoUrl == null || photoUrl.isBlank() || photoUrl.startsWith("http://") || photoUrl.startsWith("https://");
    }

    private Event findOrCreateEvent(
            String title,
            String description,
            LocalDateTime startsAt,
            LocalDateTime endsAt,
            User organizer,
            Venue venue,
            List<Tag> tags,
            List<Speaker> speakers
    ) {
        return eventRepository.findAll().stream()
                .filter(event -> event.getTitle().equals(title))
                .findFirst()
                .orElseGet(() -> {
                    Event event = new Event();
                    event.setTitle(title);
                    event.setDescription(description);
                    event.setStartsAt(startsAt);
                    event.setEndsAt(endsAt);
                    event.setOrganizer(organizer);
                    event.setVenue(venue);
                    event.getTags().addAll(tags);
                    event.getSpeakers().addAll(speakers);
                    return eventRepository.save(event);
                });
    }

    private Ticket findOrCreateTicket(User user, Event event, TicketType type, TicketStatus status) {
        return ticketRepository.findAll().stream()
                .filter(ticket -> ticket.getUser().getId().equals(user.getId()))
                .filter(ticket -> ticket.getEvent().getId().equals(event.getId()))
                .filter(ticket -> ticket.getStatus() == status)
                .findFirst()
                .orElseGet(() -> {
                    Ticket ticket = new Ticket();
                    ticket.setUser(user);
                    ticket.setEvent(event);
                    ticket.setType(type);
                    ticket.setPrice(type.getPrice());
                    ticket.setStatus(status);
                    return ticketRepository.save(ticket);
                });
    }

    private void findOrCreateFeedback(User user, Event event, int rating, String comment) {
        if (feedbackRepository.existsByUserIdAndEventId(user.getId(), event.getId())) {
            return;
        }

        Feedback feedback = new Feedback();
        feedback.setUser(user);
        feedback.setEvent(event);
        feedback.setRating(rating);
        feedback.setComment(comment);

        feedbackRepository.save(feedback);
    }
}
