package pl.agh.to.cinema.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.agh.to.cinema.dto.CinemaStatsResponse;
import pl.agh.to.cinema.model.Roles;
import pl.agh.to.cinema.repository.*;
import  pl.agh.to.cinema.model.ReservationStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service @Transactional(readOnly = true)
public class ReportService {

    private final RoomRepository roomRepository;
    private final FilmRepository filmRepository;
    private final SeanseRepository seanseRepository;
    private final UserRepository userRepository;
    private final ReservationRepository reservationRepository;
    private static final Pageable topTen = PageRequest.of(0, 10);

    public ReportService(RoomRepository roomRepository, FilmRepository filmRepository, SeanseRepository seanseRepository, UserRepository userRepository, ReservationRepository reservationRepository) {
        this.roomRepository = roomRepository;
        this.filmRepository = filmRepository;
        this.seanseRepository = seanseRepository;
        this.userRepository = userRepository;
        this.reservationRepository = reservationRepository;
    }

    public CinemaStatsResponse getCinemaStats(LocalDate start, LocalDate end, String groupBy) {

        long totalFilms = filmRepository.count();
        long totalRooms = roomRepository.count();
        long totalClients = userRepository.countByRoles(Roles.CLIENT);
        long totalReservations = reservationRepository.count();
        long upcomingSeances = seanseRepository.countByStartDateAfter(LocalDateTime.now());

        // zamiana z daty -> data,czas
        // start - 00.00, koniec - 23.59
        LocalDateTime fromDateTime = (start != null) ? start.atStartOfDay() : null;
        LocalDateTime toDateTime = (end != null) ? end.atTime(LocalTime.MAX) : null;
        
        return new CinemaStatsResponse(totalFilms,
                totalRooms,
                totalClients,
                totalReservations,
                upcomingSeances,
                calculateCancellationRate(fromDateTime, toDateTime),
                calculateTotalRevenue(fromDateTime, toDateTime),
                calculateTotalGuests(fromDateTime, toDateTime),
                reservationRepository.getRevenueAndGuestsByPeriod(fromDateTime, toDateTime, groupBy),
                reservationRepository.getTopFilms(fromDateTime, toDateTime, topTen),
                reservationRepository.getTopGenres(fromDateTime, toDateTime),
                getRoomOccupancy(fromDateTime, toDateTime),
                reservationRepository.getPopularHours(fromDateTime, toDateTime),
                reservationRepository.getTopRatedFilms(topTen)
        );
    }


    private double calculateCancellationRate(LocalDateTime fromDateTime, LocalDateTime toDateTime) {
        long total = reservationRepository.countAllInPeriod(fromDateTime, toDateTime);

        if (total == 0) {
            return 0.0;
        }

        long cancelled = reservationRepository.countByStatusInPeriod(ReservationStatus.CANCELED, fromDateTime, toDateTime);
        return (double) cancelled / total * 100.0;
    }

    private BigDecimal calculateTotalRevenue(LocalDateTime fromDateTime, LocalDateTime toDateTime) {
        BigDecimal total = BigDecimal.ZERO;
        for (ReservationRepository.PeriodStatsView p : reservationRepository
                .getRevenueAndGuestsByPeriod(fromDateTime, toDateTime,"YEAR")) {
            total = total.add(p.getRevenue());
        }
        return total;
    }

    private long calculateTotalGuests(LocalDateTime fromDateTime, LocalDateTime toDateTime) {
        long total = 0L;
        for (ReservationRepository.PeriodStatsView p : reservationRepository
                .getRevenueAndGuestsByPeriod(fromDateTime, toDateTime,"YEAR")) {
            total += p.getGuestCount();
        }
        return total;
    }

    private List<CinemaStatsResponse.RoomOccupancy> getRoomOccupancy(LocalDateTime start, LocalDateTime end) {
        return reservationRepository.getRoomOccupancy(start, end).stream()
                .map(row -> {
                    long totalPossibleSeats = row.getSeancesCount() * row.getCapacity();
                    double occupancyPercentage = (totalPossibleSeats == 0) ? 0.0 : (double) row.getTicketsSold() / totalPossibleSeats * 100.0;

                    return new CinemaStatsResponse.RoomOccupancy(
                            row.getRoomId(),
                            row.getRoomName(),
                            row.getSeancesCount(),
                            row.getTicketsSold(),
                            occupancyPercentage
                    );
                })
                .toList();
    }

}
