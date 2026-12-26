package pl.agh.to.cinema.dto;

import pl.agh.to.cinema.repository.ReservationRepository;

import java.math.BigDecimal;
import java.util.List;

public record CinemaStatsResponse(
        long totalFilms,
        long totalRooms,
        long totalClients,
        long totalReservations,
        long upcomingSeances,
        double cancellationRate,

        BigDecimal totalRevenue,
        long totalGuests,
        List<ReservationRepository.PeriodStatsView> revenueAndGuestsByPeriod,

        List<FilmStats> topFilms,
        List<GenreStats> topGenres,
        List<RoomOccupancy> roomOccupancy,
        List<PeakHour> popularHours,
        List<FilmStats> topRatedFilms
) {
    public record PeriodStats(String period, BigDecimal revenue, long guestCount) {}
    public record FilmStats(Long filmId, String title, long ticketsSold, BigDecimal revenue, Double averageRating) {}
    public record GenreStats(String genre, long ticketsSold, BigDecimal revenue) {}
    public record RoomOccupancy(Long roomId, String roomName, long seancesCount, long ticketsSold, double occupancyPercentage) {}
    public record PeakHour(int hour, long seancesCount, long ticketsSold) {}
}
