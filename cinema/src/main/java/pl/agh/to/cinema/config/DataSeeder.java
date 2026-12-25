package pl.agh.to.cinema.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pl.agh.to.cinema.model.*;
import pl.agh.to.cinema.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Order(2) @Component
public class DataSeeder implements CommandLineRunner {

    private final FilmCategoryRepository filmCategoryRepository;
    private final FilmRepository filmRepository;
    private final FilmGradeRepository filmGradeRepository;
    private final RoomRepository roomRepository;
    private final SeanseRepository seanseRepository;
    private final UserRepository userRepository;
    private final ReservationRepository reservationRepository;
    private final ReservationHistoryRepository reservationHistoryRepository;
    private final ReservationDetailsRepository reservationDetailsRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(FilmCategoryRepository filmCategoryRepository, FilmRepository filmRepository, FilmGradeRepository filmGradeRepository,
                      ReservationDetailsRepository reservationDetailsRepository, ReservationHistoryRepository reservationHistoryRepository, ReservationRepository reservationRepository,
                      RoomRepository roomRepository, SeanseRepository seanseRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {

        this.filmCategoryRepository = filmCategoryRepository;
        this.filmRepository = filmRepository;
        this.filmGradeRepository = filmGradeRepository;
        this.roomRepository = roomRepository;
        this.seanseRepository = seanseRepository;
        this.userRepository = userRepository;
        this.reservationRepository = reservationRepository;
        this.reservationHistoryRepository = reservationHistoryRepository;
        this.reservationDetailsRepository = reservationDetailsRepository;
        this.passwordEncoder = passwordEncoder;
    }


    @Override @Transactional
    public void run(String... args) throws Exception {

        if (filmRepository.count() > 0 || roomRepository.count() > 0) {
            return;
        }

        // kategorie filmów - gatunki i wiekowe
        FilmCategory sciFi = createFilmCategory("GENRE", "Sci-Fi");
        FilmCategory horror = createFilmCategory("GENRE", "Horror");
        FilmCategory comedy = createFilmCategory("GENRE", "Komedia");
        FilmCategory documentary = createFilmCategory("GENRE", "Dokumentalny");
        FilmCategory age16 = createFilmCategory("AGE_RATING", "16+");
        FilmCategory age18 = createFilmCategory("AGE_RATING", "18+");
        filmCategoryRepository.saveAll(List.of(sciFi, horror, comedy, documentary, age16, age18));

        // filmy

        Film film1 = createFilm(
                "Diuna",
                "Paul Atryda wraz z rodziną przybywa na Arrakis – pustynną planetę, na której trwa walka o kontrolę nad przyprawą niezbędną do podróży kosmicznych.",
                "Denis Villeneuve",
                LocalDate.of(2021, 10, 22),
                155,
                new BigDecimal("8.00"),
                Set.of(sciFi, age16)
        );
        Film film2 = createFilm(
                "Ciche miejsce",
                "W świecie opanowanym przez ślepe, ale bezbłędnie słyszące potwory, rodzina Abbottów komunikuje się wyłącznie na migi i walczy o przetrwanie w absolutnej ciszy.",
                "John Krasinski",
                LocalDate.of(2018, 4, 6),
                90,
                new BigDecimal("6.00"),
                Set.of(horror, age16)
        );
        Film film3 = createFilm(
                "Grand Budapest Hotel",
                "Ekscentryczny konsjerż luksusowego hotelu w międzywojennej Europie zostaje wrobiony w morderstwo i rusza z młodym boyem hotelowym na szaloną ucieczkę po spadek.",
                "Wes Anderson",
                LocalDate.of(2014, 3, 28),
                99,
                new BigDecimal("10.00"),
                Set.of(comedy, age16)
        );
        Film film4 = createFilm(
                "Free Solo",
                "Kamera towarzyszy Alexowi Honnoldowi podczas przygotowań do życiowego wyzwania: pierwszego w historii wejścia na 900-metrową pionową ścianę El Capitan bez liny.",
                "Elizabeth Chai Vasarhelyi",
                LocalDate.of(2018, 9, 28),
                100,
                new BigDecimal("8.00"),
                Set.of(documentary)
        );
        Film film5 = createFilm(
                "Midsommar",
                "Wyjazd grupy znajomych na tradycyjny festiwal przesilenia letniego do szwedzkiej wioski szybko zamienia się w niepokojący rytuał lokalnej sekty.",
                "Ari Aster",
                LocalDate.of(2019, 7, 3),
                148,
                new BigDecimal("0.00"),
                Set.of(horror, age18)
        );
        filmRepository.saveAll(List.of(film1, film2, film3, film4, film5));

        // użytkownicy
        User client1 = createUser("Jan", "Kowalski", "jan_kowalski", "jan.k@wp.pl", Roles.CLIENT);
        User client2 = createUser("Adam", "Nowak", "adam_nowak", "adam.n@02.pl", Roles.CLIENT);
        User client3 = createUser("Marta", "Kruk", "martak", "marta.k@wp.pl", Roles.CLIENT);
        User client4 = createUser("Ada", "Nowak", "ada_nowak", "adan@02.pl", Roles.CLIENT);

        // oceny filmow
        filmGradeRepository.saveAll(List.of(
                createGrade(client1, film1, 9),
                createGrade(client2, film1, 7),
                createGrade(client4, film2, 6),
                createGrade(client3, film3, 10),
                createGrade(client2, film4, 8)
        ));


        // sale
        Room roomSuzuki = createRoom("Sala Suzuki (2D)", 10, 18, "2D");
        Room roomFamily = createRoom("Sala Family (3D)", 6, 10, "3D");
        Room roomVip = createRoom("Sala VIP", 5, 6, "VIP");
        roomRepository.saveAll(List.of(roomSuzuki, roomFamily, roomVip));

        //seanse
        LocalDateTime today = LocalDate.now().atStartOfDay();

        // przeszłe
        Seance past1 = createSeance(film1, roomSuzuki, today.minusDays(5).withHour(16).withMinute(0), new BigDecimal("28.00"), 10);
        Seance past2 = createSeance(film2, roomFamily, today.minusDays(3).withHour(20).withMinute(0), new BigDecimal("32.00"), 8);
        Seance past3 = createSeance(film3, roomVip, today.minusDays(1).withHour(18).withMinute(30), new BigDecimal("55.00"), 4);

        // przyszłe
        Seance future1 = createSeance(film1, roomFamily, today.plusDays(1).withHour(15).withMinute(0), new BigDecimal("25.00"), 10);
        Seance future2 = createSeance(film2, roomSuzuki, today.plusDays(1).withHour(19).withMinute(30), new BigDecimal("30.00"), 10);
        Seance future3 = createSeance(film3, roomFamily, today.plusDays(2).withHour(17).withMinute(0), new BigDecimal("25.00"), 8);
        Seance future4 = createSeance(film4, roomVip, today.plusDays(2).withHour(20).withMinute(0), new BigDecimal("55.00"), 4);
        Seance future5 = createSeance(film5, roomSuzuki, today.plusDays(4).withHour(21).withMinute(0), new BigDecimal("28.00"), 10);

        seanseRepository.saveAll(List.of(past1, past2, past3, future1, future2, future3, future4, future5));

        // rezerwacje

        // zrealizowana w przeszłości
        Reservation r1 = createReservation(client1, past1, today.minusDays(6).withHour(12).withMinute(15), ReservationStatus.REALISED, new BigDecimal("74.00"));
        reservationRepository.save(r1);
        reservationDetailsRepository.saveAll(List.of(
                createReservationDetails(r1, past1, 5, 5, TicketType.NORMAL, new BigDecimal("28.00")),
                createReservationDetails(r1, past1, 5, 6, TicketType.NORMAL, new BigDecimal("28.00")),
                createReservationDetails(r1, past1, 5, 7, TicketType.REDUCED, new BigDecimal("18.00"))
        ));
        reservationHistoryRepository.saveAll(List.of(
                createReservationHistory(r1, ReservationStatus.CREATED, "Reservation created"),
                createReservationHistory(r1, ReservationStatus.PAYED, "Paid online"),
                createReservationHistory(r1, ReservationStatus.REALISED, "Realised")
        ));

        Reservation r2 = createReservation(client2, past2, today.minusDays(4).withHour(14).withMinute(0), ReservationStatus.REALISED, new BigDecimal("64.00"));
        reservationRepository.save(r2);
        reservationDetailsRepository.saveAll(List.of(
                createReservationDetails(r2, past2, 3, 4, TicketType.NORMAL, new BigDecimal("32.00")),
                createReservationDetails(r2, past2, 3, 5, TicketType.NORMAL, new BigDecimal("32.00"))
        ));
        reservationHistoryRepository.saveAll(List.of(
                createReservationHistory(r2, ReservationStatus.CREATED, "Reservation created"),
                createReservationHistory(r2, ReservationStatus.PAYED, "Paid online"),
                createReservationHistory(r2, ReservationStatus.REALISED, "Realised")
        ));

        // anulowana
        Reservation r3 = createReservation(client3, past2, today.minusDays(4).withHour(18).withMinute(0), ReservationStatus.CANCELED, new BigDecimal("32.00"));
        reservationRepository.save(r3);
        reservationDetailsRepository.save(
                createReservationDetails(r3, past2, 1, 1, TicketType.NORMAL, new BigDecimal("32.00"))
        );
        reservationHistoryRepository.saveAll(List.of(
                createReservationHistory(r3, ReservationStatus.CREATED, "Reservation created"),
                createReservationHistory(r3, ReservationStatus.CANCELED, "Canceled by client")
        ));

        // opłacona na przyszłość
        Reservation r4 = createReservation(client1, future1, today.withHour(15).withMinute(45), ReservationStatus.PAYED, new BigDecimal("50.00"));
        reservationRepository.save(r4);
        reservationDetailsRepository.saveAll(List.of(
                createReservationDetails(r4, future1, 4, 5, TicketType.NORMAL, new BigDecimal("25.00")),
                createReservationDetails(r4, future1, 4, 6, TicketType.NORMAL, new BigDecimal("25.00"))
        ));
        reservationHistoryRepository.saveAll(List.of(
                createReservationHistory(r4, ReservationStatus.CREATED, "Reservation created"),
                createReservationHistory(r4, ReservationStatus.PAYED, "Paid by card")
        ));


        // oczekująca na płatność
        Reservation r5 = createReservation(client3, future4, today.withHour(11).withMinute(0), ReservationStatus.WAITING_FOR_PAYMENT, new BigDecimal("55.00"));
        reservationRepository.save(r5);
        reservationDetailsRepository.save(
                createReservationDetails(r5, future4, 3, 3, TicketType.VIP, new BigDecimal("55.00"))
        );
        reservationHistoryRepository.saveAll(List.of(
                createReservationHistory(r5, ReservationStatus.CREATED, "Reservation created"),
                createReservationHistory(r5, ReservationStatus.WAITING_FOR_PAYMENT, "Waiting for payment")
        ));
    }

    // Pomocnicze funkcje do dodawania danych

    private User createUser(String name, String surname, String login, String email, Roles role) {
        return userRepository.findByLogin(login).orElseGet(() -> {
            User u = new User();
            u.setName(name);
            u.setSurname(surname);
            u.setLogin(login);
            u.setEmail(email);
            u.setPasswordHash(passwordEncoder.encode("seed1234"));
            u.setDateOfBirth(LocalDate.of(1998, 5, 15));
            u.setRole(role);
            u.regenerateSecurityStamp();
            return userRepository.save(u);
        });
    }

    private FilmCategory createFilmCategory(String type, String name) {
        FilmCategory c = new FilmCategory();
        c.setType(type);
        c.setName(name);
        return c;
    }

    private Room createRoom(String name, int rows, int inARow, String type) {
        Room r = new Room();
        r.setName(name);
        r.setNumberOfRows(rows);
        r.setNumbersInARow(inARow);
        r.setTypeOfRoom(type);
        return r;
    }

    private Film createFilm(String title, String description, String director,
                            LocalDate premierData, int timeOfPlayMin, BigDecimal averageGrade,
                            Set<FilmCategory> categories) {
        Film f = new Film();
        f.setTitle(title);
        f.setDescription(description);
        f.setDirector(director);
        f.setPremierData(premierData);
        f.setTimeOfPlanMin(timeOfPlayMin);
        f.setAverageGrade(averageGrade);
        f.setFilmCategories(categories);
        return f;
    }

    private FilmGrade createGrade(User user, Film film, int grade) {
        FilmGrade g = new FilmGrade();
        g.setUser(user);
        g.setFilm(film);
        g.setGrade(grade);
        g.setDateOfGrade(LocalDateTime.now());
        return g;
    }

    private Seance createSeance(Film film, Room room, LocalDateTime startDate, BigDecimal ticketCost, int maxTickets) {
        Seance s = new Seance();
        s.setFilm(film);
        s.setRoom(room);
        s.setStartDate(startDate);
        s.setTicketCost(ticketCost);
        s.setMaxTicketReservation(maxTickets);
        return s;
    }

    private Reservation createReservation(User user, Seance seance, LocalDateTime date,
                                          ReservationStatus status, BigDecimal totalCost) {
        Reservation r = new Reservation();
        r.setUser(user);
        r.setSeance(seance);
        r.setDateOfReservation(date);
        r.setStatus(status);
        r.setTotalCost(totalCost);
        return r;
    }

    private ReservationDetails createReservationDetails(Reservation reservation, Seance seance, int row, int seat,
                                            TicketType type, BigDecimal cost) {
        ReservationDetails rd = new ReservationDetails();
        rd.setReservation(reservation);
        rd.setSeance(seance);
        rd.setRow(row);
        rd.setSeatNumber(seat);
        rd.setTicketType(type);
        rd.setTicketCost(cost);
        return rd;
    }

    private ReservationHistory createReservationHistory(Reservation reservation, ReservationStatus status, String comment) {
        ReservationHistory rh = new ReservationHistory();
        rh.setReservation(reservation);
        rh.setStatus(status);
        rh.setDateOfChange(LocalDateTime.now());
        rh.setComment(comment);
        return rh;
    }
}
