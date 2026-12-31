package pl.agh.to.cinema.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.agh.to.cinema.model.Reservation;
import pl.agh.to.cinema.model.ReservationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("""
        SELECT COUNT(r) FROM Reservation r WHERE
        (:from IS NULL OR r.dateOfReservation >= :from) AND (:to IS NULL OR r.dateOfReservation <= :to)""")
    long countAllInPeriod(@Param("from") LocalDateTime dateTimeFrom,@Param("to") LocalDateTime dateTimeTo);

    @Query(""" 
        SELECT COUNT(r) FROM Reservation r WHERE 
        r.status = :status AND (:from IS NULL OR r.dateOfReservation >= :from) AND (:to IS NULL OR r.dateOfReservation <= :to) """)
    long countByStatusInPeriod(@Param("status") ReservationStatus reservationStatus,
                               @Param("from") LocalDateTime dateTimeFrom, @Param("to") LocalDateTime dateTimeTo);

    interface PeriodStatsView {
        String getPeriod();
        BigDecimal getRevenue();
        long getGuestCount();
    }
    @Query(value = """
            SELECT
            CASE UPPER(:groupBy)
                WHEN 'YEAR'    THEN CAST(YEAR(r.date_of_reservation) AS VARCHAR)
                WHEN 'QUARTER' THEN CONCAT(YEAR(r.date_of_reservation), '-Q', QUARTER(r.date_of_reservation))
                ELSE CONCAT(YEAR(r.date_of_reservation), '-', LPAD(MONTH(r.date_of_reservation), 2, '0'))
            END AS period,
            COALESCE(SUM(d.ticket_cost), 0) AS revenue,
            COUNT(d.id) AS guestCount
        FROM reservation r
        JOIN reservation_details d ON d.reservation_id = r.id
        WHERE r.status <> 'CANCELED' AND (:from IS NULL OR r.date_of_reservation >= :from) AND (:to IS NULL OR r.date_of_reservation <= :to)
        GROUP BY period ORDER BY period""", nativeQuery = true)
    List<PeriodStatsView> getRevenueAndGuestsByPeriod( @Param("from") LocalDateTime start, @Param("to") LocalDateTime end,
                                                                       @Param("groupBy") String groupBy);

    interface FilmStatsView {
        Long getFilmId();
        String getTitle();
        long getTicketsSold();
        BigDecimal getRevenue();
    }

    @Query("""
        SELECT
            f.id AS filmId, f.title AS title, COUNT(d.id) AS ticketsSold, COALESCE(SUM(d.ticketCost), 0) AS revenue
        FROM ReservationDetails d JOIN d.reservation r JOIN d.seance s JOIN s.film f
        WHERE r.status <> pl.agh.to.cinema.model.ReservationStatus.CANCELED 
            AND (:from IS NULL OR r.dateOfReservation >= :from) AND (:to IS NULL OR r.dateOfReservation <= :to)
        GROUP BY f.id, f.title ORDER BY ticketsSold DESC """)
    List<FilmStatsView> getTopFilms(
            @Param("from") LocalDateTime from, @Param("to") LocalDateTime to,
            Pageable pageable
    );

    interface TopRatedFilmView {
        Long getFilmId();
        String getTitle();
        Double getRating();
    }

    @Query("""
        SELECT f.id AS filmId, f.title AS title, f.averageGrade AS rating FROM Film f
        WHERE f.averageGrade IS NOT NULL
        ORDER BY f.averageGrade DESC """)
    List<TopRatedFilmView> getTopRatedFilms(Pageable pageable);



    interface GenreStatsView {
        String getGenre();
        long getTicketsSold();
        BigDecimal getRevenue();
    }


    @Query("""
        SELECT  c.name AS genre, COUNT(d.id) AS ticketsSold, COALESCE(SUM(d.ticketCost), 0) AS revenue FROM ReservationDetails d
        JOIN d.reservation r JOIN d.seance s JOIN s.film f JOIN f.filmCategories c
        WHERE r.status <> pl.agh.to.cinema.model.ReservationStatus.CANCELED AND c.type = 'GENRE'
            AND (:from IS NULL OR r.dateOfReservation >= :from) AND (:to IS NULL OR r.dateOfReservation <= :to)
        GROUP BY c.name ORDER BY ticketsSold DESC """)
    List<GenreStatsView> getTopGenres(
            @Param("from") LocalDateTime from, @Param("to") LocalDateTime to
    );

    interface PeakHourView {
        int getHour();
        long getSeancesCount();
        long getTicketsSold();
    }

    @Query("""
        SELECT FUNCTION('HOUR', s.startDate) AS hour, COUNT(DISTINCT s.id) AS seancesCount, COUNT(CASE WHEN r.id IS NOT NULL THEN 1 END) AS ticketsSold FROM Seance s
        LEFT JOIN ReservationDetails d ON d.seance = s
        LEFT JOIN d.reservation r ON r.status <> pl.agh.to.cinema.model.ReservationStatus.CANCELED
        WHERE (:from IS NULL OR s.startDate >= :from) AND (:to IS NULL OR s.startDate <= :to)
        GROUP BY FUNCTION('HOUR', s.startDate) ORDER BY ticketsSold DESC """)
    List<PeakHourView> getPopularHours(
            @Param("from") LocalDateTime from, @Param("to") LocalDateTime to
    );

    interface RoomOccupancyView {
        Long getRoomId();
        String getRoomName();
        long getCapacity();
        long getSeancesCount();
        long getTicketsSold();
    }

    @Query("""
        SELECT
            rm.id AS roomId, rm.name AS roomName, (rm.numberOfRows * rm.numbersInARow)AS capacity, 
                    COUNT(DISTINCT s.id) AS seancesCount, COUNT(CASE WHEN r.id IS NOT NULL THEN 1 END) AS ticketsSold
        FROM Room rm LEFT JOIN Seance s 
                ON s.room = rm AND (:from IS NULL OR s.startDate >= :from) AND (:to IS NULL OR s.startDate <= :to)
        LEFT JOIN ReservationDetails d ON d.seance = s
        LEFT JOIN d.reservation r ON r.status <> pl.agh.to.cinema.model.ReservationStatus.CANCELED
        GROUP BY rm.id, rm.name, rm.numberOfRows, rm.numbersInARow ORDER BY ticketsSold DESC """)
    List<RoomOccupancyView> getRoomOccupancy(
            @Param("from") LocalDateTime from, @Param("to") LocalDateTime to
    );

    boolean existsBySeance_Film_Id(Long filmId);

}
