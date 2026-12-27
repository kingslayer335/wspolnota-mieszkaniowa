package org.example.commonwealth.config;

import lombok.RequiredArgsConstructor;
import org.example.commonwealth.entity.*;
import org.example.commonwealth.entity.enums.DocumentType;
import org.example.commonwealth.entity.enums.UserRole;
import org.example.commonwealth.entity.enums.issue.IssueCategory;
import org.example.commonwealth.entity.enums.issue.IssueReplyStatus;
import org.example.commonwealth.entity.enums.issue.IssueStatus;
import org.example.commonwealth.entity.enums.notification.NotificationStatus;
import org.example.commonwealth.entity.enums.notification.NotificationType;
import org.example.commonwealth.entity.enums.payment.PaymentStatus;
import org.example.commonwealth.entity.enums.payment.PaymentType;
import org.example.commonwealth.entity.interfaces.Attachable;
import org.example.commonwealth.repository.*;
import org.example.commonwealth.service.AttachmentService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.RestClientException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.*;

import static org.example.commonwealth.config.StockPhotos.*;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private static final String ESTATE = "Bursztynowe Tarasy";
    private static final String ACCOUNT_NUMBER = "12345678901234567890123456";

    // mieszkania osiedla, właściciel to pozycja na liście mieszkańców (null = lokal wolny)
    private static final List<ApartmentData> APARTMENTS = List.of(
            new ApartmentData(0, "Bursztynowa", "2", "1", 0, 48.5, 30, BURSZTYNOWA),
            new ApartmentData(1, "Bursztynowa", "2", "4", 1, 62.0, 28, BURSZTYNOWA),
            new ApartmentData(2, "Bursztynowa", "2", "9", 3, 71.3, 25, BURSZTYNOWA),
            new ApartmentData(3, "Bursztynowa", "4", "2", 0, 39.8, 22, BURSZTYNOWA),
            new ApartmentData(4, "Bursztynowa", "4", "7", 2, 55.2, 19, BURSZTYNOWA),
            new ApartmentData(5, "Tarasowa", "1", "3", 1, 64.7, 17, TARASOWA),
            new ApartmentData(6, "Tarasowa", "1", "8", 3, 88.0, 14, TARASOWA),
            new ApartmentData(7, "Tarasowa", "3", "5", 2, 43.6, 11, TARASOWA),
            new ApartmentData(8, "Tarasowa", "3", "11", 4, 96.4, 8, TARASOWA),
            new ApartmentData(9, "Widokowa", "5", "2", 0, 51.0, 5, WIDOKOWA),
            new ApartmentData(10, "Widokowa", "5", "6", 2, 58.9, 3, WIDOKOWA),
            new ApartmentData(null, "Widokowa", "5", "10", 4, 74.1, 0, WIDOKOWA)
    );

    private final UserRepository userRepository;
    private final ApartmentRepository apartmentRepository;
    private final DocumentRepository documentRepository;
    private final PaymentRepository paymentRepository;
    private final IssueRepository issueRepository;
    private final IssueReplyRepository issueReplyRepository;
    private final NotificationRepository notificationRepository;
    private final AttachmentService attachmentService;
    private final StockPhotos stockPhotos;
    private final PasswordEncoder passwordEncoder;
    private final TransactionTemplate transactionTemplate;

    @Value("${app.demo.enabled}")
    private boolean demoEnabled;

    @Value("${app.demo.admin-password}")
    private String adminPassword;

    @Value("${app.demo.resident-password}")
    private String residentPassword;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            User admin = createIfNotExist("admin@example.com", "Admin", "Example", adminPassword, Set.of(UserRole.ROLE_USER, UserRole.ROLE_ADMIN), "987-654-321");
            User user = createIfNotExist("user@example.com", "User", "Example", residentPassword, Set.of(UserRole.ROLE_USER), "123-456-789");

            if (!demoEnabled || userRepository.existsByEmail("anna.kowalczyk@example.com")) return;

            try {
                Set<String> photoIds = new HashSet<>();
                APARTMENTS.forEach(apartment -> photoIds.add(apartment.photo()));
                Map<String, byte[]> photos = stockPhotos.download(photoIds);

                // całość albo nic, żeby nie zostało pół osiedla
                transactionTemplate.executeWithoutResult(status -> createEstate(admin, user, photos));
                System.out.println("Dodano osiedle " + ESTATE);
            } catch (RestClientException e) {
                System.out.println("Nie udało się pobrać zdjęć, osiedle zostanie dodane przy następnym starcie: " + e.getMessage());
            }
        };
    }

    private void createEstate(User admin, User user, Map<String, byte[]> photos) {
        List<User> residents = createResidents();
        residents.add(user);

        List<Apartment> apartments = new ArrayList<>();
        for (ApartmentData data : APARTMENTS) {
            User owner = data.owner() != null ? residents.get(data.owner()) : null;
            apartments.add(createApartment(data, owner, photos));
        }

        List<Document> contracts = createDocuments(residents);
        List<Payment> rents = createPayments(residents, apartments);
        createIssues(admin, residents, apartments, contracts, rents, photos);

        notify(residents.get(1), NotificationType.USER_PASSWORD_CHANGE, residents.get(1).getId(), 12, true);
        notify(residents.get(2), NotificationType.USER_PROFILE_UPDATE, residents.get(2).getId(), 9, true);
        notify(residents.get(3), NotificationType.DOCUMENT_UPDATE, contracts.get(3).getId(), 6, false);
        notify(user, NotificationType.APARTMENT_UPDATE, apartments.get(10).getId(), 2, false);
    }

    private List<User> createResidents() {
        String[][] people = {
                {"Anna", "Kowalczyk"}, {"Marek", "Wiśniewski"}, {"Katarzyna", "Zielińska"}, {"Tomasz", "Lewandowski"},
                {"Magdalena", "Wójcik"}, {"Paweł", "Kamiński"}, {"Joanna", "Dąbrowska"}, {"Michał", "Szymański"},
                {"Ewa", "Jankowska"}, {"Krzysztof", "Mazur"}
        };
        String[] logins = {
                "anna.kowalczyk", "marek.wisniewski", "katarzyna.zielinska", "tomasz.lewandowski", "magdalena.wojcik",
                "pawel.kaminski", "joanna.dabrowska", "michal.szymanski", "ewa.jankowska", "krzysztof.mazur"
        };

        List<User> residents = new ArrayList<>();
        for (int i = 0; i < people.length; i++) {
            residents.add(createIfNotExist(logins[i] + "@example.com", people[i][0], people[i][1], residentPassword,
                    Set.of(UserRole.ROLE_USER), "500-100-" + (201 + i)));
        }
        return residents;
    }

    private Apartment createApartment(ApartmentData data, User owner, Map<String, byte[]> photos) {
        Apartment apartment = Apartment.builder()
                .country("Polska").city("Szczecin").postalCode("71-001")
                .street(data.street()).houseNumber(data.houseNumber()).apartmentNumber(data.apartmentNumber())
                .floor(data.floor()).m2(data.m2())
                .owner(owner).propertyOfOwnerSince(owner != null ? LocalDate.now().minusMonths(data.ownedMonths()) : null)
                .build();

        attachmentService.attachFile(apartment, "budynek.jpg", MediaType.IMAGE_JPEG_VALUE, photos.get(data.photo()));
        apartmentRepository.save(apartment);

        if (owner != null) {
            notify(owner, NotificationType.APARTMENT_OWNER_ASSIGNMENT, apartment.getId(), data.ownedMonths() * 30, true);
        }
        return apartment;
    }

    private List<Document> createDocuments(List<User> residents) {
        List<Document> contracts = new ArrayList<>();
        for (int i = 0; i < residents.size(); i++) {
            User owner = residents.get(i);
            contracts.add(createDocument(owner, "Umowa o zarządzanie lokalem", DocumentType.CONTRACT, "umowa-o-zarzadzanie.pdf", 200 - i, true));
            createDocument(owner, "Regulamin osiedla " + ESTATE, DocumentType.OTHER, "regulamin-osiedla.pdf", 90, true);

            switch (i % 3) {
                case 0 -> createDocument(owner, "Faktura za wymianę domofonu", DocumentType.INVOICE, "faktura-domofon.pdf", 20, false);
                case 1 -> createDocument(owner, "Rachunek za wodę", DocumentType.RECEIPT, "rachunek-woda.pdf", 14, false);
                default -> createDocument(owner, "Raport z przeglądu instalacji gazowej", DocumentType.REPORT, "raport-przeglad-gazowy.pdf", 6, false);
            }
        }
        return contracts;
    }

    private Document createDocument(User owner, String name, DocumentType type, String file, int daysAgo, boolean seen) {
        Document document = Document.builder().name(name).owner(owner).documentType(type).build();
        attachPdf(document, file);
        documentRepository.save(document);
        // @PrePersist wpisuje bieżącą datę, więc starszą trzeba ustawić po zapisie
        document.setDocumentDate(LocalDateTime.now().minusDays(daysAgo));

        notify(owner, NotificationType.DOCUMENT_CREATE, document.getId(), daysAgo, seen);
        return document;
    }

    private List<Payment> createPayments(List<User> residents, List<Apartment> apartments) {
        PaymentStatus[] currentRent = {PaymentStatus.PENDING, PaymentStatus.PAID, PaymentStatus.NOT_PAID};
        List<Payment> rents = new ArrayList<>();

        for (int i = 0; i < residents.size(); i++) {
            Apartment apartment = apartments.get(i);
            createRent(apartment, -2, PaymentStatus.PAID);
            createRent(apartment, -1, PaymentStatus.PAID);
            rents.add(createRent(apartment, 0, currentRent[i % 3]));
            createRent(apartment, 1, PaymentStatus.NOT_PAID);

            LocalDate today = LocalDate.now();
            switch (i % 5) {
                case 0 -> createPayment(apartment, "Woda, rozliczenie kwartalne", PaymentType.WATER, 186.40, today.plusDays(9), PaymentStatus.NOT_PAID);
                case 1 -> createPayment(apartment, "Prąd w garażu podziemnym", PaymentType.ELECTRICITY, 74.15, today.minusDays(4), PaymentStatus.PAID);
                case 2 -> createPayment(apartment, "Gaz, wyrównanie za sezon", PaymentType.GAS, 231.90, today.plusDays(12), PaymentStatus.PENDING);
                case 3 -> createPayment(apartment, "Internet osiedlowy", PaymentType.INTERNET, 49.00, today.minusDays(6), PaymentStatus.NOT_PAID);
                default -> createPayment(apartment, "Nadpłata za fundusz remontowy", PaymentType.OTHER, 120.00, today.minusDays(20), PaymentStatus.REFUNDED);
            }
        }
        return rents;
    }

    private Payment createRent(Apartment apartment, int monthOffset, PaymentStatus status) {
        LocalDate dueDate = LocalDate.now().plusMonths(monthOffset).withDayOfMonth(10);
        String month = dueDate.getMonth().getDisplayName(TextStyle.FULL_STANDALONE, Locale.forLanguageTag("pl"));
        double amount = Math.round(apartment.getM2() * 12.5 * 100.0) / 100.0;
        return createPayment(apartment, "Czynsz za " + month, PaymentType.RENT, amount, dueDate, status);
    }

    private Payment createPayment(Apartment apartment, String name, PaymentType type, double amount, LocalDate dueDate, PaymentStatus status) {
        Payment payment = paymentRepository.save(Payment.builder()
                .name(name).type(type).amount(amount).status(status)
                .apartment(apartment).payer(apartment.getOwner())
                .dueDate(dueDate.atTime(23, 59))
                .recipientName("Wspólnota Mieszkaniowa " + ESTATE)
                .accountNumber(ACCOUNT_NUMBER)
                .build());

        LocalDate created = dueDate.minusDays(20);
        if (created.isAfter(LocalDate.now())) created = LocalDate.now();
        payment.setCreatedDate(created.atTime(9, 0));

        int daysAgo = (int) (LocalDate.now().toEpochDay() - created.toEpochDay());
        notify(apartment.getOwner(), NotificationType.PAYMENT_CREATE, payment.getId(), daysAgo, status != PaymentStatus.NOT_PAID);
        if (status == PaymentStatus.PAID || status == PaymentStatus.REFUNDED) {
            notify(apartment.getOwner(), NotificationType.PAYMENT_STATUS_CHANGE, payment.getId(), Math.max(daysAgo - 5, 0), true);
        }
        if (status == PaymentStatus.PENDING) {
            notify(userRepository.findFirstByRolesContainingOrderByCreatedAtAsc(UserRole.ROLE_ADMIN), NotificationType.PAYMENT_REPORTED_ADMIN, payment.getId(), 1, false);
        }
        return payment;
    }

    private void createIssues(User admin, List<User> residents, List<Apartment> apartments, List<Document> contracts,
                              List<Payment> rents, Map<String, byte[]> photos) {
        Issue tap = createIssue(admin, residents.get(1), IssueCategory.APARTMENT, apartments.get(1).getId(), IssueStatus.IN_PROGRESS, 4,
                "Cieknąca bateria w łazience", "Od wczoraj kapie przy umywalce, podstawiam miskę. Proszę o hydraulika, najlepiej po 16:00.", null);
        createReply(tap, admin, "Dzień dobry, hydraulik będzie jutro między 16:00 a 18:00.", IssueReplyStatus.SEEN, 3);
        createReply(tap, residents.get(1), "Świetnie, będę w domu. Dziękuję!", IssueReplyStatus.SENT, 5);

        Issue gas = createIssue(admin, residents.get(2), IssueCategory.APARTMENT, apartments.get(2).getId(), IssueStatus.CLOSED, 16,
                "Przegląd instalacji gazowej", "Nie było mnie w dniu przeglądu. Czy można umówić drugi termin?", null);
        createReply(gas, admin, "Tak, serwisant może przyjść w piątek o 9:00.", IssueReplyStatus.SEEN, 4);
        createReply(gas, residents.get(2), "Pasuje mi.", IssueReplyStatus.SEEN, 6);
        IssueReply report = createReply(gas, admin, "Przegląd wykonany, instalacja jest szczelna. Raport w załączniku.", IssueReplyStatus.SENT, 100);
        attachPdf(report, "raport-przeglad-gazowy.pdf");

        Issue contract = createIssue(admin, residents.get(3), IssueCategory.DOCUMENT, contracts.get(3).getId(), IssueStatus.IN_PROGRESS, 7,
                "Literówka w umowie", "W umowie jest zły numer telefonu. Czy potrzebny jest aneks?", null);
        createReply(contract, admin, "Aneks nie jest potrzebny, poprawimy numer i wgramy nową wersję umowy.", IssueReplyStatus.SENT, 20);

        createIssue(admin, residents.get(5), IssueCategory.PAYMENT, rents.get(5).getId(), IssueStatus.NEW, 1,
                "Wyższy czynsz niż zwykle", "Czynsz za ten miesiąc jest wyższy niż w zeszłym roku. Z czego wynika różnica?", null);

        Issue elevator = createIssue(admin, residents.get(8), IssueCategory.OTHER, null, IssueStatus.CLOSED, 25,
                "Winda zatrzymuje się między piętrami", "Tarasowa 3, winda stanęła dziś dwa razy między 2. a 3. piętrem.", null);
        createReply(elevator, admin, "Winda jest wyłączona, serwis jest w drodze.", IssueReplyStatus.SEEN, 1);
        createReply(elevator, admin, "Wymieniono czujnik drzwi, winda znowu działa.", IssueReplyStatus.SENT, 26);

        createIssue(admin, residents.get(0), IssueCategory.OTHER, null, IssueStatus.NEW, 2,
                "Przepalona lampa przy wejściu", "Przy Bursztynowej 2 od kilku dni nie świeci lampa nad drzwiami.", photos.get(BURSZTYNOWA));
        createIssue(admin, residents.get(4), IssueCategory.APARTMENT, apartments.get(4).getId(), IssueStatus.NEW, 3,
                "Nieszczelne okno w sypialni", "Przy mocnym wietrze wieje od strony zawiasów.", null);

        Issue parking = createIssue(admin, residents.get(6), IssueCategory.OTHER, null, IssueStatus.IN_PROGRESS, 9,
                "Obce auto na miejscu parkingowym", "Na moim miejscu nr 14 od tygodnia stoi to samo auto.", null);
        createReply(parking, admin, "Zostawiliśmy informację za szybą. Jeśli auto nie zniknie do piątku, wezwiemy straż miejską.", IssueReplyStatus.SENT, 8);

        Issue noise = createIssue(admin, residents.get(7), IssueCategory.OTHER, null, IssueStatus.CLOSED, 33,
                "Remont w niedzielę", "Sąsiedzi z góry wiercili w niedzielę od 7:00.", null);
        createReply(noise, admin, "Przypomnieliśmy o godzinach ciszy z regulaminu osiedla.", IssueReplyStatus.SEEN, 30);
        createReply(noise, residents.get(7), "Dziękuję, jest spokój.", IssueReplyStatus.SEEN, 60);

        createIssue(admin, residents.get(9), IssueCategory.DOCUMENT, contracts.get(9).getId(), IssueStatus.NEW, 0,
                "Prośba o papierową kopię umowy", "Potrzebuję wydruku z pieczątką do banku.", null);

        Issue mailbox = createIssue(admin, residents.get(10), IssueCategory.APARTMENT, apartments.get(10).getId(), IssueStatus.IN_PROGRESS, 5,
                "Uszkodzona skrzynka na listy", "Zamek się obraca, ale skrzynka się nie otwiera.", null);
        createReply(mailbox, admin, "Zamówiliśmy nowy zamek, powinien być w tym tygodniu.", IssueReplyStatus.SENT, 7);
    }

    private Issue createIssue(User admin, User sender, IssueCategory category, Long relatedEntityId, IssueStatus status, int daysAgo,
                              String title, String description, byte[] photo) {
        Issue issue = Issue.builder()
                .sender(sender).recipient(admin).category(category).relatedEntityId(relatedEntityId)
                .status(status).title(title).description(description)
                .build();
        if (photo != null) {
            attachmentService.attachFile(issue, "budynek.jpg", MediaType.IMAGE_JPEG_VALUE, photo);
        }
        issueRepository.save(issue);
        issue.setIssueDate(LocalDateTime.now().minusDays(daysAgo).minusHours(1));

        notify(sender, NotificationType.ISSUE_CREATE, issue.getId(), daysAgo, true);
        notify(admin, NotificationType.ISSUE_CREATE_ADMIN, issue.getId(), daysAgo, status != IssueStatus.NEW);
        if (status == IssueStatus.CLOSED) {
            notify(sender, NotificationType.ISSUE_STATUS_CLOSED, issue.getId(), Math.max(daysAgo - 5, 0), true);
        }
        if (status == IssueStatus.IN_PROGRESS) {
            notify(sender, NotificationType.ISSUE_STATUS_CHANGE, issue.getId(), Math.max(daysAgo - 1, 0), false);
        }
        return issue;
    }

    private IssueReply createReply(Issue issue, User responder, String message, IssueReplyStatus status, int hoursAfterIssue) {
        IssueReply reply = issueReplyRepository.save(IssueReply.builder()
                .issue(issue).responder(responder).message(message).status(status)
                .build());
        reply.setReplyDate(issue.getIssueDate().plusHours(hoursAfterIssue));

        User recipient = responder.getId().equals(issue.getSender().getId()) ? issue.getRecipient() : issue.getSender();
        int daysAgo = (int) (LocalDate.now().toEpochDay() - reply.getReplyDate().toLocalDate().toEpochDay());
        notify(recipient, NotificationType.ISSUE_REPLY, issue.getId(), daysAgo, status == IssueReplyStatus.SEEN);
        return reply;
    }

    private void notify(User recipient, NotificationType type, Long targetId, int daysAgo, boolean seen) {
        Notification notification = notificationRepository.save(Notification.builder()
                .recipient(recipient).notificationType(type).targetId(targetId)
                .status(seen ? NotificationStatus.SEEN : NotificationStatus.SENT)
                .build());
        notification.setCreatedAt(LocalDateTime.now().minusDays(daysAgo));
    }

    // przykładowe pliki leżą w resources/demo
    private void attachPdf(Attachable target, String fileName) {
        try {
            byte[] content = new ClassPathResource("demo/" + fileName).getContentAsByteArray();
            attachmentService.attachFile(target, fileName, MediaType.APPLICATION_PDF_VALUE, content);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private User createIfNotExist(String email, String name, String surname, String password, Set<UserRole> roles, String phone) {
        return userRepository.findByEmail(email).orElseGet(() -> {
            User newUser = User.builder()
                    .name(name)
                    .surname(surname)
                    .email(email)
                    .phone(phone)
                    .passwordHash(passwordEncoder.encode(password))
                    .roles(roles)
                    .build();
            System.out.println("Utworzono konto: " + email);
            return userRepository.save(newUser);
        });
    }

    private record ApartmentData(Integer owner, String street, String houseNumber, String apartmentNumber,
                                 int floor, double m2, int ownedMonths, String photo) {
    }
}
