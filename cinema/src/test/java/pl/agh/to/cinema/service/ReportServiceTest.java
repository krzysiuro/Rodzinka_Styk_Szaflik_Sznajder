package pl.agh.to.cinema.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.agh.to.cinema.dto.CinemaStatsResponse;
import pl.agh.to.cinema.model.ReservationStatus;
import pl.agh.to.cinema.model.Roles;
import pl.agh.to.cinema.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ReportServiceTest {

    @Mock
    private RoomRepository roomRepository;
    @Mock
    private
    FilmRepository filmRepository;
    @Mock
    private
    SeanseRepository seanseRepository;
    @Mock
    private
    UserRepository userRepository;
    @Mock
    private
    ReservationRepository reservationRepository;

    @InjectMocks
    private ReportService reportService;

    @Test
    void shouldReturnBasicCinemaCounts() {
        when(filmRepository.count()).thenReturn(5L);
        when(roomRepository.count()).thenReturn(3L);
        when(userRepository.countByRoles(Roles.CLIENT)).thenReturn(12L);
        when(reservationRepository.count()).thenReturn(20L);
        when(seanseRepository.countByStartDateAfter(any(LocalDateTime.class))).thenReturn(4L);

        CinemaStatsResponse result = reportService.getCinemaStats(null, null, "MONTH");

        assertThat(result.totalFilms()).isEqualTo(5L);
        assertThat(result.totalRooms()).isEqualTo(3L);
        assertThat(result.totalClients()).isEqualTo(12L);
        assertThat(result.totalReservations()).isEqualTo(20L);
        assertThat(result.upcomingSeances()).isEqualTo(4L);
    }

    @Test
    void shouldCalculateCancellationRateCorrectly() {
        LocalDate start = LocalDate.of(2026, 1, 1);
        LocalDate end = LocalDate.of(2026, 1, 31);
        LocalDateTime from = start.atStartOfDay();
        LocalDateTime to = end.atTime(LocalTime.MAX);

        when(reservationRepository.countAllInPeriod(from, to)).thenReturn(10L);
        when(reservationRepository.countByStatusInPeriod(ReservationStatus.CANCELED, from, to)).thenReturn(2L);

        CinemaStatsResponse result = reportService.getCinemaStats(start, end, "MONTH");

        assertThat(result.cancellationRate()).isEqualTo(20.0);
    }

    @Test
    void shouldReturnZeroCancellationRateWhenNoReservations() {
        when(reservationRepository.countAllInPeriod(any(), any())).thenReturn(0L);

        CinemaStatsResponse result = reportService.getCinemaStats(null, null, "MONTH");

        assertThat(result.cancellationRate()).isEqualTo(0.0);
    }

    @Test
    void shouldSumTotalRevenueAndGuestsFromPeriods() {
        ReservationRepository.PeriodStatsView p1 = mock(ReservationRepository.PeriodStatsView.class);
        when(p1.getRevenue()).thenReturn(new BigDecimal("100.00"));
        when(p1.getGuestCount()).thenReturn(4L);

        ReservationRepository.PeriodStatsView p2 = mock(ReservationRepository.PeriodStatsView.class);
        when(p2.getRevenue()).thenReturn(new BigDecimal("50.50"));
        when(p2.getGuestCount()).thenReturn(2L);

        when(reservationRepository.getRevenueAndGuestsByPeriod(any(), any(), eq("YEAR")))
                .thenReturn(List.of(p1, p2));

        CinemaStatsResponse result = reportService.getCinemaStats(null, null, "MONTH");

        assertThat(result.totalRevenue()).isEqualByComparingTo("150.50");
        assertThat(result.totalGuests()).isEqualTo(6L);
    }

    @Test
    void shouldCalculateRoomOccupancyPercentage() {
        ReservationRepository.RoomOccupancyView room = mock(ReservationRepository.RoomOccupancyView.class);
        when(room.getRoomId()).thenReturn(1L);
        when(room.getRoomName()).thenReturn("Sala 1");
        when(room.getCapacity()).thenReturn(50L);
        when(room.getSeancesCount()).thenReturn(2L);
        when(room.getTicketsSold()).thenReturn(25L);

        when(reservationRepository.getRoomOccupancy(any(), any())).thenReturn(List.of(room));

        CinemaStatsResponse result = reportService.getCinemaStats(null, null, "MONTH");

        assertThat(result.roomOccupancy()).hasSize(1);
        assertThat(result.roomOccupancy().get(0).roomName()).isEqualTo("Sala 1");
        assertThat(result.roomOccupancy().get(0).occupancyPercentage()).isEqualTo(25.0);
    }

    @Test
    void shouldReturnZeroOccupancyWhenRoomHasNoSeances() {
        ReservationRepository.RoomOccupancyView emptyRoom = mock(ReservationRepository.RoomOccupancyView.class);
        when(emptyRoom.getRoomId()).thenReturn(2L);
        when(emptyRoom.getRoomName()).thenReturn("Pusta sala");
        when(emptyRoom.getCapacity()).thenReturn(40L);
        when(emptyRoom.getSeancesCount()).thenReturn(0L);
        when(emptyRoom.getTicketsSold()).thenReturn(0L);

        when(reservationRepository.getRoomOccupancy(any(), any())).thenReturn(List.of(emptyRoom));

        CinemaStatsResponse result = reportService.getCinemaStats(null, null, "MONTH");

        assertThat(result.roomOccupancy().get(0).occupancyPercentage()).isEqualTo(0.0);
    }

}
